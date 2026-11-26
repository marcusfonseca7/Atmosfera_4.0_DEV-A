package org.api.application.controller;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.entity.Atuadores;
import org.api.entity.Registro;
import org.api.entity.dao.AtuadoresDAO;
import org.api.entity.dao.RegistroDAO;
import org.api.infra.web.Exception.ResourceNotFoundException;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.api.service.json.TrataJsonOut.TrataJsonOut.converterListaParaJson;
import static org.api.service.json.TrataJsonOut.TrataJsonOut.extrairRegistroJson;

public class AtuadoresController {

    public static HttpContext atuador(HttpServer server, AtuadoresDAO atuadoresDAO) {
        return server.createContext("/api/teste/atudores", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path))
                throw new ResourceNotFoundException("O caminho não foi encontrado na api", "path");

            atuadoresDAO.cadastrarAtudores(new Atuadores(3, "nome",
                    true, LocalDateTime.of(2026, 11, 14, 22, 0, 1), 1), exchange);
        });
    }
}