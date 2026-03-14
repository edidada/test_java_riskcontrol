package com.riskcontrol.common.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern MOBILE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$");

    private static final Pattern PHONE_PATTERN = Pattern.compile("^((\\+86)|(86))?(1[3-9])\\d{9}$");

    private static final Pattern URL_PATTERN = Pattern.compile("^(https?|ftp)://[^\\s/$.?#].[^\\s]*$");

    private static final Pattern IP_PATTERN = Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");

    private ValidationUtils() {
    }

    public static boolean isMobile(String mobile) {
        return StringUtils.isNotEmpty(mobile) && MOBILE_PATTERN.matcher(mobile).matches();
    }

    public static boolean isEmail(String email) {
        return StringUtils.isNotEmpty(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isIdCard(String idCard) {
        return StringUtils.isNotEmpty(idCard) && ID_CARD_PATTERN.matcher(idCard).matches();
    }

    public static boolean isPhone(String phone) {
        return StringUtils.isNotEmpty(phone) && PHONE_PATTERN.matcher(phone).matches();
    }

    public static boolean isUrl(String url) {
        return StringUtils.isNotEmpty(url) && URL_PATTERN.matcher(url).matches();
    }

    public static boolean isIp(String ip) {
        return StringUtils.isNotEmpty(ip) && IP_PATTERN.matcher(ip).matches();
    }

    public static boolean isNotEmpty(String str) {
        return StringUtils.isNotEmpty(str);
    }

    public static boolean isBlank(String str) {
        return StringUtils.isBlank(str);
    }

    public static boolean isNotBlank(String str) {
        return StringUtils.isNotBlank(str);
    }

    public static boolean isNumeric(String str) {
        return StringUtils.isNumeric(str);
    }

    public static boolean isAlpha(String str) {
        return StringUtils.isAlpha(str);
    }

    public static boolean isAlphanumeric(String str) {
        return StringUtils.isAlphanumeric(str);
    }

    public static int getLength(String str) {
        return StringUtils.length(str);
    }

    public static String trim(String str) {
        return StringUtils.trim(str);
    }

    public static String emptyToDefault(String str, String defaultValue) {
        return StringUtils.defaultIfEmpty(str, defaultValue);
    }
}
