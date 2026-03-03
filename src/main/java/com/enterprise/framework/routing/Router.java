package com.enterprise.framework.routing;

import com.enterprise.framework.http.HttpRequest;
import com.enterprise.framework.http.HttpResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Router {
    private final Map<String, RouteHandler> getRoutes = new HashMap<>();

    public void registerGet(String path, RouteHandler handler) {
        getRoutes.put(normalizePath(path), handler);
    }

    public Optional<RouteHandler> findHandler(HttpRequest request, String appContextPath) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return Optional.empty();
        }

        String contextPath = normalizeContext(appContextPath);
        String requestPath = request.getPath();
        if (!requestPath.startsWith(contextPath)) {
            return Optional.empty();
        }

        String relativePath = requestPath.substring(contextPath.length());
        if (relativePath.isBlank()) {
            relativePath = "/";
        }
        if (!relativePath.startsWith("/")) {
            relativePath = "/" + relativePath;
        }

        return Optional.ofNullable(getRoutes.get(normalizePath(relativePath)));
    }

    public byte[] execute(RouteHandler handler, HttpRequest request, HttpResponse response) throws Exception {
        String body = handler.handle(request, response);
        return response.bodyFromString(body);
    }

    private String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        if (!path.startsWith("/")) {
            return "/" + path;
        }
        return path;
    }

    private String normalizeContext(String contextPath) {
        String normalized = normalizePath(contextPath);
        if (normalized.endsWith("/") && normalized.length() > 1) {
            return normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
