package com.bp.api.exceptions;

import java.util.Map;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class HttpException extends RuntimeException {

    // remove stacktrace
    @Override
    public Throwable fillInStackTrace() {
        return this;
    }

    private String message;
    private HttpStatus status;
    private String responseCode;
    private String responseDesc;

    public HttpException() {
    }

    public HttpException(String msg, HttpStatus status) {
        super(msg);
        this.message = msg;
        this.status = status;
    }

    public HttpException(Map<String, Object> msg, HttpStatus status) {
        super("error");
        this.message = "error";
        this.status = status;
        this.responseCode = msg.getOrDefault("responseCode", "Unknown error").toString();
        this.responseDesc = msg.getOrDefault("responseDesc", "Unknown error").toString();
    }

    public HttpStatus getStatus() {
        return this.status;
    }
}