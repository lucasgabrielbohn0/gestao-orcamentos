package com.gestaocarpintaria.repository;

import com.gestaocarpintaria.domain.Cliente;
import com.gestaocarpintaria.database.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    public List<Cliente> findAll() throws SQLException {

        String sql = "SELECT id, nome, numero_telefone, email FROM cliente";
        ArrayList<Cliente> clientesRetornados = new ArrayList<>();
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Long id = resultSet.getLong("id");
                    String nome = resultSet.getString("nome");
                    String numeroTelefone = resultSet.getString("numero_telefone");
                    String email = resultSet.getString("email");

                    Cliente cliente = new Cliente(id, nome, numeroTelefone, email);
                    clientesRetornados.add(cliente);
                }
            }
        }
        return clientesRetornados;
    }

    public void Cadastrar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nome, numero_telefone, email) VALUES (?, ?, ?)";
        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, cliente.getNome());
            preparedStatement.setString(2, cliente.getNumeroTelefone());
            preparedStatement.setString(3, cliente.getEmail());

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                while (resultSet.next()) {
                    Long id = resultSet.getLong("id");
                    System.out.println("id retornado: " + id);
                }
            }
        }
    }

    public int remover(long id) throws SQLException {

        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection connection = ConnectionFactory.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, id);
            int linhasExcluidas = preparedStatement.executeUpdate();
            return linhasExcluidas;
        }
    }

    public int editar(String nome, String numeroTelefone, String email, long id) throws SQLException{
        String sql = "UPDATE cliente SET nome = ?, numero_telefone = ?, email = ? WHERE id = ?";

        try (Connection connection = ConnectionFactory.openConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setString(1, nome);
            preparedStatement.setString(2, numeroTelefone);
            preparedStatement.setString(3, email);
            preparedStatement.setLong(4, id);

            int linhasEditadas = preparedStatement.executeUpdate();
            return linhasEditadas;
        }
    }
}