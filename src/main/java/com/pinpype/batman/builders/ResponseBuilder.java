package com.pinpype.batman.builders;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class ResponseBuilder {
    private Map<String, Object> response;
    private final String method;
    private final String path;
    private final int status;
    private final String message;
    private final Object data;
    private final Object errors;
    private final String timestamp;

    public ResponseBuilder() {
        this.response = new HashMap<String, Object>();
        this.method = null;
        this.path = null;
        this.status = HttpStatus.OK.value();
        this.message = null;
        this.data = null;
        this.errors = null;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    }

    public ResponseBuilder setMethod(String method) {
        this.response.put("method", method);
        return this;
    }

    public ResponseBuilder setPath(String path) {
        this.response.put("path", path);
        return this;
    }

    public ResponseBuilder setStatus(HttpStatus status) {
        this.response.put("status", status.value());
        return this;
    }

    public ResponseBuilder setData(Object data) {
        this.response.put("data", data);
        return this;
    }

    public ResponseBuilder setMessage(String message) {
        this.response.put("message", message);
        return this;
    }

    public ResponseBuilder setTimestamp() {
        this.response.put("timestamp", this.timestamp);
        return this;
    }

    public ResponseBuilder setErrors(Object errors) {
        this.response.put("errors", errors);
        return this;
    }

    public Map<String, Object> getResponse() {
        return this.response;
    }

}