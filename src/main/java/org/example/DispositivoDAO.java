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
           INSERT INTO dispositivos(nome_dispositivos, localizacao, tipo_dispositivos, gateway_pai_fk) VALUES (?,?,?,?)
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

    //
}
