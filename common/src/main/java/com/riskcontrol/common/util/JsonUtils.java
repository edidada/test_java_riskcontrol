package com.riskcontrol.common.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class JsonUtils {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);

    private JsonUtils() {
    }

    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return JSON.toJSONString(object);
        } catch (Exception e) {
            logger.error("JSON序列化失败: {}", object, e);
            return null;
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        if (Strings.isNullOrEmpty(json)) {
            return null;
        }
        try {
            return JSON.parseObject(json, clazz);
        } catch (Exception e) {
            logger.error("JSON反序列化失败: {}", json, e);
            return null;
        }
    }

    public static JSONObject toJsonObject(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return JSON.parseObject(toJson(object));
        } catch (Exception e) {
            logger.error("转换为JSONObject失败: {}", object, e);
            return null;
        }
    }

    public static Map<String, Object> toMap(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return JSON.parseObject(toJson(object), Map.class);
        } catch (Exception e) {
            logger.error("转换为Map失败: {}", object, e);
            return Maps.newHashMap();
        }
    }

    public static <T> T merge(T target, T source) {
        if (target == null || source == null) {
            return target;
        }
        String targetJson = toJson(target);
        String sourceJson = toJson(source);
        JSONObject targetObj = toJsonObject(targetJson);
        JSONObject sourceObj = toJsonObject(sourceJson);
        targetObj.putAll(sourceObj);
        return fromJson(targetObj.toJSONString(), (Class<T>) target.getClass());
    }
}
