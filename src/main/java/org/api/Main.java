
package org.api;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.application.controller.AtuadoresController;
import org.api.application.controller.DispositivoController;
import org.api.application.controller.RegistroController;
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
    private final AtuadoresDAO atuadoresDAO = new AtuadoresDAO();
    private final RelatorioService relatorioService = new RelatorioService();

    public void main() throws IOException {

        // Inicializa o servidor na porta 8080
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        GlobalExceptionHadler handler = new GlobalExceptionHadler();

        //ENDPOINT :
        // /api/registros
        RegistroController.registro(server, registroDAO).getFilters().add(handler);
        // /api/dispositivo
        DispositivoController.dispositivo(server, dispositivoDAO).getFilters().add(handler);
        // /api/localizacao
        DispositivoController.localizacao(server).getFilters().add(handler);
        // /api/teste/atuadores
        AtuadoresController.atuador(server, atuadoresDAO).getFilters().add(handler);

        // /api/relatorios
        HttpContext relatorioCSV = server.createContext("/api/relatorios/csv",
                exchange -> tratarRelatorio(exchange, relatorioService, "csv"));
        //relatorioCSV.getFilters().add(handler);

        HttpContext relatorioPdf = server.createContext("/api/relatorios/pdf",
                exchange -> tratarRelatorio(exchange, relatorioService, "pdf"));
        //relatorioPdf.getFilters().add(handler);


        // 3. Servidor de arquivos HTML, CSS e JavaScript
        HttpContext dash = server.createContext("/", exchange -> {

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
}