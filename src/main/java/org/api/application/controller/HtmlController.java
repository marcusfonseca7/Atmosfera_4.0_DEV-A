package org.api.application.controller;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.Main;
import org.api.infra.web.Exception.ResourceNotFoundException;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.InputStream;
import java.io.OutputStream;

public class HtmlController {
    public static HttpContext sites(HttpServer server){
        return server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();
            System.out.println(path);

            if (path.equals("/")) {
                path = "/dashboard.html";
            }

            if (path.contains("..")){
                ProblemDetails.buildProblem(exchange, Status.FORBIDDEN, "Requisição recusada", path, null);
                return;
            }


            String resourcePath = "/public" + path;

            try (InputStream is = Main.class.getResourceAsStream(resourcePath)) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();

                    if (path.endsWith(".html")) {
                        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    } else if (path.endsWith(".css")) {
                        exchange.getResponseHeaders().set("Content-Type", "text/css; charset=UTF-8");
                    } else if (path.endsWith(".js")) {
                        exchange.getResponseHeaders().set("Content-Type", "application/javascript; charset=UTF-8");
                    } else if (path.endsWith(".png")) {
                        exchange.getResponseHeaders().set("Content-Type", "image/png");
                    } else if (path.endsWith(".jpg") || path.endsWith(".jpeg")) {
                        exchange.getResponseHeaders().set("Content-Type", "image/jpeg");
                    } else if (path.endsWith(".svg")) {
                        exchange.getResponseHeaders().set("Content-Type", "image/svg+xml");
                    }

                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                } else {
                    throw new ResourceNotFoundException(
                            String.format("Aplicação não encontrou nenhum endpoint '%s'", path),
                            "página"
                    );
                }
            }

        });
    }
}
