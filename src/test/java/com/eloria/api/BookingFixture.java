package com.eloria.api;

import java.math.BigDecimal;

/**
 * One synthetic booking: the literal JSON request body sent to the API and, defined separately,
 * the field values expected back. Expected values are never taken from a server response, and
 * they are deliberately not derived from the request body, so a mistake in either is detected.
 */
record BookingFixture(
        String requestBody,
        String firstname,
        String lastname,
        BigDecimal totalPrice,
        boolean depositPaid,
        String checkin,
        String checkout,
        String additionalNeeds) {
}
