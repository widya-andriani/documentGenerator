package com.example.documentgenerator.utils;

public class NumberUtils {

    public static String toAmountFormat(long amount) {
        String amountSTr = String.valueOf(amount);
        int length = amountSTr.length();

        StringBuilder sb = new StringBuilder(amountSTr);

        int position = 0;
        for(int index = length; index > 0; index--) {

            if(position == 3) {
                sb.insert(index, ".");
                position = 0;
            }
            position++;

        }
        return sb.toString();
    }

    public static String toAmountFormatIDR(long amount) {
        return "IDR " + toAmountFormat(amount);
    }

    public static String toAmountNegativeFormatIDR(long amount) {
        return "-IDR " + toAmountFormat(amount);
    }

    public static String toAmountFormatRp(long amount) {
        return "Rp " + toAmountFormat(amount);
    }

    public static String toAmountNegativeFormatRp(long amount) {
        return "-Rp " + toAmountFormat(amount);
    }

    public static long toAmountLongIDR(String idrAmount) {
        if(idrAmount.length() > 4) {
            String data = idrAmount.substring(4).replaceAll("\\s", "");;
            String result = data.replaceAll("\\.", "");
            return Long.parseLong(result);
        }
        return 0;
    }

    public static long toAmountLongNegativeIDR(String idrAmount) {
        if(idrAmount.length() > 6) {
            String data = idrAmount.substring(6).replaceAll("\\s", "");;
            String result = data.replaceAll("\\.", "");
            return Long.parseLong(result);
        }
        return 0;
    }

    public static String toCounterFormat(long count){
        return paddingLeft(String.valueOf(count), '0', 4);
    }

    public static String paddingLeft(String inputString, char ch, int maxLength) {

        if (inputString.length() >= maxLength) {
            return inputString;
        }
        StringBuilder sb = new StringBuilder();
        while (sb.length() < maxLength - inputString.length()) {
            sb.append(ch);
        }
        sb.append(inputString);
        return sb.toString();
    }

}
