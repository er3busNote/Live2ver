package com.live2ver.web.global.error.response;

import com.live2ver.web.global.common.response.ResponseHandler;
import com.live2ver.web.global.error.type.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseHandler<?> handleUsernameNotFound(UsernameNotFoundException ex) {
        return ResponseHandler.of(HttpStatus.UNAUTHORIZED, ex.getMessage() == null ? ErrorCode.USERNAME_NOT_FOUND_ERROR.getMessage() : ex.getMessage());
    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseHandler<?> handleBadCredentials(BadCredentialsException ex) {
        return ResponseHandler.of(HttpStatus.UNAUTHORIZED, ex.getMessage() == null ? ErrorCode.BAD_CREDENTIAL_ERROR.getMessage() : ex.getMessage());
    }
    @ExceptionHandler(Exception.class)
    public ResponseHandler<?> handleOtherExceptions(Exception ex) throws Exception {
        if (ex instanceof NoResourceFoundException) throw ex;
        return ResponseHandler.of(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage() == null ? ErrorCode.INTERNAL_SERVER_ERROR.getMessage() : ex.getMessage());
    }
}
