package dev.junghyeon.everytime.utils;

import org.apache.commons.lang3.time.DateFormatUtils;

import java.util.Date;

public class DateUtil {
    public static final long MINUTE_IN_MILLIS = 60 * 1000;
    public static final long HOUR_IN_MILLIS = 60 * 60 * 1000;

    public static String format(Date date) {
        String formattedDate = null;
        long diffInMillis = (new Date()).getTime() - date.getTime();
        if (diffInMillis < DateUtil.MINUTE_IN_MILLIS) {
            formattedDate = "방금";
        } else if (diffInMillis < DateUtil.HOUR_IN_MILLIS) {
            formattedDate = (diffInMillis / 60 / 1000) + "분 전";
        } else {
            formattedDate = DateFormatUtils.format(date, "MM/dd HH:mm");
        }
        return formattedDate;
    }
}
