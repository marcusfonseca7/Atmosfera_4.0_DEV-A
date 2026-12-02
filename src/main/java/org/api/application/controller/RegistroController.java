package org.api.application.controller;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.entity.Registro;
import org.api.entity.dao.RegistroDAO;
import org.api.infra.web.Exception.ResourceNotFoundException;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;
import org.api.application.service.json.TrataJsonOut.TrataJsonOut;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.api.application.service.json.TrataJsonOut.TrataJsonOut.extrairRegistroJson;

public class RegistroController {
    public static HttpContext registro(HttpServer server, RegistroDAO registroDAO) {
        return server.createContext("/api/registros", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path)) {
                throw new ResourceNotFoundException("O caminho não foi encontrado na api", "path");
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                InputStream is = exchange.getRequestBody();
                registroDAO.setExchage(exchange);
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                Registro reg = extrairRegistroJson(body);
                RegistroDAO.salvar(reg);

            } else if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {

                List<Registro> lista = RegistroDAO.listarUltimos();
                String json = TrataJsonOut.registroConvertToListJson(lista);
                System.out.println(json);

                ProblemDetails.buildProblem(exchange, Status.OK, null, json, null);

            } else {
                throw new ResourceNotFoundException(
                        String.format("Aplicação não encontrou nenhum endpoint '%s'", exchange.getRequestMethod()),
                        "endpoint"
                );
            }
        });
    }
}