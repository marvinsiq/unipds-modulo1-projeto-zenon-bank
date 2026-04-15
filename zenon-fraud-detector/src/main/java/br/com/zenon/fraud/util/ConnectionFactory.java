package br.com.zenon.fraud.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
  private ConnectionFactory() {}

  private static final String DB_URI =
      "jdbc:mysql://localhost:3306/transactions?rewriteBatchedStatements=true";
  private static final String DB_USER = "root";
  private static final String DB_PASSWORD = "senha123";

  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(DB_URI, DB_USER, DB_PASSWORD);
  }
}
