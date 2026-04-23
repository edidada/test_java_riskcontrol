package com.riskcontrol.api.controller;

import com.riskcontrol.common.response.BaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.riskcontrol.api.controller")
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Void> handleIllegalArgument(IllegalArgumentException ex) {
        return BaseResponse.fail(400, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public BaseResponse<Void> handleIllegalState(IllegalStateException ex) {
        return BaseResponse.fail(409, ex.getMessage());
    }
}
