package com.enterprise.framework.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {

    public HttpRequest parse(BufferedReader input) throws IOException {
        String requestLine = input.readLine();
        if (requestLine == null || requestLine.isBlank()) {
            return null;
        }

        String[] firstLineParts = requestLine.split(" ");
        if (firstLineParts.length < 3) {
            throw new IOException("Invalid HTTP request line: " + requestLine);
        }

        String method = firstLineParts[0];
        String rawPath = firstLineParts[1];
        String httpVersion = firstLineParts[2];

        Map<String, String> headers = parseHeaders(input);

        String path = extractPath(rawPath);
        Map<String, String> queryParams = parseQueryParams(rawPath);

        return new HttpRequest(method, path, rawPath, httpVersion, headers, queryParams);
    }

    private Map<String, String> parseHeaders(BufferedReader input) throws IOException {
        Map<String, String> headers = new HashMap<>();
        String line;
        while ((line = input.readLine()) != null && !line.isBlank()) {
            int separator = line.indexOf(':');
            if (separator > 0) {
                String name = line.substring(0, separator).trim().toLowerCase();
                String value = line.substring(separator + 1).trim();
                headers.put(name, value);
            }
        }
        return headers;
    }

    private String extractPath(String rawPath) {
        int queryIndex = rawPath.indexOf('?');
        return queryIndex >= 0 ? rawPath.substring(0, queryIndex) : rawPath;
    }

    private Map<String, String> parseQueryParams(String rawPath) {
        Map<String, String> params = new HashMap<>();
        int queryIndex = rawPath.indexOf('?');
        if (queryIndex < 0 || queryIndex == rawPath.length() - 1) {
            return params;
        }

        String query = rawPath.substring(queryIndex + 1);
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            if (pair.isBlank()) {
                continue;
            }
            int eq = pair.indexOf('=');
            String key;
            String value;
            if (eq < 0) {
                key = decode(pair);
                value = "";
            } else {
                key = decode(pair.substring(0, eq));
                value = decode(pair.substring(eq + 1));
            }
            params.put(key, value);
        }
        return params;
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
