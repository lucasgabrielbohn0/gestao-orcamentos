package com.gestaocarpintaria.repository;

import com.gestaocarpintaria.domain.*;
import com.gestaocarpintaria.database.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class OrcamentoRepository {

    private ServicoRepository servicoRepository;

    public OrcamentoRepository(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    public boolean existeOrcamentoCliente(long clienteIdRemover) {
        String sql = "SELECT cliente_id FROM orcamento WHERE cliente_id = ?";

        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, clienteIdRemover);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                boolean possuiOrcamento = resultSet.next();
                return possuiOrcamento;
            }

        } catch (SQLException erro) {
            throw new RuntimeException("não foi possivel verificar os orçamentos do cliente", erro);
        }
    }

    public void cadastrarCompleto(Orcamento orcamento) throws SQLException {
        ArrayList<Material> materiaisNovos = new ArrayList<>();
        try (Connection connection = ConnectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                cadastrarOrcamento(orcamento, connection);
                for (Servico servico : orcamento.getServicos()) {
                    cadastraServico(orcamento, servico, connection);
                    for (Medida medida : servico.getMedidas()) {
                        servicoRepository.cadastraMedida(medida, servico, connection);
                    }
                }
                for (OrcamentoMaterial orcamentoMaterial : orcamento.getMateriais()) {
                    Material material = orcamentoMaterial.getMaterial();
                    if (material.getId() == null) {
                        materiaisNovos.add(material);
                        cadastrarMaterial(material, connection);
                    }
                    cadastrarOrcamentoMaterial(material, orcamentoMaterial, orcamento, connection);
                }
                connection.commit();
            } catch (SQLException | RuntimeException erro) {
                // Os IDs de materiais novos não existem no banco depois do rollback.
                for (Material material : materiaisNovos) {
                    material.setId(null);
                }
                connection.rollback();
                throw erro;
            }
        }
    }

    public void cadastrarOrcamento(Orcamento orcamento, Connection connection) throws SQLException {
        String sql = "INSERT INTO orcamento (cliente_id, valor_mao_de_obra, observacao, status_atual, data_criacao) VALUES (?,?,?,?,?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setLong(1, orcamento.getCliente().getId());
            preparedStatement.setBigDecimal(2, orcamento.getValorMaoDeObra());
            preparedStatement.setString(3, orcamento.getObservacao());
            preparedStatement.setString(4, orcamento.getStatusAtual().name());
            preparedStatement.setDate(5, java.sql.Date.valueOf(orcamento.getDataCriacao()));

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                while (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    orcamento.setId(id);
                }
            }
        }
    }

    public void cadastraServico(Orcamento orcamento, Servico servico, Connection connection) throws SQLException {
        String sql = "INSERT INTO servico (orcamento_id, nome, descricao) VALUES (?,?,?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setLong(1, orcamento.getId());
            preparedStatement.setString(2, servico.getNome());
            preparedStatement.setString(3, servico.getDescricao());

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                while (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    System.out.println("ID retornado: " + id);
                    servico.setId(id);
                }
            }
        }
    }

    public List<Orcamento> findAll() throws SQLException {
        String sql = "SELECT o.id, o.observacao, o.valor_mao_de_obra, o.status_atual, o.data_criacao, " +
                "c.id AS cliente_id, c.nome, c.numero_telefone, c.email " +
                "FROM orcamento o JOIN cliente c ON c.id = o.cliente_id ORDER BY o.id";
        ArrayList<Orcamento> orcamentosRetornados = new ArrayList<>();
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Cliente cliente = new Cliente(resultSet.getLong("cliente_id"), resultSet.getString("nome"),
                            resultSet.getString("numero_telefone"), resultSet.getString("email"));
                    Orcamento orcamento = new Orcamento(resultSet.getLong("id"), cliente,
                            resultSet.getString("observacao"), resultSet.getBigDecimal("valor_mao_de_obra"),
                            StatusOrcamento.valueOf(resultSet.getString("status_atual")),
                            resultSet.getDate("data_criacao").toLocalDate());
                    orcamentosRetornados.add(orcamento);
                }
            }
            for (Orcamento orcamento : orcamentosRetornados) {
                for (Servico servico : servicoRepository.buscarPorOrcamento(orcamento.getId(), connection)) {
                    orcamento.adicionarServico(servico);
                }
                buscarMateriais(orcamento, connection);
            }
        }
        return orcamentosRetornados;
    }

    private void buscarMateriais(Orcamento orcamento, Connection connection) throws SQLException {
        String sql = "SELECT om.id, om.quantidade, om.preco_unitario, m.id AS material_id, m.nome, m.unidade_medida " +
                "FROM orcamento_material om JOIN material m ON m.id = om.material_id " +
                "WHERE om.orcamento_id = ? ORDER BY om.id";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, orcamento.getId());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Material material = new Material(resultSet.getString("nome"), resultSet.getString("unidade_medida"));
                    material.setId(resultSet.getLong("material_id"));
                    OrcamentoMaterial orcamentoMaterial = new OrcamentoMaterial(material,
                            resultSet.getBigDecimal("quantidade"), resultSet.getBigDecimal("preco_unitario"));
                    orcamentoMaterial.setId(resultSet.getLong("id"));
                    orcamento.adicionarOrcamentoMaterial(orcamentoMaterial);
                }
            }
        }
    }

    public void remover(long id) throws SQLException {
        String sqlMedidas = "DELETE FROM medida WHERE servico_id IN (SELECT id FROM servico WHERE orcamento_id = ?)";
        String sqlServicos = "DELETE FROM servico WHERE orcamento_id = ?";
        String sqlMateriais = "DELETE FROM orcamento_material WHERE orcamento_id = ?";
        String sqlOrcamento = "DELETE FROM orcamento WHERE id = ?";
        try (Connection connection = ConnectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement preparedStatement = connection.prepareStatement(sqlMedidas)) {
                    preparedStatement.setLong(1, id);
                    preparedStatement.executeUpdate();
                }
                try (PreparedStatement preparedStatement = connection.prepareStatement(sqlServicos)) {
                    preparedStatement.setLong(1, id);
                    preparedStatement.executeUpdate();
                }
                try (PreparedStatement preparedStatement = connection.prepareStatement(sqlMateriais)) {
                    preparedStatement.setLong(1, id);
                    preparedStatement.executeUpdate();
                }
                try (PreparedStatement preparedStatement = connection.prepareStatement(sqlOrcamento)) {
                    preparedStatement.setLong(1, id);
                    if (preparedStatement.executeUpdate() != 1) {
                        throw new SQLException("Orçamento não encontrado");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException erro) {
                connection.rollback();
                throw erro;
            }
        }
    }

    public void cadastrarServicoCompleto(Orcamento orcamento, Servico servico) throws SQLException {
        try (Connection connection = ConnectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                cadastraServico(orcamento, servico, connection);
                for (Medida medida : servico.getMedidas()) {
                    servicoRepository.cadastraMedida(medida, servico, connection);
                }
                connection.commit();
            } catch (SQLException | RuntimeException erro) {
                connection.rollback();
                throw erro;
            }
        }
    }

    public void adicionarMaterial(Orcamento orcamento, OrcamentoMaterial orcamentoMaterial) throws SQLException {
        Material material = orcamentoMaterial.getMaterial();
        boolean materialNovo = material.getId() == null;
        try (Connection connection = ConnectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                if (materialNovo) {
                    cadastrarMaterial(material, connection);
                }
                cadastrarOrcamentoMaterial(material, orcamentoMaterial, orcamento, connection);
                connection.commit();
            } catch (SQLException | RuntimeException erro) {
                if (materialNovo) {
                    material.setId(null);
                }
                connection.rollback();
                throw erro;
            }
        }
    }

    public void removerMaterial(long id) throws SQLException {
        String sql = "DELETE FROM orcamento_material WHERE id = ?";
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            if (preparedStatement.executeUpdate() != 1) {
                throw new SQLException("Material do orçamento não encontrado");
            }
        }
    }

    public void cadastrarMaterial(Material material, Connection connection) throws SQLException {
        String sql = "INSERT INTO material (nome, unidade_medida) VALUES (?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, material.getNome());
            preparedStatement.setString(2, material.getUnidadeMedida());

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                while (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    material.setId(id);
                }
            }
        }
    }

    public void cadastrarOrcamentoMaterial(Material material, OrcamentoMaterial orcamentoMaterial, Orcamento orcamento, Connection connection) throws SQLException {
        String sql = "INSERT INTO orcamento_material (material_id, orcamento_id, quantidade, preco_unitario) VALUES (?,?,?,?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setLong(1, material.getId());
            preparedStatement.setLong(2, orcamento.getId());
            preparedStatement.setBigDecimal(3, orcamentoMaterial.getQuantidade());
            preparedStatement.setBigDecimal(4, orcamentoMaterial.getPrecoUnitario());

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                while (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    orcamentoMaterial.setId(id);
                }
            }
        }
    }

    public void atualizarValorMaoDeObra(Orcamento orcamento) throws SQLException {
        String sql = "UPDATE orcamento SET valor_mao_de_obra = ? WHERE id = ?";

        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setBigDecimal(1, orcamento.getValorMaoDeObra());
            preparedStatement.setLong(2, orcamento.getId());

            if (preparedStatement.executeUpdate() != 1) {
                throw new SQLException("Orçamento não encontrado");
            }
        }
    }

    public void atualizarObservacao(Orcamento orcamento) throws SQLException {
        String sql = "UPDATE orcamento SET observacao = ? WHERE id = ?";
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, orcamento.getObservacao());
            preparedStatement.setLong(2, orcamento.getId());
            if (preparedStatement.executeUpdate() != 1) {
                throw new SQLException("Orçamento não encontrado");
            }
        }
    }

    public void atualizarStatus(Orcamento orcamento) throws SQLException {
        String sql = "UPDATE orcamento SET status_atual = ? WHERE id = ?";
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, orcamento.getStatusAtual().name());
            preparedStatement.setLong(2, orcamento.getId());
            if (preparedStatement.executeUpdate() != 1) {
                throw new SQLException("Orçamento não encontrado");
            }
        }
    }
}
