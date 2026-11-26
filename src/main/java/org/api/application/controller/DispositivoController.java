package org.api.application.controller;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.entity.Dispositivo;
import org.api.entity.dao.DispositivoDAO;
import org.api.infra.web.Exception.ResourceNotFoundException;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;
import org.api.service.json.TrataJsonOut.TrataJsonOut;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

import static org.api.service.json.TrataJsonOut.TrataJsonOut.registroConvertToListJson;
import static org.api.service.json.TrataJsonOut.TrataJsonOut.extrairDispJson;

public class DispositivoController {
    public static HttpContext dispositivo(HttpServer server, DispositivoDAO dispositivoDAO) {
        return server.createContext("/api/dispositivo", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path))
                throw new ResourceNotFoundException("O caminho não foi encontrado na api", "path");

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                try (InputStream is = exchange.getRequestBody()) {

                    String body = new String(
                            is.readAllBytes(),
                            StandardCharsets.UTF_8);

                    Dispositivo dispositivo = extrairDispJson(body);
                    dispositivoDAO.setExchage(exchange);
                    dispositivoDAO.cadastrarDispostivos(dispositivo);
                    byte[] resposta = "{\"status\":\"sucesso\"}"
                            .getBytes(StandardCharsets.UTF_8);

                    exchange.sendResponseHeaders(201, resposta.length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(resposta);
                    }
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                    throw new RuntimeException(e);
                }
            } else {
                throw new ResourceNotFoundException(String.format("Aplicação não encontrou nenhum endpoint '%s'", exchange.getRequestMethod()), "página");
            }
        });
    }
    public static HttpContext localizacao(HttpServer server) {
        return server.createContext("/api/localizacao", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path))
                throw new ResourceNotFoundException("O caminho não foi encontrado na api", "path");

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {

                List<Dispositivo> lista;
                try {
                    lista = DispositivoDAO.getDispostivos();
                } catch (SQLException e) {
                    throw new RuntimeException("Erro ao acessar os dispositivos.");
                }
                String json = TrataJsonOut.dispositivoConvertToListJson(lista);

                ProblemDetails.buildProblem(exchange, Status.OK, null, json, null);
            } else {
                throw new ResourceNotFoundException(String.format("Aplicação não encontrou nenhum endpoint '%s'", exchange.getRequestMethod()), "endpoint");
            }
        });
    }
}