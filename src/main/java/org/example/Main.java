
package org.example;

import com.sun.net.httpserver.HttpServer;

import com.sun.net.httpserver.HttpExchange;
import org.example.entity.Dispositivo;
import org.example.application.dao.DispositivoDAO;
import org.example.application.dao.RegistroDAO;
import org.example.entity.Registro;
import org.example.application.dao.RelatorioService;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import static org.example.service.json.TrataJsonOut.TrataJsonOut.*;
import static org.example.service.relatorio.RelatorioExceptionHandler.tratarRelatorio;

public class Main {

    public static void main(String[] args) throws IOException {

        // Inicializa o servidor na porta 8080
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        RegistroDAO registroDAO = new RegistroDAO();
        DispositivoDAO dispositivoDAO = new DispositivoDAO();
        RelatorioService relatorioService = new RelatorioService();

        // 1. API REST para os registros do Atmosfera 4.0
        server.createContext("/api/registros", exchange -> {

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin", "*");

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8");

            // Recebe os dados enviados pelo simulador
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                try (InputStream is = exchange.getRequestBody()) {

                    String body = new String(
                            is.readAllBytes(),
                            StandardCharsets.UTF_8);

                    Registro reg = extrairRegistroJson(body);
                    registroDAO.salvar(reg);

                    byte[] resposta = "{\"status\":\"sucesso\"}"
                            .getBytes(StandardCharsets.UTF_8);

                    exchange.sendResponseHeaders(201, resposta.length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(resposta);
                    }
                }

                // Consulta os registros para o dashboard
            } else if ("GET".equalsIgnoreCase(
                    exchange.getRequestMethod())) {

                List<Registro> lista = registroDAO.listarUltimos();
                String json = converterListaParaJson(lista);

                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(200, bytes.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }

            } else {
                byte[] resposta = "Método não permitido."
                        .getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(405, resposta.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resposta);
                }
            }
        });

        // 2. API de relatórios CSV e PDF
        server.createContext("/api/relatorios/csv",
                exchange -> tratarRelatorio(
                        exchange, relatorioService, "csv"));

        server.createContext("/api/relatorios/pdf",
                exchange -> tratarRelatorio(
                        exchange, relatorioService, "pdf"));

        // 3. Servidor de arquivos HTML, CSS e JavaScript
        server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            // A página inicial continua sendo o dashboard
            if (path.equals("/")) {
                path = "/dashboard.html";
            }

            // Busca os arquivos em resources/public/
            String resourcePath = "/public" + path;

            try (InputStream is =
                         Main.class.getResourceAsStream(resourcePath)) {

                if (is != null) {

                    byte[] bytes = is.readAllBytes();

                    if (path.endsWith(".html")) {
                        exchange.getResponseHeaders().set(
                                "Content-Type",
                                "text/html; charset=UTF-8");

                    } else if (path.endsWith(".css")) {
                        exchange.getResponseHeaders().set(
                                "Content-Type",
                                "text/css; charset=UTF-8");

                    } else if (path.endsWith(".js")) {
                        exchange.getResponseHeaders().set(
                                "Content-Type",
                                "application/javascript; charset=UTF-8");
                    }

                    exchange.sendResponseHeaders(200, bytes.length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }

                } else {
                    byte[] resposta = "Página não encontrada."
                            .getBytes(StandardCharsets.UTF_8);

                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "text/plain; charset=UTF-8");

                    exchange.sendResponseHeaders(404, resposta.length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(resposta);
                    }
                }
            }
        });

        server.createContext("/api/dispositivo", exchange -> {
            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin", "*");

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8");
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try (InputStream is = exchange.getRequestBody()) {

                    String body = new String(
                            is.readAllBytes(),
                            StandardCharsets.UTF_8);

                    Dispositivo dispositivo = extrairDispJson(body);
                    dispositivoDAO.cadastrarDispostivos(dispositivo);

                    byte[] resposta = "{\"status\":\"sucesso\"}"
                            .getBytes(StandardCharsets.UTF_8);

                    exchange.sendResponseHeaders(201, resposta.length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(resposta);
                    }
                } catch (SQLException e) {
                    String message = e.getMessage();
                }
            }
        });

        // Inicia o servidor
        server.setExecutor(null);
        server.start();

        System.out.println("==================================================");
        System.out.println("Servidor Atmosfera 4.0 em execução!");
        System.out.println("Simulador: http://localhost:8080/robo.html");
        System.out.println("Dashboard: http://localhost:8080/dashboard.html");
        System.out.println("Relatórios: http://localhost:8080/relatorios.html");
        System.out.println("==================================================");
    }


    public static void responderRelatorio(
            HttpExchange exchange,
            int status,
            byte[] conteudo,
            String tipoConteudo,
            String nomeArquivo) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", tipoConteudo);

        if (nomeArquivo != null) {
            exchange.getResponseHeaders().set(
                    "Content-Disposition",
                    "attachment; filename=\"" + nomeArquivo + "\"");
        }

        exchange.sendResponseHeaders(status, conteudo.length);

        try (OutputStream saida = exchange.getResponseBody()) {
            saida.write(conteudo);
        }
    }


}
