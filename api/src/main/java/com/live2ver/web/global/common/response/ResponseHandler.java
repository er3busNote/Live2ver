package com.live2ver.web.global.common.response;

import org.springframework.http.HttpStatus;

public record ResponseHandler<T>(int status, String message, T data) {
    public static <T> ResponseHandler<T> of(HttpStatus status, String message, T data) {
        return new ResponseHandler<>(status.value(), message, data);
    }

    public static <T> ResponseHandler<T> of(HttpStatus status, String message) {
        return new ResponseHandler<>(status.value(), message, null);
    }
}
