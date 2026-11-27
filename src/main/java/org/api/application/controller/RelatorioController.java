package org.api.application.controller;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.api.entity.dao.RelatorioService;

import static org.api.application.service.relatorio.RelatorioExceptionHandler.tratarRelatorio;

public class RelatorioController {
    public static HttpContext pdf(HttpServer server, RelatorioService relatorioService){
        return server.createContext("/api/relatorios/csv",
                exchange -> tratarRelatorio(exchange, relatorioService, "csv"));
    }

    public static HttpContext csv(HttpServer server, RelatorioService relatorioService){
        return server.createContext("/api/relatorios/pdf",
                exchange -> tratarRelatorio(exchange, relatorioService, "pdf"));
    }
}
