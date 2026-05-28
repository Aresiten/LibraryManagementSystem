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
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = is.read(buffer)) != -1) {
                        res.getOutputStream().write(buffer, 0, bytesRead);
                    }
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
        return "<!DOCTYPE html>\n" +
            "<html lang=\"en\">\n" +
            "<head>\n" +
            "  <meta charset=\"UTF-8\">\n" +
            "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n" +
            "  <title>Library API – Swagger UI</title>\n" +
            "  <link rel=\"stylesheet\" href=\"https://unpkg.com/swagger-ui-dist@5/swagger-ui.css\">\n" +
            "</head>\n" +
            "<body>\n" +
            "  <div id=\"swagger-ui\"></div>\n" +
            "  <script src=\"https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js\"></script>\n" +
            "  <script src=\"https://unpkg.com/swagger-ui-dist@5/swagger-ui-standalone-preset.js\"></script>\n" +
            "  <script>\n" +
            "    window.onload = () => {\n" +
            "      SwaggerUIBundle({\n" +
            "        url: \"/openapi.yaml\",\n" +
            "        dom_id: '#swagger-ui',\n" +
            "        presets: [SwaggerUIBundle.presets.apis, SwaggerUIStandalonePreset],\n" +
            "        layout: \"StandaloneLayout\",\n" +
            "        deepLinking: true,\n" +
            "        defaultModelsExpandDepth: 2,\n" +
            "        defaultModelExpandDepth: 2\n" +
            "      });\n" +
            "    };\n" +
            "  </script>\n" +
            "</body>\n" +
            "</html>";
    }
}
