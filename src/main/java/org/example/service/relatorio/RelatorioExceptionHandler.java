package org.example.service.relatorio;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import static org.example.Main.responderRelatorio;

public final class RelatorioExceptionHandler {

    public static void tratarRelatorio(
            HttpExchange exchange,
            org.example.application.dao.RelatorioService service,
            String formato) throws IOException {

        try {
            if (!"GET".equalsIgnoreCase(
                    exchange.getRequestMethod())) {

                responderRelatorio(
                        exchange,
                        405,
                        "Método não permitido.".getBytes(
                                StandardCharsets.UTF_8),
                        "text/plain; charset=UTF-8",
                        null);

                return;
            }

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

            responderRelatorio(
                    exchange,
                    200,
                    arquivo,
                    tipoConteudo,
                    nomeArquivo);

        } catch (IllegalArgumentException e) {

            responderRelatorio(
                    exchange,
                    400,
                    e.getMessage().getBytes(StandardCharsets.UTF_8),
                    "text/plain; charset=UTF-8",
                    null);

        } catch (Exception e) {

            e.printStackTrace();

            responderRelatorio(
                    exchange,
                    500,
                    "Erro ao gerar o relatório. Verifique o servidor e o banco de dados."
                            .getBytes(StandardCharsets.UTF_8),
                    "text/plain; charset=UTF-8",
                    null);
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
