package com.eloria.tests;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.devtools.Command;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.DevToolsException;
import org.openqa.selenium.devtools.Event;
import org.openqa.selenium.json.Json;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.io.ByteArrayOutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Observes Document POST requests to the purchase page. Stores request IDs and bodies only. */
final class PurchaseRequestCapture implements AutoCloseable {
    private static final String PURCHASE_URL = "https://blazedemo.com/purchase.php";

    private record CapturedRequest(String requestId, String postData, List<?> postDataEntries) {}

    private record Observation(List<CapturedRequest> requests, Set<String> respondedIds) {}

    private final DevTools devTools;
    private final Object lock = new Object();
    private final List<CapturedRequest> requests = new ArrayList<>();
    private final Set<String> respondedIds = new HashSet<>();

    private PurchaseRequestCapture(DevTools devTools) {
        this.devTools = devTools;
    }

    static PurchaseRequestCapture start(DevTools devTools) {
        devTools.createSessionIfThereIsNotOne();
        PurchaseRequestCapture capture = new PurchaseRequestCapture(devTools);
        try {
            devTools.addListener(event("Network.requestWillBeSent"), capture::onRequest);
            devTools.addListener(event("Network.responseReceived"), capture::onResponse);
            devTools.send(command("Network.enable", Map.of()));
        } catch (RuntimeException e) {
            try {
                capture.close();
            } catch (RuntimeException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
        return capture;
    }

    static Map<String, List<String>> decodeForm(String body, String context) {
        Map<String, List<String>> form = new LinkedHashMap<>();
        String[] pairs = body.split("&", -1);
        for (int i = 0; i < pairs.length; i++) {
            String pair = pairs[i];
            String position = "form segment " + (i + 1) + " of " + pairs.length;
            int separator = pair.indexOf('=');
            if (pair.isEmpty() || separator <= 0) {
                Assert.fail(context + "capture failure - malformed " + position
                        + " in request body (empty segment or missing field name)");
            }
            String key;
            String value;
            try {
                key = URLDecoder.decode(pair.substring(0, separator), StandardCharsets.UTF_8);
                value = URLDecoder.decode(pair.substring(separator + 1), StandardCharsets.UTF_8);
            } catch (IllegalArgumentException e) {
                throw new AssertionError(context + "capture failure - undecodable " + position
                        + " in request body (invalid percent-encoding)");
            }
            form.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }
        return form;
    }

    private void onRequest(Map<String, Object> params) {
        if (!"Document".equals(params.get("type")) || !(params.get("requestId") instanceof String id)
                || !(params.get("request") instanceof Map<?, ?> request)) {
            return;
        }
        if ("POST".equals(request.get("method")) && PURCHASE_URL.equals(request.get("url"))) {
            Object postData = request.get("postData");
            Object entries = request.get("postDataEntries");
            CapturedRequest captured = new CapturedRequest(id,
                    postData instanceof String text ? text : null,
                    entries instanceof List<?> list ? list : null);
            synchronized (lock) {
                requests.add(captured);
            }
        }
    }

    private void onResponse(Map<String, Object> params) {
        if ("Document".equals(params.get("type")) && params.get("requestId") instanceof String id
                && params.get("response") instanceof Map<?, ?> response
                && PURCHASE_URL.equals(response.get("url"))) {
            synchronized (lock) {
                respondedIds.add(id);
            }
        }
    }

    private Observation snapshot() {
        synchronized (lock) {
            return new Observation(List.copyOf(requests), Set.copyOf(respondedIds));
        }
    }

    String awaitSingleRequestBody(WebDriverWait wait, String context) {
        Observation observation;
        try {
            observation = wait.until(d -> {
                Observation current = snapshot();
                List<CapturedRequest> seen = current.requests();
                boolean duplicate = seen.size() > 1;
                boolean complete = seen.size() == 1 && current.respondedIds().contains(seen.getFirst().requestId());
                return duplicate || complete ? current : null;
            });
        } catch (TimeoutException e) {
            Observation current = snapshot();
            throw new AssertionError(context + "capture failure - observed " + current.requests().size()
                    + " Document POST request event(s) to " + PURCHASE_URL + " and "
                    + current.respondedIds().size() + " Document response(s) for that URL"
                    + " without a correlated request and response before the observation timeout", e);
        }
        Assert.assertEquals(observation.requests().size(), 1, context
                + "capture failure - expected exactly one Document POST request event to " + PURCHASE_URL);

        CapturedRequest request = observation.requests().getFirst();
        String body = extractBody(request, context);
        Assert.assertNotNull(body, context + "capture failure - the request body could not be extracted");
        return body;
    }

    private String extractBody(CapturedRequest request, String context) {
        String fromEntries = decodeEntries(request.postDataEntries());
        if (fromEntries != null) {
            return fromEntries;
        }
        if (request.postData() != null) {
            return request.postData();
        }
        try {
            Map<String, Object> result = devTools.send(
                    command("Network.getRequestPostData", Map.of("requestId", request.requestId())));
            if (!(result.get("postData") instanceof String postData)) {
                return null;
            }
            return Boolean.TRUE.equals(result.get("base64Encoded"))
                    ? new String(Base64.getDecoder().decode(postData), StandardCharsets.UTF_8)
                    : postData;
        } catch (DevToolsException | IllegalArgumentException e) {
            throw new AssertionError(context + "capture failure - Network.getRequestPostData failed", e);
        }
    }

    private static String decodeEntries(List<?> entries) {
        if (entries == null || entries.isEmpty()) {
            return null;
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (Object entry : entries) {
            if (!(entry instanceof Map<?, ?> map) || !(map.get("bytes") instanceof String encoded)) {
                return null;
            }
            try {
                bytes.writeBytes(Base64.getDecoder().decode(encoded));
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Override
    public void close() {
        try {
            devTools.clearListeners();
        } finally {
            try {
                devTools.send(command("Network.disable", Map.of()));
            } finally {
                devTools.disconnectSession();
            }
        }
    }

    private static Event<Map<String, Object>> event(String method) {
        return new Event<>(method, input -> input.read(Json.MAP_TYPE));
    }

    private static Command<Map<String, Object>> command(String method, Map<String, Object> params) {
        return new Command<>(method, params, input -> input.read(Json.MAP_TYPE));
    }
}
