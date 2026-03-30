package org.example.model.util;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;

/**
 * Starts an embedded Jetty server on port 7070.
 * Swagger UI is accessible at http://localhost:7070
 * The raw OpenAPI spec is served at http://localhost:7070/openapi.yaml
 */
public class SwaggerUiServer {

    private static final int PORT = 7070;
    private static Server server;

    public static void start() {
        if (server != null && server.isRunning()) return;

        server = new Server(PORT);

        ServletContextHandler ctx = new ServletContextHandler();
        ctx.setContextPath("/");

        // Serve the openapi.yaml file
        ctx.addServlet(new ServletHolder(new HttpServlet() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
                try (InputStream is = SwaggerUiServer.class.getClassLoader()
                        .getResourceAsStream("openapi.yaml")) {
                    if (is == null) {
                        res.sendError(404, "openapi.yaml not found");
                        return;
                    }
                    res.setContentType("application/yaml");
                    res.setCharacterEncoding("UTF-8");
                    res.getOutputStream().write(is.readAllBytes());
                }
            }
        }), "/openapi.yaml");

        // Serve Swagger UI HTML (self-contained, loads from CDN)
        ctx.addServlet(new ServletHolder(new HttpServlet() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
                res.setContentType("text/html;charset=UTF-8");
                res.getWriter().write(buildSwaggerHtml());
            }
        }), "/");

        server.setHandler(ctx);

        Thread thread = new Thread(() -> {
            try {
                server.start();
                System.out.println("[SwaggerUI] Running at http://localhost:" + PORT);
                server.join();
            } catch (Exception e) {
                System.err.println("[SwaggerUI] Failed to start: " + e.getMessage());
            }
        }, "swagger-ui-server");
        thread.setDaemon(true); // dies with the app
        thread.start();
    }

    public static void stop() {
        if (server != null && server.isRunning()) {
            try { server.stop(); } catch (Exception ignored) {}
        }
    }

    public static int getPort() { return PORT; }

    private static String buildSwaggerHtml() {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Library API – Swagger UI</title>
              <link rel="stylesheet" href="https://unpkg.com/swagger-ui-dist@5/swagger-ui.css">
            </head>
            <body>
              <div id="swagger-ui"></div>
              <script src="https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
              <script src="https://unpkg.com/swagger-ui-dist@5/swagger-ui-standalone-preset.js"></script>
              <script>
                window.onload = () => {
                  SwaggerUIBundle({
                    url: "/openapi.yaml",
                    dom_id: '#swagger-ui',
                    presets: [SwaggerUIBundle.presets.apis, SwaggerUIStandalonePreset],
                    layout: "StandaloneLayout",
                    deepLinking: true,
                    defaultModelsExpandDepth: 2,
                    defaultModelExpandDepth: 2
                  });
                };
              </script>
            </body>
            </html>
            """;
    }
}
