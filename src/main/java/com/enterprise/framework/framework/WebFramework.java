package com.enterprise.framework.framework;

import com.enterprise.framework.routing.RouteHandler;
import com.enterprise.framework.routing.Router;
import com.enterprise.framework.server.SimpleHttpServer;

import java.io.IOException;

public final class WebFramework {
    private static final Router ROUTER = new Router();
    private static String staticBasePath = "/webroot";
    private static int port = 8080;
    private static String appContextPath = "/App";

    private WebFramework() {
    }

    public static void staticfiles(String path) {
        staticBasePath = path;
    }

    public static void get(String path, RouteHandler handler) {
        ROUTER.registerGet(path, handler);
    }

    public static void port(int value) {
        port = value;
    }

    public static void contextPath(String value) {
        appContextPath = value;
    }

    public static void start() throws IOException {
        SimpleHttpServer server = new SimpleHttpServer(port, appContextPath, staticBasePath, ROUTER);
        server.start();
    }
}
