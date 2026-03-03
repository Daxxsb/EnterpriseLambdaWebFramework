package com.enterprise.framework.http;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private int statusCode = 200;
    private String statusText = "OK";
    private String contentType = "text/plain; charset=UTF-8";
    private final Map<String, String> headers = new LinkedHashMap<>();

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusText() {
        return statusText;
    }

    public String getContentType() {
        return contentType;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setStatus(int statusCode, String statusText) {
        this.statusCode = statusCode;
        this.statusText = statusText;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void addHeader(String name, String value) {
        headers.put(name, value);
    }

    public byte[] bodyFromString(String body) {
        return body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
    }
}
