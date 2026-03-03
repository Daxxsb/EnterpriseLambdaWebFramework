package com.enterprise.framework.app;

import static com.enterprise.framework.framework.WebFramework.contextPath;
import static com.enterprise.framework.framework.WebFramework.get;
import static com.enterprise.framework.framework.WebFramework.port;
import static com.enterprise.framework.framework.WebFramework.start;
import static com.enterprise.framework.framework.WebFramework.staticfiles;

public class App {
    public static void main(String[] args) throws Exception {
        port(8080);
        contextPath("/App");
        staticfiles("/webroot");

        get("/hello", (req, resp) -> "Hello " + req.getValues("name"));

        get("/pi", (req, resp) -> String.valueOf(Math.PI));

        start();
    }
}
