package org.api.entity.dao;

import com.sun.net.httpserver.HttpExchange;
import org.api.entity.dao.servicoes.ConsultasDAO;
import org.api.infra.Conexao;
import org.api.entity.Dispositivo;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DispositivoDAO {

    private static HttpExchange exchange;
    public void setExchage(HttpExchange exchange) {
        DispositivoDAO.exchange = exchange;
    }


    public void cadastrarDispostivos(Dispositivo dispositivo) throws SQLException, IOException {

        String sql =
                """
           INSERT INTO dispositivos(nome_dispositivos, localizacao, tipo_dispositivos, gateway_pai_fk) VALUES (?,?,?,?)
           """;


        try (Connection connection = Conexao.abrir();
             PreparedStatement comando = connection.prepareStatement(sql)){

            comando.setString(1, dispositivo.getNomeDispositivo());
            comando.setString(2, dispositivo.getLocalizacao());
            comando.setString(3, dispositivo.getTipoDispositivo());
            comando.setInt(4, dispositivo.getGatewayPaiFk());
            comando.executeUpdate();

            ProblemDetails.buildProblem(
                    exchange,
                    Status.CREATED,
                    null,
                    String.format("{" +
                                            "\n\"idDispositivo\": %d," +
                                            "\n\"nomeDispositivo\": \"%s\"," +
                                            "\n\"localizacao\": \"%s\","+
                                            "\n\"tipoDispositivo\": \"%s\","+
                                            "\n\"gatewayPaiFk\": %d,"+
                                            "}",
                            lastId(), dispositivo.getNomeDispositivo(), dispositivo.getLocalizacao(),
                                    dispositivo.getTipoDispositivo(), dispositivo.getGatewayPaiFk()),
                    null
            );
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    public static List<Dispositivo> getDispostivos() throws SQLException, IOException {
        String sql = "SELECT * FROM dispositivos LIMIT 7";
            List<Dispositivo> dispositivos = new ArrayList<>();

        try(Connection conn = Conexao.getConexao();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)){

            while(rs.next()){
                Dispositivo disp = new Dispositivo();
                disp.setIdDispotivo(rs.getInt("id_dispositivos"));
                disp.setNomeDispositivo(rs.getString("nome_dispositivos"));
                disp.setLocalizacao(rs.getString("localizacao"));
                disp.setTipoDispositivo(rs.getString("tipo_dispositivos"));
                disp.setGatewayPaiFk(rs.getInt("gateway_pai_fk"));

                dispositivos.add(disp);
            }

            return dispositivos;
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }


    private static Integer lastId() throws IOException, SQLException {
        List<Dispositivo> registros = getDispostivos();

        return Math.toIntExact(registros.getFirst().getIdDispotivo());
    }
}
