package com.riskcontrol.common.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class BaseResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code;

    private String message;

    private T data;

    private Long timestamp;

    private String requestId;

    public BaseResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public BaseResponse(int code, String message) {
        this();
        this.code = code;
        this.message = message;
    }

    public BaseResponse(int code, String message, T data) {
        this();
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> BaseResponse<T> success() {
        return new BaseResponse<>(200, "success");
    }

    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(200, "success", data);
    }

    public static <T> BaseResponse<T> success(String message, T data) {
        return new BaseResponse<>(200, message, data);
    }

    public static <T> BaseResponse<T> fail() {
        return new BaseResponse<>(500, "fail");
    }

    public static <T> BaseResponse<T> fail(String message) {
        return new BaseResponse<>(500, message);
    }

    public static <T> BaseResponse<T> fail(int code, String message) {
        return new BaseResponse<>(code, message);
    }

    public boolean isSuccess() {
        return code == 200;
    }

    public boolean isFail() {
        return !isSuccess();
    }
}
