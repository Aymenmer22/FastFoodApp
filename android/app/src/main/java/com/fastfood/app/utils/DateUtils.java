package com.fastfood.app.utils;

public final class DateUtils {

    private DateUtils() {}

    // "2026-12-05T12:23:27.123" -> "05/12/2026 12:23" (ou "05/12/2026" sans l'heure)
    public static String format(String iso, boolean withTime) {
        if (iso == null || iso.length() < 10) return iso == null ? "" : iso;
        String date = iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
        if (withTime && iso.length() >= 16) {
            return date + " " + iso.substring(11, 16);
        }
        return date;
    }
}
