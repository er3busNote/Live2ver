package com.live2ver.web.common.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class DateUtil {
    private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC);

    private DateUtil() {}

    public static Instant nowUtc() {
        return Instant.now();
    }

    public static String formatIsoUtc(Instant instant) {
        return instant == null ? null : ISO_UTC.format(instant);
    }
}
