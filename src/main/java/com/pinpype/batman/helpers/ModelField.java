package com.pinpype.batman.helpers;

public class ModelField {
    public static final String[] coreRequestFields = { "service_code", "xref", "request", "response",
            "http_code", "http_desc", "resp_time",
            "date_log", "server_ip" };

    public static final String[] userFields = { "id", "username", "email", "is_active",
            "is_deleted", "created_at", "updated_at" };

    public static final String[] roleFields = { "id", "name", "description",
    "is_deleted", "created_at", "updated_at"};
}
