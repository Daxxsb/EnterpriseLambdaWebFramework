package com.enterprise.framework.routing;

import com.enterprise.framework.http.HttpRequest;
import com.enterprise.framework.http.HttpResponse;

@FunctionalInterface
public interface RouteHandler {
    String handle(HttpRequest request, HttpResponse response) throws Exception;
}
