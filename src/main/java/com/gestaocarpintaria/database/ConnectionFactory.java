package com.gestaocarpintaria.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    public static Connection openConnection() throws SQLException {
        String url = System.getProperty("jdbc.url", "jdbc:postgresql://localhost:5432/gestao_carpintaria");
        String usuario = System.getProperty("jdbc.usuario", "postgres");
        String senha = System.getenv("JDBC_PASSWORD");
        Connection connection = DriverManager.getConnection(url, usuario, senha);
        return connection;
    }
}
