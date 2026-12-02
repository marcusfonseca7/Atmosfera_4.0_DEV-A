package org.api.entity.dao;

import com.sun.net.httpserver.HttpExchange;
import org.api.infra.Conexao;
import org.api.entity.Registro;
import org.api.infra.web.ProblemDetails;
import org.api.infra.web.statusCode.Status;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class RegistroDAO {

    private static HttpExchange exchange = null;

    public void setExchage(HttpExchange exchange) {
        RegistroDAO.exchange = exchange;
    }

    public static void salvar(Registro r) throws IOException {
        System.out.println("salvando");
        String sql = "INSERT INTO registros (time_stamp, temperatura, umidade, pressao, altitude, " +
                "luminosidade, velocidade_vento, direcao_vento, intensidade_wifi, id_dispositivo_fk) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            Timestamp time = r.getTimeStamp() != null ? r.getTimeStamp() : new Timestamp(System.currentTimeMillis());

            Integer timestamp = (int)time.toInstant().getEpochSecond();

            stmt.setString(1, timestamp.toString());
            stmt.setObject(2, r.getTemperatura());
            stmt.setObject(3, r.getUmidade());
            stmt.setObject(4, r.getPressao());
            stmt.setObject(5, r.getAltitude());
            stmt.setObject(6, r.getLuminosidade());
            stmt.setObject(7, r.getVelocidadeVento());
            stmt.setObject(8, r.getDirecaoVento());
            stmt.setObject(9, r.getIntensidadeWifi());
            stmt.setInt(10, r.getIdDispositivoFk());

            stmt.executeUpdate();

            ProblemDetails.buildProblem(
                    exchange,
                    Status.CREATED,
                    null,
                    String.format("{" +
                                    "\n\"idRegistro\": %d," +
                                    "\n\"timeStamp\": \"%s\"," +
                                    "\n\"temperatura\": %f,"+
                                    "\n\"umidade\": %f,"+
                                    "\n\"pressao\": %f,"+
                                    "\n\"altitude\": %f,"+
                                    "\n\"luminosidade\": %f,"+
                                    "\n\"velocidadeVento\": %f,"+
                                    "\n\"direcaoVento\": %d," +
                                    "\n\"intensidadeWifi\": %d," +
                                    "\n\"idDispositivoFk\": %d" +
                                    "}",
                    lastId(), r.getTimeStamp().toString(), r.getTemperatura(),
                    r.getUmidade(), r.getPressao(), r.getAltitude(), r.getLuminosidade(),
                    r.getVelocidadeVento(), r.getDirecaoVento(), r.getIntensidadeWifi(),
                    r.getIdDispositivoFk()),
                    null
            );


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Registro> listarUltimos() throws IOException {
        System.out.println("Dentro da lista");

        List<Registro> lista = new ArrayList<>();
        String sql = "SELECT * FROM registros ORDER BY id_registro DESC LIMIT 20";

        try (Connection conn = Conexao.getConexao();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Registro r = new Registro();
                r.setIdRegistro(rs.getLong("id_registro"));

                int intTemp = Integer.parseInt(rs.getString("time_stamp"));
                //System.out.println(Timestamp.from(Instant.ofEpochSecond(Integer.toUnsignedLong(intTemp))));

                r.setTimeStamp(Timestamp.from(Instant.ofEpochSecond(Integer.toUnsignedLong(intTemp))));
                r.setTemperatura(rs.getFloat("temperatura"));
                r.setUmidade(rs.getFloat("umidade"));
                r.setPressao(rs.getFloat("pressao"));
                r.setAltitude(rs.getFloat("altitude"));
                r.setLuminosidade(rs.getFloat("luminosidade"));
                r.setVelocidadeVento(rs.getFloat("velocidade_vento"));
                r.setDirecaoVento(rs.getInt("direcao_vento"));
                r.setIntensidadeWifi(rs.getInt("intensidade_wifi"));
                r.setIdDispositivoFk(rs.getInt("id_dispositivo_fk"));
                lista.add(r);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return lista;
    }

    private static Integer lastId() throws IOException {
        List<Registro> registros = listarUltimos();

        return Math.toIntExact(registros.getFirst().getIdRegistro());
    }
}