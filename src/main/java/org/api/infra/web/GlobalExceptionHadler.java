package org.api.infra.web;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import jakarta.servlet.annotation.WebFilter;
import org.api.infra.web.Exception.*;
import org.api.infra.web.statusCode.Status;


import java.io.IOException;

@WebFilter("/*")
public class GlobalExceptionHadler extends Filter {

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        try {
            chain.doFilter(exchange);

        } catch (Exception ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

            if (cause instanceof ValidationException) {
                ProblemDetails.buildProblem(exchange, Status.BAD_REQUEST, "Envio corrompido", cause.getMessage(), null);
            }
            else if (cause instanceof ResourceNotFoundException) {
                ProblemDetails.buildProblem(exchange, Status.NOT_FOUND, String.format("'%s' não foi encontrado", ((ResourceNotFoundException) cause).getAtributo()), cause.getMessage(), null);
            }
            else if (cause instanceof BusinessException) {
                ProblemDetails.buildProblem(exchange, Status.UNPROCESSABLE_ENTITY, "Violação da regra de negócio", String.format("Valor '%s' não condiz com o necessaŕio do tipo '%s'", ((BusinessException) cause).getValue(), ((BusinessException) cause).getType()), null);
            }
            else if (cause instanceof IllegalArgumentException) {
                ProblemDetails.buildProblem(exchange, Status.BAD_REQUEST, "Dados de envio inválidos.", ((IllegalArgumentException) cause).getMessage(), null);
            }
            else if (cause instanceof BadRequestStatusException) {
                ProblemDetails.buildProblem(exchange, Status.BAD_REQUEST, "Dados de envio inválidos", "O request não pode ser interpretado.", null);
            }
            else if(cause instanceof MethodNotAllowedException){
                ProblemDetails.buildProblem(exchange, Status.METHOD_NOT_ALLOWED, "Método inválido", String.format("O método '%s' é inválido", ((MethodNotAllowedException) cause).getMethod()), null);
            }
            else if (cause instanceof RuntimeException) {
                cause.printStackTrace();
                ProblemDetails.buildProblem(exchange, Status.INTERNAL_SERVER_ERROR, "Erro interno", "Erro interno no servidor.", null);
            }
        }
    };
    @Override
    public String description() {
        return "";
    }
}
