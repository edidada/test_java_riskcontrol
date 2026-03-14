package com.riskcontrol.common.util;

import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class IdUtils {

    private static final Logger logger = LoggerFactory.getLogger(IdUtils.class);

    private IdUtils() {
    }

    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String generateId(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "");
    }

    public static boolean isValidId(String id) {
        if (StrUtil.isBlank(id)) {
            return false;
        }
        return id.length() == 32 || id.length() > 32;
    }

    public static String generateOrderId() {
        return "ORDER" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).replace("-", "");
    }

    public static String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).replace("-", "");
    }

    public static String generateTraceId() {
        return "TRACE" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).replace("-", "");
    }

    public static String generateEventId() {
        return "EVENT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).replace("-", "");
    }
}
