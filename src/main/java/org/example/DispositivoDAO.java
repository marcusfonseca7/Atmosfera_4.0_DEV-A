package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DispositivoDAO {


    public void cadastrarDispostivos(Dispositivo dispositivo) throws SQLException {
        String sql =
                """
           INSERT INTO dispositivos(nome_dispositivo, localizacao, tipo_dispositivo, gateway_pai_fk) VALUES (?,?,?,?)
           """;
        try (Connection connection = Conexao.abrir();
             PreparedStatement comando = connection.prepareStatement(sql)){

            comando.setString(1, dispositivo.getNomeDispositivo());
            comando.setString(2, dispositivo.getLocalizacao());
            comando.setString(3, dispositivo.getTipoDispositivo());
            comando.setInt(4, dispositivo.getGatewayPaiFk());

            comando.executeUpdate();
        }
    }

public List<Dispositivo> listarLocalizacao()throws SQLException{
        String sql = """
                SELECT idDispositivo, nome_dispositivo, tipo_dispositivo, gateway_pai_fk, localizacao FROM dispositivos ORDER BY idDispositivo DESC """;
                List<Dispositivo> dispositivos = new ArrayList<>();
                 try(Connection connection  = Conexao.abrir();
                 PreparedStatement comando = connection.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()){
                Dispositivo dispositivo = new Dispositivo(
                resultado.getInt("idDispositivo"),
                resultado.getString("nome_dispositivo"),
                resultado.getString("tipo_dispositivo"),
                resultado.getInt("gateway_pai_fk"),
                resultado.getString("localizacao")
            );
                dispositivos.add(dispositivo);
            }
        }
}

    //
}
