package com.riskcontrol.common.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

public class CollectionUtils {

    private CollectionUtils() {
    }

    public static <T> boolean isEmpty(List<T> list) {
        return list == null || list.isEmpty();
    }

    public static <T> boolean isNotEmpty(List<T> list) {
        return !isEmpty(list);
    }

    public static <T> T getFirst(List<T> list) {
        if (isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public static <T> T getLast(List<T> list) {
        if (isEmpty(list)) {
            return null;
        }
        return list.get(list.size() - 1);
    }

    public static <T> boolean contains(List<T> list, T element) {
        return list != null && list.contains(element);
    }

    public static <T> int size(List<T> list) {
        return list == null ? 0 : list.size();
    }

    public static <T> List<T> concat(List<T>... lists) {
        return Arrays.stream(lists)
                .filter(list -> list != null && !list.isEmpty())
                .flatMap(List::stream)
                .toList();
    }

    public static boolean isBlank(String str) {
        return StringUtils.isBlank(str);
    }

    public static boolean isNotBlank(String str) {
        return StringUtils.isNotBlank(str);
    }

    public static String join(List<String> list, String separator) {
        if (isEmpty(list)) {
            return "";
        }
        return StringUtils.join(list, separator);
    }

    public static String joinWithAnd(List<String> list) {
        return join(list, " AND ");
    }

    public static String joinWithOr(List<String> list) {
        return join(list, " OR ");
    }
}
