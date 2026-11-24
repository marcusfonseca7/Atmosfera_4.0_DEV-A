package org.api.application.controller;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.entity.Registro;
import org.api.entity.dao.RegistroDAO;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.api.service.json.TrataJsonOut.TrataJsonOut.converterListaParaJson;
import static org.api.service.json.TrataJsonOut.TrataJsonOut.extrairRegistroJson;

public class AtuadoresController {

    public static HttpContext registro(HttpServer server, RegistroDAO registroDAO) {
        return server.createContext("/api/registros", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                InputStream is = exchange.getRequestBody();
                registroDAO.setExchage(exchange);
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                Registro reg = extrairRegistroJson(body);
                registroDAO.salvar(reg);

            } else if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {

                List<Registro> lista = registroDAO.listarUltimos();
                String json = converterListaParaJson(lista);

                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

                ProblemDetails.buildProblem(exchange, Status.OK, null, null, null);


            } else {
                byte[] resposta = "Método não permitido."
                        .getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(405, resposta.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resposta);
                }
            }
        });
    }
}
