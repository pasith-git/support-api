package com.pinpype.batman.exceptions;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class HttpException extends RuntimeException {
    private String message;
    private HttpStatus status;

    public HttpException() {
    }

    public HttpException(String msg, HttpStatus status) {
        super(msg);
        this.message = msg;
        this.status = status;
    }

    public HttpStatus getStatus() {
        return this.status;
    }
}