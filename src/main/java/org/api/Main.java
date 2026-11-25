
package org.api;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.entity.dao.AtuadoresDAO;
import org.api.entity.Atuadores;
import org.api.entity.Dispositivo;
import org.api.entity.dao.DispositivoDAO;
import org.api.entity.dao.RegistroDAO;
import org.api.entity.Registro;
import org.api.entity.dao.RelatorioService;
import org.api.infra.web.Exception.ResourceNotFoundException;
import org.api.infra.web.GlobalExceptionHadler;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import static org.api.service.json.TrataJsonOut.TrataJsonOut.*;
import static org.api.service.relatorio.RelatorioExceptionHandler.tratarRelatorio;

public class Main {

    private final RegistroDAO registroDAO = new RegistroDAO();
    private final DispositivoDAO dispositivoDAO = new DispositivoDAO();
    private final RelatorioService relatorioService = new RelatorioService();

    public void main() throws IOException {

        // Inicializa o servidor na porta 8080
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        GlobalExceptionHadler handler = new GlobalExceptionHadler();

        //ENDPOINT :
        // /api/registros
        HttpContext registro = server.createContext("/api/registros", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path)) throw new ResourceNotFoundException( "O caminho não foi encontrado na api", "path");

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                    InputStream is = exchange.getRequestBody();
                    registroDAO.setExchage(exchange);
                    String body = new String(is.readAllBytes(),StandardCharsets.UTF_8);

                    Registro reg = extrairRegistroJson(body);
                    this.registroDAO.salvar(reg);

            } else if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {

                List<Registro> lista = registroDAO.listarUltimos();
                String json = converterListaParaJson(lista);

                ProblemDetails.buildProblem(exchange, Status.OK, null, json,null);


            } else {
                throw new ResourceNotFoundException(String.format("Aplicação não encontrou nenhum endpoint '%s'", exchange.getRequestMethod()), "página");
            }
        });
        registro.getFilters().add(handler);

        // /api/relatorios
        HttpContext relatorioCSV = server.createContext("/api/relatorios/csv",
                exchange -> tratarRelatorio(exchange, relatorioService, "csv"));
        //relatorioCSV.getFilters().add(handler);

        HttpContext relatorioPdf = server.createContext("/api/relatorios/pdf",
                exchange -> tratarRelatorio(exchange, relatorioService, "pdf"));
        //relatorioPdf.getFilters().add(handler);

        // 3. Servidor de arquivos HTML, CSS e JavaScript
        HttpContext dash = server.createContext("/", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

            String path = exchange.getRequestURI().getPath();

            // A página inicial continua sendo o dashboard
            if (path.equals("/")) {
                path = "/dashboard.html";
            }

            // Busca os arquivos em resources/public/
            String resourcePath = "/public" + path;

            try (InputStream is = Main.class.getResourceAsStream(resourcePath)) {
                /*Consultar o Nicolas*/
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
                    ProblemDetails.buildProblem(exchange, Status.OK, null, path, null);
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                } else {
                    throw new ResourceNotFoundException(String.format("Aplicação não encontrou nenhum endpoint '%s'", resourcePath), "página");
                }
            }

        });
        dash.getFilters().add(handler);

        HttpContext disposito = server.createContext("/api/dispositivo", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path)) throw new ResourceNotFoundException( "O caminho não foi encontrado na api", "path");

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
            }
        });
        disposito.getFilters().add(handler);

        HttpContext atuadores = server.createContext("/api/teste/atudores", exchange -> {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String path = exchange.getHttpContext().getPath();
            String requestPath = exchange.getRequestURI().getPath();

            if (!requestPath.equals(path)) throw new ResourceNotFoundException( "O caminho não foi encontrado na api", "path");

            AtuadoresDAO atuadoresDAO = new AtuadoresDAO();
            atuadoresDAO.cadastrarAtudores(new Atuadores(3,"nome",
                    true, LocalDateTime.of(2026, 11, 14, 22, 0,  1 ), 1), exchange);
        });
        atuadores.getFilters().add(handler);

        // Inicia o servidor
        server.setExecutor(null);
        server.start();

        System.out.println("=======================================================");
        System.out.println("\t\t\t\t\tATMOSFERA 4.0");
        System.out.println("=======================================================");
    }


}
