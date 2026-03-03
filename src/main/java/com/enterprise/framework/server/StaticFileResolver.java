package com.enterprise.framework.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class StaticFileResolver {

    public byte[] resolve(String staticBasePath, String requestPath) throws IOException {
        String normalizedBase = normalizeBase(staticBasePath);
        String normalizedRequestPath = normalizeRequestPath(requestPath);

        String resourcePath = normalizedBase + normalizedRequestPath;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                return null;
            }
            return readAllBytes(inputStream);
        }
    }

    private String normalizeBase(String staticBasePath) {
        String base = staticBasePath == null ? "webroot" : staticBasePath.trim();
        if (base.startsWith("/")) {
            base = base.substring(1);
        }
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    private String normalizeRequestPath(String requestPath) {
        String path = requestPath;
        if (path == null || path.isBlank() || "/".equals(path)) {
            return "/index.html";
        }
        return path.startsWith("/") ? path : "/" + path;
    }

    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int read;
        while ((read = inputStream.read(data)) != -1) {
            buffer.write(data, 0, read);
        }
        return buffer.toByteArray();
    }
}
