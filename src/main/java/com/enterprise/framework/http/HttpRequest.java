package com.enterprise.framework.http;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private final String method;
    private final String path;
    private final String rawPath;
    private final String httpVersion;
    private final Map<String, String> headers;
    private final Map<String, String> queryParams;

    public HttpRequest(
            String method,
            String path,
            String rawPath,
            String httpVersion,
            Map<String, String> headers,
            Map<String, String> queryParams
    ) {
        this.method = method;
        this.path = path;
        this.rawPath = rawPath;
        this.httpVersion = httpVersion;
        this.headers = Collections.unmodifiableMap(new HashMap<>(headers));
        this.queryParams = Collections.unmodifiableMap(new HashMap<>(queryParams));
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getRawPath() {
        return rawPath;
    }

    public String getHttpVersion() {
        return httpVersion;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getHeader(String name) {
        return headers.get(name.toLowerCase());
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public String getValues(String key) {
        return queryParams.getOrDefault(key, "");
    }
}
