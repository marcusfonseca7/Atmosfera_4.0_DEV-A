package org.example.application.dao;

import org.example.entity.Atuadores;
import org.example.infra.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AtuadoresDAO {
    public void cadastrarAtudores(Atuadores atuadores) throws SQLException {
        String sql = """
                 INSERT INTO atuadores(nome_atuador, status_atual, ultimo_comando, id_dispositivo_fk) VALUES(?,?,?,?) 
                """;
        try (Connection connection = Conexao.abrir()) {
            PreparedStatement comando = connection.prepareStatement(sql);
            comando.setString(1, atuadores.getNomeAtuadores());
            comando.setBoolean(2, atuadores.getStatusAtual());
            comando.setString(3, String.valueOf(atuadores.getUltimoComando()));
            comando.setString(4, String.valueOf(atuadores.getDispositivoFk()));
            comando.executeUpdate();
        }
    }

    public List<Atuadores> listar() throws SQLException {
        String sql = """
                
                SELECT id_atuador, nome_atuador, status_atual, FROM atuadores ORDER BY id_atuador DESC""";

        List<Atuadores> atuadores = new ArrayList<>();
        try (Connection connection = Conexao.abrir();
             PreparedStatement comando = connection.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {


            while (resultado.next()) {
                Atuadores atuador = new Atuadores(
                        resultado.getInt("id_atuador"),
                        resultado.getString("nome_atuador"),
                        resultado.getBoolean("status_atual"),
                        resultado.getTimestamp("ultimo_comando").toLocalDateTime(),
                        resultado.getInt("id_dispositivo_fk")
                );
                atuadores.add(atuador);
            }
        }
             return atuadores;
    }
}

