package com.gestaocarpintaria.repository;

import com.gestaocarpintaria.domain.Medida;
import com.gestaocarpintaria.domain.Servico;
import com.gestaocarpintaria.database.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicoRepository {

    public List<Servico> buscarPorOrcamento(long orcamentoId, Connection connection) throws SQLException {
        String sql = "SELECT id, nome, descricao FROM servico WHERE orcamento_id = ? ORDER BY id";
        ArrayList<Servico> servicosRetornados = new ArrayList<>();
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, orcamentoId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    long servicoId = resultSet.getLong("id");
                    List<Medida> medidas = buscarMedidas(servicoId, connection);
                    if (medidas.isEmpty()) {
                        throw new SQLException("Serviço sem medidas. ID: " + servicoId);
                    }
                    Servico servico = new Servico(
                            resultSet.getString("nome"),
                            resultSet.getString("descricao"),
                            medidas.get(0)
                    );
                    servico.setId(servicoId);

                    for (int i = 1; i < medidas.size(); i++) {
                        servico.adicionarMedida(medidas.get(i));
                    }
                    servicosRetornados.add(servico);
                }
            }
        }
        return servicosRetornados;
    }

    private List<Medida> buscarMedidas(long servicoId, Connection connection) throws SQLException {
        String sql = "SELECT id, valor, descricao, unidade_medida FROM medida WHERE servico_id = ? ORDER BY id";
        List<Medida> medidas = new ArrayList<>();
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, servicoId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Medida medida = new Medida(
                            resultSet.getString("descricao"),
                            resultSet.getDouble("valor"),
                            resultSet.getString("unidade_medida"));
                    medida.setId(resultSet.getLong("id"));
                    medidas.add(medida);
                }
            }
        }
        return medidas;
    }

    public void adicionarMedida(Medida medida, Servico servico) throws SQLException {
        try (Connection connection = ConnectionFactory.openConnection()) {
            cadastraMedida(medida, servico, connection);
        }
    }

    public void removerMedida(long id) throws SQLException {
        String sql = "DELETE FROM medida WHERE id = ?";
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            if (preparedStatement.executeUpdate() != 1) {
                throw new SQLException("Medida não encontrada");
            }
        }
    }

    public void removerServico(long id) throws SQLException {
        String sqlMedidas = "DELETE FROM medida WHERE servico_id = ?";
        String sqlServico = "DELETE FROM servico WHERE id = ?";
        try (Connection connection = ConnectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement preparedStatement = connection.prepareStatement(sqlMedidas)) {
                    preparedStatement.setLong(1, id);
                    preparedStatement.executeUpdate();
                }
                try (PreparedStatement preparedStatement = connection.prepareStatement(sqlServico)) {
                    preparedStatement.setLong(1, id);
                    if (preparedStatement.executeUpdate() != 1) {
                        throw new SQLException("Serviço não encontrado");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException erro) {
                connection.rollback();
                throw erro;
            }
        }
    }

    public void cadastraMedida(Medida medida, Servico servico, Connection connection) throws SQLException {
        String sql = "INSERT INTO medida (servico_id, valor, descricao, unidade_medida) VALUES (?,?,?,?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setLong(1, servico.getId());
            preparedStatement.setDouble(2, medida.getValor());
            preparedStatement.setString(3, medida.getDescricao());
            preparedStatement.setString(4, medida.getUnidadeMedida());

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                while (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    medida.setId(id);
                }
            }
        }
    }
}
