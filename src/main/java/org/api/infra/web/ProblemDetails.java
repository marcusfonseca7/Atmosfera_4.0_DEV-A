package org.api.infra.web;

import com.sun.net.httpserver.HttpExchange;
import jakarta.servlet.http.HttpServletResponse;
import org.api.infra.web.statusCode.Status;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Optional;
/*Reposta da API para os conpadres do Front*/
public class ProblemDetails{
    public static void buildProblem(
            HttpExchange exchange,
            Status status,
            String title,
            String detail,
            byte[] arquivo
    ) throws IOException {

        String jsonBody = "";

        if (arquivo != null) {
            exchange.getResponseHeaders().set(
                    "Content-Type", detail);

            exchange.getResponseHeaders().set(
                    "Content-Disposition",
                    "attachment; filename=\"" + title + "\"");

            exchange.sendResponseHeaders(status.getCode(), arquivo.length);

            try (OutputStream saida = exchange.getResponseBody()) {
                saida.write(arquivo);
            }
            return;
        } else if(title == null){
            jsonBody = detail;
        }
        else if (status != Status.CREATED) {
            jsonBody = String.format("{\n" +
                    "  \"status\": %d,\n" +
                    "  \"title\": \"%s\",\n" +
                    "  \"detail\": \"%s\"\n" +
                    "}", status.getCode(), title, detail);
        }else{
            jsonBody = detail;
        }
        byte[] content = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type", "application/problem+json; charset=UTF-8"
        );


        System.out.println(jsonBody);

        exchange.sendResponseHeaders(status.getCode(), content.length);


        try (OutputStream saida = exchange.getResponseBody()) {
            saida.write(content);
        }
    }

}
