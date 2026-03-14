package com.riskcontrol.common.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Random;

public class RandomUtils {

    private static final String CHAR_POOL = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    private static final String NUMBER_POOL = "0123456789";

    private static final Random RANDOM = new Random();

    private RandomUtils() {
    }

    public static int getRandomInt(int bound) {
        return RANDOM.nextInt(bound);
    }

    public static long getRandomLong() {
        return RANDOM.nextLong();
    }

    public static boolean getRandomBoolean() {
        return RANDOM.nextBoolean();
    }

    public static String getRandomString(int length) {
        if (length <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(CHAR_POOL.length());
            sb.append(CHAR_POOL.charAt(index));
        }
        return sb.toString();
    }

    public static String getRandomNumber(int length) {
        if (length <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(NUMBER_POOL.length());
            sb.append(NUMBER_POOL.charAt(index));
        }
        return sb.toString();
    }

    public static int getRandomIntRange(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min must be less than or equal to max");
        }
        return RANDOM.nextInt(max - min + 1) + min;
    }

    public static double getRandomDouble() {
        return RANDOM.nextDouble();
    }

    public static double getRandomDoubleRange(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("min must be less than or equal to max");
        }
        return RANDOM.nextDouble() * (max - min) + min;
    }

    public static String generateCaptcha(int length) {
        return getRandomNumber(length);
    }

    public static String generateTradeNo() {
        return "TRADE" + System.currentTimeMillis() + getRandomNumber(6);
    }

    public static String generateRefundNo() {
        return "REFUND" + System.currentTimeMillis() + getRandomNumber(6);
    }

    public static String generateCouponNo() {
        return "COUPON" + System.currentTimeMillis() + getRandomString(8).toUpperCase();
    }
}
