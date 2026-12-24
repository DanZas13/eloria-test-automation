package com.eloria.api;

import io.restassured.common.config.NumberReturnType;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * API-001 - Booking API response and data integrity verification.
 * Creates one synthetic booking and verifies both the creation response and the persisted record
 * against the original fixture below. Expected values never come from either server response.
 */
public class BookingIntegrityIT {
    private static final String BASE_URI = "https://restful-booker.herokuapp.com";
    private static final String JSON_MEDIA_TYPE = "application/json";
    private static final Pattern ISO_DATE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    /** Bare type/subtype token, used only to decide whether a received media type is safe to show. */
    private static final Pattern MEDIA_TYPE_TOKEN = Pattern.compile("[a-z0-9!#$&^_.+-]{1,64}/[a-z0-9!#$&^_.+-]{1,64}");

    /** Original test fixture: the single source of truth for the request and all expectations. */
    private static final String REQUEST_BODY = """
            {
              "firstname": "Lia",
              "lastname": "Eloria",
              "totalprice": 475,
              "depositpaid": true,
              "bookingdates": {
                "checkin": "2027-03-10",
                "checkout": "2027-03-15"
              },
              "additionalneeds": "Breakfast"
            }
            """;

    private static final String EXPECTED_FIRSTNAME = "Lia";
    private static final String EXPECTED_LASTNAME = "Eloria";
    private static final BigDecimal EXPECTED_TOTAL_PRICE = new BigDecimal("475");
    private static final boolean EXPECTED_DEPOSIT_PAID = true;
    private static final String EXPECTED_CHECKIN = "2027-03-10";
    private static final String EXPECTED_CHECKOUT = "2027-03-15";
    private static final String EXPECTED_ADDITIONAL_NEEDS = "Breakfast";

    /**
     * Request-specific configuration, applied to both POST and GET:
     * send exactly "Content-Type: application/json" without an added charset, and never follow redirects,
     * so a 3xx response is reported by the status check instead of being followed silently.
     */
    private static final RestAssuredConfig REQUEST_CONFIG = RestAssuredConfig.config()
            .encoderConfig(EncoderConfig.encoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(false))
            .redirect(RedirectConfig.redirectConfig().followRedirects(false));

    /** Parse non-integer JSON numbers as BigDecimal so no binary floating-point rounding occurs. */
    private static final JsonPathConfig PARSE_CONFIG = JsonPathConfig.jsonPathConfig()
            .numberReturnType(NumberReturnType.BIG_DECIMAL);

    private static final String STAGE_1 = "Stage 1 - POST /booking request";
    private static final String STAGE_2 = "Stage 2 - POST /booking response";
    private static final String STAGE_3 = "Stage 3 - GET /booking/{id} request";
    private static final String STAGE_4 = "Stage 4 - GET /booking/{id} response";

    @Test(description = "API-001 - Verify booking creation response and persisted data integrity")
    public void verifyBookingResponseAndDataIntegrity() {
        SoftAssert softly = new SoftAssert();
        String stage = STAGE_1;
        try {
            // Stage 1 - create booking
            Response created = createBooking();

            // Stage 2 - verify creation response
            stage = STAGE_2;
            String createContext = "API-001 [" + STAGE_2 + "]: ";
            Map<?, ?> createRoot = requireJsonObjectResponse(createContext, created);
            long bookingId = requirePositiveBookingId(createContext, createRoot);
            Map<?, ?> createdBooking = requireObjectField(createContext, createRoot, "booking");
            verifyBookingFields(softly, createContext, createdBooking);

            // Stage 3 - retrieve booking
            stage = STAGE_3;
            Response retrieved = retrieveBooking(bookingId);

            // Stage 4 - verify persisted data (fields at root level, no "booking" wrapper)
            stage = STAGE_4;
            String retrieveContext = "API-001 [Stage 4 - GET /booking/" + bookingId + " response]: ";
            Map<?, ?> persistedBooking = requireJsonObjectResponse(retrieveContext, retrieved);
            verifyBookingFields(softly, retrieveContext, persistedBooking);
        } catch (AssertionError | Exception hardFailure) {
            // Exception also covers checked I/O exceptions (e.g. ConnectException) that REST Assured can propagate.
            throw withRecordedFieldFailures(stage, hardFailure, softly);
        }

        softly.assertAll();
    }

    /**
     * Builds the failure to throw when a hard failure interrupts the test.
     * Without recorded field failures, an assertion failure is returned unchanged and an unexpected
     * exception is wrapped with its stage and kept as the cause. With recorded field failures, one
     * AssertionError reports both, keeping the original hard failure as its cause.
     */
    private AssertionError withRecordedFieldFailures(String stage, Throwable hardFailure, SoftAssert softly) {
        AssertionError recorded = recordedFieldFailures(softly);
        String hardSummary = hardFailure instanceof AssertionError
                ? hardFailure.getMessage()
                : "API-001 [" + stage + "]: aborted by unexpected " + hardFailure.getClass().getName();
        if (recorded == null) {
            return hardFailure instanceof AssertionError assertion
                    ? assertion
                    : new AssertionError(hardSummary, hardFailure);
        }
        return new AssertionError("API-001: hard failure during " + stage
                + " after field failures had already been recorded"
                + System.lineSeparator() + "[Hard failure] " + hardSummary
                + System.lineSeparator() + "[Previously recorded field failures] " + recorded.getMessage(),
                hardFailure);
    }

    /** Returns the accumulated soft failures as one AssertionError, or null when none were recorded. */
    private AssertionError recordedFieldFailures(SoftAssert softly) {
        try {
            softly.assertAll();
            return null;
        } catch (AssertionError recorded) {
            return recorded;
        }
    }

    private Response createBooking() {
        return given()
                .config(REQUEST_CONFIG)
                .baseUri(BASE_URI)
                .contentType(JSON_MEDIA_TYPE)
                .accept(JSON_MEDIA_TYPE)
                .body(REQUEST_BODY)
                .when()
                .post("/booking");
    }

    private Response retrieveBooking(long bookingId) {
        return given()
                .config(REQUEST_CONFIG)
                .baseUri(BASE_URI)
                .accept(JSON_MEDIA_TYPE)
                .pathParam("id", bookingId)
                .when()
                .get("/booking/{id}");
    }

    // ---- Hard structural checks (prerequisites for later stages) ----

    private Map<?, ?> requireJsonObjectResponse(String context, Response response) {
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
                context + "response body expected a JSON object but the body is empty");

        Object root;
        try {
            root = JsonPath.from(body).using(PARSE_CONFIG).get("$");
        } catch (RuntimeException parseFailure) {
            // Parser messages can quote body fragments, so only exception types are reported, not messages or causes.
            throw new AssertionError(context + "parsing and evaluating the JSON response root failed ("
                    + exceptionChain(parseFailure) + ")");
        }
        Assert.assertTrue(root instanceof Map,
                context + "response root expected a JSON object but found " + jsonType(root));
        return (Map<?, ?>) root;
    }

    private void assertJsonMediaType(String context, String contentType) {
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

    private long requirePositiveBookingId(String context, Map<?, ?> root) {
        Assert.assertTrue(root.containsKey("bookingid"),
                context + "field 'bookingid' expected a positive JSON integer but the field is missing");
        Object value = root.get("bookingid");
        Long bookingId = exactLong(value);
        Assert.assertNotNull(bookingId,
                context + "field 'bookingid' expected a positive JSON integer but found " + describe(value));
        Assert.assertTrue(bookingId > 0,
                context + "field 'bookingid' expected a positive JSON integer but found " + describe(value));
        return bookingId;
    }

    private Map<?, ?> requireObjectField(String context, Map<?, ?> parent, String field) {
        Assert.assertTrue(parent.containsKey(field),
                context + "field '" + field + "' expected a JSON object but the field is missing");
        Object value = parent.get(field);
        Assert.assertTrue(value instanceof Map,
                context + "field '" + field + "' expected a JSON object but found " + describe(value));
        return (Map<?, ?>) value;
    }

    // ---- Field-level data integrity checks (shared by POST and GET) ----

    private void verifyBookingFields(SoftAssert softly, String context, Map<?, ?> booking) {
        verifyString(softly, context, booking, "firstname", "firstname", EXPECTED_FIRSTNAME);
        verifyString(softly, context, booking, "lastname", "lastname", EXPECTED_LASTNAME);
        verifyExactAmount(softly, context, booking, "totalprice", EXPECTED_TOTAL_PRICE);
        verifyBoolean(softly, context, booking, "depositpaid", EXPECTED_DEPOSIT_PAID);

        Object dates = presentValue(softly, context, booking, "bookingdates", "a JSON object");
        if (dates != null) {
            if (dates instanceof Map<?, ?> bookingDates) {
                verifyDate(softly, context, bookingDates, "checkin", "bookingdates.checkin", EXPECTED_CHECKIN);
                verifyDate(softly, context, bookingDates, "checkout", "bookingdates.checkout", EXPECTED_CHECKOUT);
            } else {
                softly.fail(context + "field 'bookingdates' expected a JSON object but found " + describe(dates));
            }
        }

        verifyString(softly, context, booking, "additionalneeds", "additionalneeds", EXPECTED_ADDITIONAL_NEEDS);
    }

    private void verifyString(SoftAssert softly, String context, Map<?, ?> object,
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

    private void verifyDate(SoftAssert softly, String context, Map<?, ?> object,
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

    private void verifyBoolean(SoftAssert softly, String context, Map<?, ?> object,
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

    private void verifyExactAmount(SoftAssert softly, String context, Map<?, ?> object,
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
    private Object presentValue(SoftAssert softly, String context, Map<?, ?> object,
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

    private Object presentValue(SoftAssert softly, String context, Map<?, ?> object,
                                String key, String expectedDescription) {
        return presentValue(softly, context, object, key, key, expectedDescription);
    }

    // ---- Exact numeric conversion (no floating-point paths) ----

    /** Integer-valued JSON number as long; null for non-integers, fractions, out-of-range values and non-numbers. */
    private Long exactLong(Object value) {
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
    private BigDecimal exactDecimal(Object value) {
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
    private String describe(Object value) {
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

    private static final int MAX_CAUSE_DEPTH = 10;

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
}
