package com.enterprise.framework.server;

import com.enterprise.framework.http.HttpRequest;
import com.enterprise.framework.http.HttpRequestParser;
import com.enterprise.framework.http.HttpResponse;
import com.enterprise.framework.http.HttpStatus;
import com.enterprise.framework.routing.RouteHandler;
import com.enterprise.framework.routing.Router;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

public class SimpleHttpServer {
    private final int port;
    private final String appContextPath;
    private final String staticBasePath;
    private final Router router;
    private final HttpRequestParser requestParser;
    private final StaticFileResolver staticFileResolver;

    public SimpleHttpServer(int port, String appContextPath, String staticBasePath, Router router) {
        this.port = port;
        this.appContextPath = appContextPath;
        this.staticBasePath = staticBasePath;
        this.router = router;
        this.requestParser = new HttpRequestParser();
        this.staticFileResolver = new StaticFileResolver();
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on http://localhost:" + port);
            while (true) {
                try (Socket clientSocket = serverSocket.accept()) {
                    handleClient(clientSocket);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private void handleClient(Socket clientSocket) throws Exception {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream output = clientSocket.getOutputStream()) {

            HttpRequest request = requestParser.parse(input);
            if (request == null) {
                return;
            }

            HttpResponse response = new HttpResponse();
            byte[] responseBody = resolveBody(request, response);
            writeResponse(output, response, responseBody);
        }
    }

    private byte[] resolveBody(HttpRequest request, HttpResponse response) {
        try {
            Optional<RouteHandler> handler = router.findHandler(request, appContextPath);
            if (handler.isPresent()) {
                response.setContentType("text/plain; charset=UTF-8");
                return router.execute(handler.get(), request, response);
            }

            byte[] staticBody = staticFileResolver.resolve(staticBasePath, request.getPath());
            if (staticBody != null) {
                response.setContentType(MimeTypes.forPath(request.getPath()));
                return staticBody;
            }

            response.setStatus(HttpStatus.NOT_FOUND, HttpStatus.reasonPhrase(HttpStatus.NOT_FOUND));
            response.setContentType("text/plain; charset=UTF-8");
            return "404 Not Found".getBytes(StandardCharsets.UTF_8);
        } catch (Exception ex) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.reasonPhrase(HttpStatus.INTERNAL_SERVER_ERROR));
            response.setContentType("text/plain; charset=UTF-8");
            return ("500 Internal Server Error\n" + ex.getMessage()).getBytes(StandardCharsets.UTF_8);
        }
    }

    private void writeResponse(OutputStream output, HttpResponse response, byte[] body) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8))) {
            writer.write("HTTP/1.1 " + response.getStatusCode() + " " + response.getStatusText() + "\r\n");
            writer.write("Content-Type: " + response.getContentType() + "\r\n");
            writer.write("Content-Length: " + body.length + "\r\n");
            writer.write("Connection: close\r\n");
            for (Map.Entry<String, String> header : response.getHeaders().entrySet()) {
                writer.write(header.getKey() + ": " + header.getValue() + "\r\n");
            }
            writer.write("\r\n");
            writer.flush();
            output.write(body);
            output.flush();
        }
    }
}
