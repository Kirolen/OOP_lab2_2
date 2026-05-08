package com.lowcost.util;

import java.util.UUID;

public final class BookingReferenceGenerator {

    private BookingReferenceGenerator() {
    }

    public static String generate() {
        return "BK-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase();
    }
}