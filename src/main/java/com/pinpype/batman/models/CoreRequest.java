package com.pinpype.batman.models;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CoreRequest {
    private String serviceCode;
    private String xref;
    private String request;
    private String response;
    private String httpCode;
    private String httpDesc;
    private Long respTime;
    private OffsetDateTime dateLog;
    private String serverIp;

    @ToString.Exclude
    private Map<String, Object> dynamicProperties = new LinkedHashMap<>();

    public void removeProperty(String key) {
        dynamicProperties.remove(key);
    }

    public Object getProperty(String key) {
        return dynamicProperties.get(key);
    }

    public void setProperty(String key, Object value) {
        dynamicProperties.put(key, value);
    }

    public void setServiceCode(String serviceCode) {
        this.serviceCode = serviceCode;
        this.setProperty("service_code", serviceCode);
    }

    public void setXref(String xref) {
        this.xref = xref;
        this.setProperty("xref", xref);
    }

    public void setRequest(String request) {
        this.request = request;
        this.setProperty("request", request);
    }

    public void setResponse(String response) {
        this.response = response;
        this.setProperty("response", response);
    }

    public void setHttpCode(String httpCode) {
        this.httpCode = httpCode;
        this.setProperty("http_code", httpCode);
    }

    public void setHttpDesc(String httpDesc) {
        this.httpDesc = httpDesc;
        this.setProperty("http_desc", httpDesc);
    }

    public void setRespTime(Long respTime) {
        this.respTime = respTime;
        this.setProperty("resp_time", respTime);
    }

    public void setDateLog(OffsetDateTime dateLog) {
        this.dateLog = dateLog;
        this.setProperty("date_log", dateLog);
    }

    public void setServerIp(String serverIp) {
        this.serverIp = serverIp;
        this.setProperty("server_ip", serverIp);
    }
}
