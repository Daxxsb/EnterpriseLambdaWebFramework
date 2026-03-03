# Enterprise Lambda Web Framework

Lightweight web framework implemented from scratch with core Java and standard libraries only.

## Project Description

This project extends a basic HTTP server into a minimal web framework that supports:

- Lambda-based REST route registration (`get(...)`)
- HTTP query parameter extraction
- Static file configuration (`staticfiles(...)`)
- Static file serving from `target/classes/webroot`
- Example application with dynamic and static endpoints

No third-party web frameworks are used.

## Architecture

The solution follows layered separation of concerns:

- **server**: low-level HTTP server loop and socket I/O
- **http**: request/response abstraction and HTTP parsing
- **routing**: route registration and handler resolution
- **framework**: public façade API (`get`, `staticfiles`, `start`)
- **app**: example application bootstrapping framework usage

### Main Classes

- `SimpleHttpServer`: accepts connections, parses requests, delegates to router/static resolver, writes HTTP responses.
- `HttpRequestParser`: parses request line, headers, and query parameters manually.
- `Router`: maps GET paths to lambda handlers (`RouteHandler`).
- `WebFramework`: static façade used by application code.
- `StaticFileResolver`: serves files from classpath static root.

## Maven Structure

```text
src/
 └─ main/
    ├─ java/com/enterprise/framework/
    │  ├─ app/
    │  ├─ framework/
    │  ├─ http/
    │  ├─ routing/
    │  └─ server/
    └─ resources/webroot/
```

## How to Run

### 1) Compile

```bash
mvn clean package
```

### 2) Execute

```bash
mvn exec:java
```

Server starts at:

- `http://localhost:8080`

## Endpoints to Test

### Dynamic routes (lambda handlers)

- `http://localhost:8080/App/hello?name=Pedro`
- `http://localhost:8080/App/pi`

### Static resources

- `http://localhost:8080/index.html`
- `http://localhost:8080/styles.css`
- `http://localhost:8080/app.js`

## Example Framework Usage

```java
public static void main(String[] args) throws Exception {
    staticfiles("/webroot");

    get("/hello", (req, resp) -> "Hello " + req.getValues("name"));

    get("/pi", (req, resp) -> String.valueOf(Math.PI));

    start();
}
```

## Notes

- Static resources are loaded from classpath (`target/classes/webroot`).
- Query parsing is manual and UTF-8 decoded.
- The code is intentionally minimal and extensible within course scope.
