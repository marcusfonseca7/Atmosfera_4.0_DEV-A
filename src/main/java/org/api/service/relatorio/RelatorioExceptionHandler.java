package org.api.service.relatorio;

import com.sun.net.httpserver.HttpExchange;
import jakarta.servlet.ServletOutputStream;
import org.api.entity.dao.RelatorioService;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Optional;

public final class RelatorioExceptionHandler {

    public static void tratarRelatorio(
            HttpExchange exchange,
            RelatorioService service,
            String formato) throws IOException {

        try {
            if (!"GET".equalsIgnoreCase(
                    exchange.getRequestMethod())) {

                ProblemDetails.buildProblem(
                        exchange,
                        Status.METHOD_NOT_ALLOWED,
                        "text/plain; charset=UTF-8",
                        null,
                        null);

                return;
            }

            //Status status = Status.NOT_FOUND;

            String periodo = obterParametro(
                    exchange.getRequestURI().getRawQuery(),
                    "periodo");

            if (periodo == null || periodo.trim().isEmpty()) {
                periodo = "semana";
            }

            byte[] arquivo;
            String tipoConteudo;
            String nomeArquivo;

            if ("csv".equals(formato)) {

                arquivo = service.gerarCsv(periodo);
                tipoConteudo = "text/csv; charset=UTF-8";
                nomeArquivo = "relatorio_atmosfera_4_0.csv";

            } else {

                arquivo = service.gerarPdf(periodo);
                tipoConteudo = "application/pdf";
                nomeArquivo = "relatorio_atmosfera_4_0.pdf";
            }

            ProblemDetails.buildProblem(
                    exchange,
                    Status.OK,//200,
                    nomeArquivo,
                    tipoConteudo,
                    arquivo);

        } catch (IllegalArgumentException | SQLException e) {
            System.out.println(e.getMessage());
            throw new RuntimeException(e);

        }
    }

    private static String obterParametro(
            String query, String nome) throws IOException {

        if (query == null || query.isEmpty()) {
            return null;
        }

        for (String parte : query.split("&")) {

            String[] campo = parte.split("=", 2);

            String chave = URLDecoder.decode(
                    campo[0], StandardCharsets.UTF_8.name());

            if (nome.equals(chave)) {

                if (campo.length < 2) {
                    return "";
                }

                return URLDecoder.decode(
                        campo[1], StandardCharsets.UTF_8.name());
            }
        }

        return null;
    }
}
