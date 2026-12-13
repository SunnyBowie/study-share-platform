package com.example.share.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class TimeUtil {

    private TimeUtil() {
    }

    public static String format(String millis) {
        try {
            long t = Long.parseLong(millis);
            return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date(t));
        } catch (Exception e) {
            return "";
        }
    }
}
