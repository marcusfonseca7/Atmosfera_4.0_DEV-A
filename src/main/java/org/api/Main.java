
package org.api;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.application.controller.*;
import org.api.entity.dao.AtuadoresDAO;
import org.api.entity.dao.DispositivoDAO;
import org.api.entity.dao.RegistroDAO;
import org.api.entity.dao.RelatorioService;
import org.api.infra.web.Exception.ResourceNotFoundException;
import org.api.infra.web.GlobalExceptionHadler;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;

import static org.api.application.service.relatorio.RelatorioExceptionHandler.tratarRelatorio;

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
        RelatorioController.pdf(server, relatorioService);
        RelatorioController.csv(server, relatorioService);
        // Sites
        HtmlController.sites(server).getFilters().add(handler);


        // Inicia o servidor
        server.setExecutor(null);
        server.start();

        System.out.println("==================================================");
        System.out.println("\t\t\t\tAtmosfera 4.0");
        System.out.println("Simulador: http://localhost:8080/robo.html");
        System.out.println("Dashboard: http://localhost:8080/dashboard.html");
        System.out.println("Relatórios: http://localhost:8080/relatorios.html");
        System.out.println("==================================================");
    }
}