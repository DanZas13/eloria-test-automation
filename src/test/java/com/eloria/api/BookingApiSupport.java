package com.eloria.api;

import groovy.json.JsonOutput;
import io.restassured.common.config.NumberReturnType;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Shared requests, structural checks and field-level validation for the Restful Booker booking API tests.
 * Stateless: every method is static, and each test passes in its own SoftAssert and scenario identifier.
 * Expected values always come from a {@link BookingFixture}, never from a server response.
 */
final class BookingApiSupport {
    private static final String BASE_URI = "https://restful-booker.herokuapp.com";
    private static final String JSON_MEDIA_TYPE = "application/json";
    private static final Pattern ISO_DATE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    /** Bare type/subtype token, used only to decide whether a received media type is safe to show. */
    private static final Pattern MEDIA_TYPE_TOKEN = Pattern.compile("[a-z0-9!#$&^_.+-]{1,64}/[a-z0-9!#$&^_.+-]{1,64}");

    /**
     * Request-specific configuration, applied to every request (POST, GET and PATCH):
     * send exactly "Content-Type: application/json" without an added charset, and never follow redirects,
     * so a 3xx response is reported by the status check instead of being followed silently.
     */
    private static final RestAssuredConfig REQUEST_CONFIG = RestAssuredConfig.config()
            .encoderConfig(EncoderConfig.encoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(false))
            .redirect(RedirectConfig.redirectConfig().followRedirects(false));

    /** Parse non-integer JSON numbers as BigDecimal so no binary floating-point rounding occurs. */
    private static final JsonPathConfig PARSE_CONFIG = JsonPathConfig.jsonPathConfig()
            .numberReturnType(NumberReturnType.BIG_DECIMAL);

    private static final int MAX_CAUSE_DEPTH = 10;

    private BookingApiSupport() {
    }

    // ---- Failure aggregation ----

    /**
     * Builds the failure to throw when a hard failure interrupts the test.
     * Without recorded field failures, an assertion failure is returned unchanged and an unexpected
     * exception is wrapped with its stage and kept as the cause. With recorded field failures, one
     * AssertionError reports both, keeping the original hard failure as its cause.
     */
    static AssertionError withRecordedFieldFailures(String scenarioId, String stage, Throwable hardFailure,
                                                    SoftAssert softly) {
        AssertionError recorded = recordedFieldFailures(softly);
        String hardSummary = hardFailure instanceof AssertionError
                ? hardFailure.getMessage()
                : scenarioId + " [" + stage + "]: aborted by unexpected " + hardFailure.getClass().getName();
        if (recorded == null) {
            return hardFailure instanceof AssertionError assertion
                    ? assertion
                    : new AssertionError(hardSummary, hardFailure);
        }
        return new AssertionError(scenarioId + ": hard failure during " + stage
                + " after field failures had already been recorded"
                + System.lineSeparator() + "[Hard failure] " + hardSummary
                + System.lineSeparator() + "[Previously recorded field failures] " + recorded.getMessage(),
                hardFailure);
    }

    /** Returns the accumulated soft failures as one AssertionError, or null when none were recorded. */
    private static AssertionError recordedFieldFailures(SoftAssert softly) {
        try {
            softly.assertAll();
            return null;
        } catch (AssertionError recorded) {
            return recorded;
        }
    }

    // ---- Requests ----

    static Response createBooking(BookingFixture fixture) {
        return given()
                .config(REQUEST_CONFIG)
                .baseUri(BASE_URI)
                .contentType(JSON_MEDIA_TYPE)
                .accept(JSON_MEDIA_TYPE)
                .body(fixture.requestBody())
                .when()
                .post("/booking");
    }

    static Response retrieveBooking(long bookingId) {
        return given()
                .config(REQUEST_CONFIG)
                .baseUri(BASE_URI)
                .accept(JSON_MEDIA_TYPE)
                .pathParam("id", bookingId)
                .when()
                .get("/booking/{id}");
    }

    /**
     * Unauthenticated GET /booking filtered by both names. REST Assured adds and encodes the two query
     * parameters; no query string is built by hand, and no cookie or token is sent.
     */
    static Response searchBookings(String firstname, String lastname) {
        return given()
                .config(REQUEST_CONFIG)
                .baseUri(BASE_URI)
                .accept(JSON_MEDIA_TYPE)
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when()
                .get("/booking");
    }

    /**
     * POST /auth with the credentials serialized by JsonOutput, so quotes or backslashes in a value cannot break
     * the JSON. Any failure while building or sending the request surfaces only as a {@link RedactedRequestFailure}:
     * third-party messages, causes and suppressed exceptions are never kept. The response body is not read here;
     * it is read once, by {@link #requireRedactedJsonObjectResponse}.
     */
    static Response requestAuthToken(String username, String password) {
        try {
            Map<String, String> credentials = new LinkedHashMap<>();
            credentials.put("username", username);
            credentials.put("password", password);
            return given()
                    .config(REQUEST_CONFIG)
                    .baseUri(BASE_URI)
                    .contentType(JSON_MEDIA_TYPE)
                    .accept(JSON_MEDIA_TYPE)
                    .body(JsonOutput.toJson(credentials))
                    .when()
                    .post("/auth");
        } catch (AssertionError | Exception failure) {
            // Exception also covers checked I/O exceptions that REST Assured can propagate.
            throw new RedactedRequestFailure("POST /auth request failed", failure);
        }
    }

    /**
     * PATCH /booking/{id} with the token sent only as the "token" cookie of this request.
     * The token is re-checked before use; failures are redacted as in {@link #requestAuthToken}, and the
     * response body is likewise left for {@link #requireRedactedJsonObjectResponse}.
     */
    static Response patchBooking(long bookingId, String token, String patchBody) {
        if (!isSafeCookieValue(token)) {
            throw new RedactedRequestFailure("PATCH /booking/" + bookingId
                    + " not sent: the token is not a safe cookie value (value not shown)");
        }
        try {
            return given()
                    .config(REQUEST_CONFIG)
                    .baseUri(BASE_URI)
                    .contentType(JSON_MEDIA_TYPE)
                    .accept(JSON_MEDIA_TYPE)
                    .cookie("token", token)
                    .pathParam("id", bookingId)
                    .body(patchBody)
                    .when()
                    .patch("/booking/{id}");
        } catch (AssertionError | Exception failure) {
            throw new RedactedRequestFailure("PATCH /booking/" + bookingId + " request failed", failure);
        }
    }

    // ---- Hard structural checks (prerequisites for later stages) ----

    static Map<?, ?> requireJsonObjectResponse(String context, Response response) {
        Object root = requireJsonRoot(context, response, "a JSON object");
        Assert.assertTrue(root instanceof Map,
                context + "response root expected a JSON object but found " + jsonType(root));
        return (Map<?, ?>) root;
    }

    /**
     * Hard structural check for a search response: the same status, media type, single body read and parsing
     * as {@link #requireJsonObjectResponse}, then a JSON array root. An empty array is valid; an HTTP error,
     * an empty body, malformed JSON, JSON null or any other root type fails, so it is never taken as no results.
     */
    static List<?> requireJsonArrayResponse(String context, Response response) {
        Object root = requireJsonRoot(context, response, "a JSON array");
        Assert.assertTrue(root instanceof List,
                context + "response root expected a JSON array but found " + jsonType(root));
        return (List<?>) root;
    }

    /**
     * Counts the elements whose bookingid equals the target, after validating every element: each must be a
     * JSON object with a positive integer bookingid, checked by {@link #requirePositiveBookingId}. No element is
     * skipped and the loop never stops early, so a duplicate target ID is reflected in the count. Order, extra
     * fields and other valid booking IDs are allowed. Diagnostics name the element position (1-based) and the
     * array size, never the array contents.
     */
    static int countBookingIdOccurrences(String context, List<?> results, long targetId) {
        int size = results.size();
        int occurrences = 0;
        for (int i = 0; i < size; i++) {
            Object element = results.get(i);
            String elementContext = context + "search result element " + (i + 1) + " of " + size + ": ";
            Assert.assertTrue(element instanceof Map,
                    elementContext + "expected a JSON object but found " + jsonType(element));
            long bookingId = requirePositiveBookingId(elementContext, (Map<?, ?>) element, true);
            if (bookingId == targetId) {
                occurrences++;
            }
        }
        return occurrences;
    }

    /**
     * Common structural checks, in this order: HTTP status 200, JSON media type, exactly one body read,
     * a nonblank body, then parsing with {@link #PARSE_CONFIG}. Returns the parsed root without checking its type.
     */
    private static Object requireJsonRoot(String context, Response response, String expectedRoot) {
        Assert.assertEquals(response.statusCode(), 200,
                context + "HTTP status expected 200 but found " + response.statusCode());
        assertJsonMediaType(context, response.contentType());

        String body;
        try {
            body = response.asString();
        } catch (RuntimeException readFailure) {
            throw new AssertionError(context + "reading the response body failed ("
                    + readFailure.getClass().getName() + ")", readFailure);
        }
        Assert.assertTrue(body != null && !body.isBlank(),
                context + "response body expected " + expectedRoot + " but the body is empty");

        try {
            return JsonPath.from(body).using(PARSE_CONFIG).get("$");
        } catch (RuntimeException parseFailure) {
            // Parser messages can quote body fragments, so only exception types are reported, not messages or causes.
            throw new AssertionError(context + "parsing and evaluating the JSON response root failed ("
                    + exceptionChain(parseFailure) + ")");
        }
    }

    private static void assertJsonMediaType(String context, String contentType) {
        Assert.assertTrue(contentType != null && !contentType.isBlank(),
                context + "Content-Type expected '" + JSON_MEDIA_TYPE + "' but the header is missing");
        String[] parts = contentType.split(";", -1);
        String mediaType = parts[0].strip().toLowerCase(Locale.ROOT);
        // assertTrue rather than assertEquals: TestNG would otherwise append the raw received value.
        Assert.assertTrue(JSON_MEDIA_TYPE.equals(mediaType),
                context + "media type expected '" + JSON_MEDIA_TYPE + "' but found " + describeMediaType(mediaType));
        int parameterCount = parts.length - 1;
        for (int i = 1; i < parts.length; i++) {
            String parameter = parts[i].strip();
            int separator = parameter.indexOf('=');
            String name = separator < 0 ? parameter : parameter.substring(0, separator).strip();
            String value = separator < 0 ? "" : unquote(parameter.substring(separator + 1).strip());
            Assert.assertTrue(name.equalsIgnoreCase("charset") && isSupportedCharset(value),
                    context + "media type parameter " + i + " of " + parameterCount
                            + " expected a supported charset parameter but it is not one (parameter not shown)");
        }
    }

    /** Shows a received media type only when it is a bare, bounded type/subtype token; never parameters. */
    private static String describeMediaType(String mediaType) {
        return MEDIA_TYPE_TOKEN.matcher(mediaType).matches()
                ? "'" + mediaType + "'"
                : "a malformed or overlong media type (value not shown)";
    }

    static long requirePositiveBookingId(String context, Map<?, ?> root) {
        return requirePositiveBookingId(context, root, false);
    }

    private static long requirePositiveBookingId(String context, Map<?, ?> root, boolean hideValue) {
        Assert.assertTrue(root.containsKey("bookingid"),
                context + "field 'bookingid' expected a positive JSON integer but the field is missing");
        Object value = root.get("bookingid");
        Long bookingId = exactLong(value);
        String actual = hideValue ? jsonType(value) + " (value not shown)" : describe(value);
        Assert.assertNotNull(bookingId,
                context + "field 'bookingid' expected a positive JSON integer but found " + actual);
        Assert.assertTrue(bookingId > 0,
                context + "field 'bookingid' expected a positive JSON integer but found " + actual);
        return bookingId;
    }

    static Map<?, ?> requireObjectField(String context, Map<?, ?> parent, String field) {
        Assert.assertTrue(parent.containsKey(field),
                context + "field '" + field + "' expected a JSON object but the field is missing");
        Object value = parent.get(field);
        Assert.assertTrue(value instanceof Map,
                context + "field '" + field + "' expected a JSON object but found " + describe(value));
        return (Map<?, ?>) value;
    }

    /**
     * Hard structural check for authentication and authenticated (PATCH) responses: the same status, media type,
     * body and JSON-object checks as {@link #requireJsonObjectResponse}, which performs the single body read.
     * Failure messages contain only the context, the numeric status code, a fixed failure category and exception
     * class names; no original message, cause or suppressed exception is kept, and no header or body content is
     * shown. The status and Content-Type header are read first only to report the failure category.
     */
    static Map<?, ?> requireRedactedJsonObjectResponse(String context, Response response) {
        int statusCode;
        try {
            statusCode = response.statusCode();
        } catch (AssertionError | Exception failure) {
            throw redactedAssertion(context, "reading the HTTP status failed", failure);
        }
        if (statusCode != 200) {
            throw new AssertionError(context + "HTTP status expected 200 but found " + statusCode);
        }
        try {
            assertJsonMediaType(context, response.contentType());
        } catch (AssertionError | Exception failure) {
            throw redactedAssertion(context,
                    "Content-Type is missing or is not a supported '" + JSON_MEDIA_TYPE + "' media type", failure);
        }
        try {
            return requireJsonObjectResponse(context, response);
        } catch (AssertionError | Exception failure) {
            throw redactedAssertion(context,
                    "the response body could not be read, is empty, or is not a JSON object", failure);
        }
    }

    /**
     * Requires a successful authentication response and returns its token. Restful Booker rejects credentials
     * with HTTP 200 and a "reason" field, so the status alone is not enough. No message contains the token,
     * the reason or any body content, and no third-party message or cause is kept.
     */
    static String requireAuthToken(String context, Response response) {
        Map<?, ?> root = requireRedactedJsonObjectResponse(context, response);
        Assert.assertFalse(root.containsKey("reason"),
                context + "authentication rejected: field 'reason' is present (value not shown)");
        Assert.assertTrue(root.containsKey("token"),
                context + "field 'token' expected a nonblank JSON string but the field is missing");
        Object value = root.get("token");
        Assert.assertTrue(value instanceof String,
                context + "field 'token' expected a nonblank JSON string but found " + jsonType(value));
        String token = (String) value;
        Assert.assertFalse(token.isBlank(),
                context + "field 'token' expected a nonblank JSON string but the string is blank");
        Assert.assertTrue(isSafeCookieValue(token),
                context + "field 'token' is not a safe cookie value: expected only RFC 6265 cookie-octet"
                        + " characters (value not shown)");
        return token;
    }

    // ---- Field-level data integrity checks (shared by POST and GET) ----

    static void verifyBookingFields(SoftAssert softly, String context, BookingFixture expected, Map<?, ?> booking) {
        verifyString(softly, context, booking, "firstname", "firstname", expected.firstname());
        verifyString(softly, context, booking, "lastname", "lastname", expected.lastname());
        verifyExactAmount(softly, context, booking, "totalprice", expected.totalPrice());
        verifyBoolean(softly, context, booking, "depositpaid", expected.depositPaid());

        Object dates = presentValue(softly, context, booking, "bookingdates", "a JSON object");
        if (dates != null) {
            if (dates instanceof Map<?, ?> bookingDates) {
                verifyDate(softly, context, bookingDates, "checkin", "bookingdates.checkin", expected.checkin());
                verifyDate(softly, context, bookingDates, "checkout", "bookingdates.checkout", expected.checkout());
            } else {
                softly.fail(context + "field 'bookingdates' expected a JSON object but found " + describe(dates));
            }
        }

        verifyString(softly, context, booking, "additionalneeds", "additionalneeds", expected.additionalNeeds());
    }

    private static void verifyString(SoftAssert softly, String context, Map<?, ?> object,
                                     String key, String label, String expected) {
        Object actual = presentValue(softly, context, object, key, label, describe(expected));
        if (actual == null) {
            return;
        }
        if (!(actual instanceof String text)) {
            softly.fail(context + "field '" + label + "' expected " + describe(expected)
                    + " but found " + describe(actual));
        } else if (!expected.equals(text)) {
            softly.fail(context + "field '" + label + "' expected " + describe(expected)
                    + " but found " + describe(text));
        }
    }

    private static void verifyDate(SoftAssert softly, String context, Map<?, ?> object,
                                   String key, String label, String expected) {
        Object actual = presentValue(softly, context, object, key, label, describe(expected));
        if (actual == null) {
            return;
        }
        if (!(actual instanceof String text)) {
            softly.fail(context + "field '" + label + "' expected date string " + describe(expected)
                    + " but found " + describe(actual));
        } else if (!ISO_DATE.matcher(text).matches()) {
            softly.fail(context + "field '" + label + "' expected " + describe(expected)
                    + " in YYYY-MM-DD format but found " + describe(text));
        } else if (!expected.equals(text)) {
            softly.fail(context + "field '" + label + "' expected " + describe(expected)
                    + " but found " + describe(text));
        }
    }

    private static void verifyBoolean(SoftAssert softly, String context, Map<?, ?> object,
                                      String key, boolean expected) {
        Object actual = presentValue(softly, context, object, key, key, describe(expected));
        if (actual == null) {
            return;
        }
        if (!(actual instanceof Boolean flag)) {
            softly.fail(context + "field '" + key + "' expected " + describe(expected)
                    + " but found " + describe(actual));
        } else if (flag != expected) {
            softly.fail(context + "field '" + key + "' expected " + describe(expected)
                    + " but found " + describe(flag));
        }
    }

    private static void verifyExactAmount(SoftAssert softly, String context, Map<?, ?> object,
                                          String key, BigDecimal expected) {
        Object actual = presentValue(softly, context, object, key, key, describe(expected));
        if (actual == null) {
            return;
        }
        if (!(actual instanceof Number)) {
            softly.fail(context + "field '" + key + "' expected " + describe(expected)
                    + " but found " + describe(actual));
            return;
        }
        BigDecimal amount = exactDecimal(actual);
        if (amount == null) {
            softly.fail(context + "field '" + key + "' expected " + describe(expected) + " but found "
                    + describe(actual) + " parsed as " + actual.getClass().getSimpleName()
                    + ", which does not allow an exact comparison");
        } else if (amount.compareTo(expected) != 0) {
            softly.fail(context + "field '" + key + "' expected " + describe(expected)
                    + " but found " + describe(amount));
        }
    }

    /**
     * Returns the field value, or null after recording a soft failure when the field is missing or JSON null.
     * Map.containsKey distinguishes a missing field from an explicit null.
     */
    private static Object presentValue(SoftAssert softly, String context, Map<?, ?> object,
                                       String key, String label, String expectedDescription) {
        if (!object.containsKey(key)) {
            softly.fail(context + "field '" + label + "' expected " + expectedDescription
                    + " but the field is missing");
            return null;
        }
        Object value = object.get(key);
        if (value == null) {
            softly.fail(context + "field '" + label + "' expected " + expectedDescription + " but found null");
        }
        return value;
    }

    private static Object presentValue(SoftAssert softly, String context, Map<?, ?> object,
                                       String key, String expectedDescription) {
        return presentValue(softly, context, object, key, key, expectedDescription);
    }

    // ---- Exact numeric conversion (no floating-point paths) ----

    /** Integer-valued JSON number as long; null for non-integers, fractions, out-of-range values and non-numbers. */
    private static Long exactLong(Object value) {
        if (value instanceof Integer || value instanceof Long) {
            return ((Number) value).longValue();
        }
        if (value instanceof BigInteger integer) {
            return integer.bitLength() < Long.SIZE ? integer.longValue() : null;
        }
        if (value instanceof BigDecimal decimal && decimal.scale() == 0) {
            try {
                return decimal.longValueExact();
            } catch (ArithmeticException outOfRange) {
                return null;
            }
        }
        return null;
    }

    /** Exact BigDecimal for integer and BigDecimal values; null for binary floating-point types. */
    private static BigDecimal exactDecimal(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof BigInteger integer) {
            return new BigDecimal(integer);
        }
        if (value instanceof Integer || value instanceof Long) {
            return BigDecimal.valueOf(((Number) value).longValue());
        }
        return null;
    }

    // ---- Diagnostics ----

    /** Describes a single value with its JSON type; objects and arrays are never expanded. */
    private static String describe(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String text) {
            return "\"" + text + "\" (string)";
        }
        if (value instanceof Boolean flag) {
            return flag + " (boolean)";
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.toPlainString() + " (number)";
        }
        if (value instanceof Number number) {
            return number + " (number)";
        }
        if (value instanceof Map) {
            return "a JSON object";
        }
        if (value instanceof List) {
            return "a JSON array";
        }
        return "a value of unexpected type " + value.getClass().getSimpleName();
    }

    /** JSON type name only; the value itself is never included. */
    private static String jsonType(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Map) {
            return "a JSON object";
        }
        if (value instanceof List) {
            return "a JSON array";
        }
        if (value instanceof String) {
            return "a JSON string";
        }
        if (value instanceof Number) {
            return "a JSON number";
        }
        if (value instanceof Boolean) {
            return "a JSON boolean";
        }
        return "a value of unexpected type " + value.getClass().getSimpleName();
    }

    /** Exception class names along the cause chain, without any exception messages. */
    private static String exceptionChain(Throwable failure) {
        StringJoiner chain = new StringJoiner(" caused by ");
        Throwable current = failure;
        for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++, current = current.getCause()) {
            chain.add(current.getClass().getName());
        }
        return chain.toString();
    }

    private static String unquote(String value) {
        return value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")
                ? value.substring(1, value.length() - 1)
                : value;
    }

    private static boolean isSupportedCharset(String name) {
        try {
            return !name.isEmpty() && Charset.isSupported(name);
        } catch (IllegalCharsetNameException invalid) {
            return false;
        }
    }

    // ---- Authentication token safety ----

    /**
     * True when the value is nonempty and can be sent unquoted as a cookie value: every character is an
     * RFC 6265 section 4.1.1 cookie-octet. This excludes control characters, whitespace, '"', ',', ';', '\'
     * and non-ASCII, so the value cannot break or extend the Cookie header. No length limit or other token
     * format restriction is imposed: RFC 6265 does not define a maximum cookie value length.
     */
    private static boolean isSafeCookieValue(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!isCookieOctet(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** cookie-octet = %x21 / %x23-2B / %x2D-3A / %x3C-5B / %x5D-7E (RFC 6265 section 4.1.1). */
    private static boolean isCookieOctet(char c) {
        return c == 0x21
                || (c >= 0x23 && c <= 0x2B)
                || (c >= 0x2D && c <= 0x3A)
                || (c >= 0x3C && c <= 0x5B)
                || (c >= 0x5D && c <= 0x7E);
    }

    /**
     * Sanitized failure for authentication and authenticated response processing: context, fixed category and
     * the exception class names along the original cause chain; no original message, cause or suppressed exception.
     */
    private static AssertionError redactedAssertion(String context, String category, Throwable failure) {
        return new AssertionError(context + category + " (" + exceptionChain(failure)
                + "; details, exception messages and causes not shown)");
    }

    /**
     * Failure of an authentication or authenticated request. It carries the request description and the
     * exception class names along the original cause chain, but never a third-party message or cause,
     * and suppression is disabled so no exception can be attached to it later.
     */
    private static final class RedactedRequestFailure extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private RedactedRequestFailure(String message) {
            super(message, null, false, true);
        }

        private RedactedRequestFailure(String description, Throwable failure) {
            this(description + " (" + exceptionChain(failure) + "; exception messages and causes not shown)");
        }
    }
}
