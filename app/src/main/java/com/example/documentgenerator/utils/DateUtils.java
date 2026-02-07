package com.example.documentgenerator.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private static final long MILLIS_IN_A_DAY = 1000 * 60 * 60 * 24;
    public static final String DATE_PATTERN_EEEE_dd_MM_yyyy = "EEEE, dd-MM-yyyy";
    public static SimpleDateFormat day_dd_MM_yyyy = new SimpleDateFormat(DATE_PATTERN_EEEE_dd_MM_yyyy, new Locale("id","ID"));


    public static final String DATE_PATTERN_yyMMdd = "yyMMdd";
    public static final String DATE_PATTERN_dd_mm_yyyy = "dd/MM/yyyy";
    public static final String TIME_PATTERN_HH_mm_ss = "HH:mm:ss";
    public static final String TIME_PATTERN_HH_mm = "HH:mm";
    public static final String DATE_PATTERN_yy = "yy";
    public static final String DATE_PATTERN_MM = "MM";
    public static final String DATE_PATTERN_dd = "dd";
    public static final String DATE_PATTERN_MMdd = "MMdd";
    public static final String TIME_PATTERN_HHmmss = "HHmmss";
    public static final String DATE_PATTERN_ddMMyyHHmmSS = "ddMMyyHHmmss";
    public static final String DATE_PATTERN_ddMMyyyyHHmmSS = "ddMMyyyyHHmmss";
    public static final String DATE_PATTERN_ddMMyy = "ddMMyy";
    public static final String DATE_PATTERN_yyyyMMddHHmmss = "yyyyMMddHHmmss";
    public static final String DATE_PATTERN_yyyMMdd = "yyyMMdd";
    public static final String DATE_TIME_PATTERN_2 = "yyMMddHHmmss";
    public static final String DATE_PATTERN_4 = "yyyMMdd";
    public static final String DATE_TIME_PATTERN_MMddHHmmss = "MMddHHmmss";
    public static final String DATE_PATTERN_ddMMMyyyy = "dd MMM yyyy";
    public static final String DATE_PATTERN_yyyy = "yyyy";
    public static final String DATE_PATTERN_ddMMyyyy = "ddMMyyyy";
    public static final String DATE_PATTERN_dd_MMMM_yyyy = "dd MMMM yyyy";

    public static String getDateTimeNow(String pattern) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatTime = new SimpleDateFormat(pattern, new Locale("id", "ID"));
        return formatTime.format(calendar.getTime());
    }

    public static Date unpackLong(long longFormat) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.MILLISECOND, (int) (longFormat % 1000));
        longFormat /= 1000;
        calendar.set(Calendar.SECOND, (int) (longFormat % 100));
        longFormat /= 100;
        calendar.set(Calendar.MINUTE, (int) (longFormat % 100));
        longFormat /= 100;
        calendar.set(Calendar.HOUR_OF_DAY, (int) (longFormat % 100));
        longFormat /= 100;
        calendar.set(Calendar.DATE, (int) (longFormat % 100));
        longFormat /= 100;
        calendar.set(Calendar.MONTH, (int) (longFormat % 100) - 1);
        longFormat /= 100;
        calendar.set(Calendar.YEAR, (int) longFormat);
        return calendar.getTime();
    }

    public static long packAsLong(Date theDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(theDate);
        long date = calendar.get(Calendar.YEAR);
        date *= 100;
        date += calendar.get(Calendar.MONTH) + 1;
        date *= 100;
        date += calendar.get(Calendar.DATE);
        date *= 100;
        date += calendar.get(Calendar.HOUR_OF_DAY);
        date *= 100;
        date += calendar.get(Calendar.MINUTE);
        date *= 100;
        date += calendar.get(Calendar.SECOND);
        date *= 1000;
        date += calendar.get(Calendar.MILLISECOND);    // 1/10 seconds precision
        return date;
    }

    public static String getTimeForPrint(String time) {
        try {
            time = time == null ? "" : time;
            if (time.length() != 4) {
                return "";
            }
            return time.substring(0, 2) + ":" + time.substring(2, 4) + ":" + time.substring(4, 6);
        } catch (Exception e) {
            return "";
        }
    }

    public static Date strToDate(String date, String format) {
        Date dateResult;
        try {
            dateResult = new SimpleDateFormat(format, new Locale("id", "ID")).parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
        return dateResult;
    }

    public static String dateChangeFormat(String date, String formatBefore, String formatAfter) {
        try {
            String dateResult = "";

            if (date.isEmpty()) {
                return dateResult;
            }
            Date dateFormat = strToDate(date, formatBefore);

            if(dateFormat == null) {
                return date;
            }

            dateResult = dateToStr(dateFormat, formatAfter);
            return dateResult;
        } catch (NullPointerException e) {
            return "";
        }
    }

    public static String dateToStr(Date date, String format) {
        SimpleDateFormat formatDate = new SimpleDateFormat(format, new Locale("id", "ID"));
        return formatDate.format(date);
    }
}
