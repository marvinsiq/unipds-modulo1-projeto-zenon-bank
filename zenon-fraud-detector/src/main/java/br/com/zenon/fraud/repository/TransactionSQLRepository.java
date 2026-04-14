package br.com.zenon.fraud.repository;

import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.model.TransactionCustomer;
import br.com.zenon.fraud.model.TransactionType;
import br.com.zenon.fraud.parser.TransactionParser;
import br.com.zenon.fraud.util.ConnectionFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Collection;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

  public static final String SQL_INSERT =
      """
          INSERT INTO transactions (
             step, `type`, amount,
             name_orig, old_balance_orig, new_balance_orig,
             name_Dest, old_balance_dest, new_balance_dest,
             is_fraud, is_flagged_fraud)
          VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
          """;

  @Override
  public Optional<Transaction> findByOriginName(String name) {

    final String sql =
        """
        SELECT
           id, step, `type`, amount,
           name_orig, old_balance_orig, new_balance_orig,
           name_Dest, old_balance_dest, new_balance_dest,
           is_fraud, is_flagged_fraud
        FROM transactions
        WHERE name_orig = ?
        ORDER BY step
        LIMIT 1
        """;

    try (Connection conn = ConnectionFactory.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {

      ps.setString(1, name);

      try (ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
          long step = rs.getLong("step");
          TransactionType type = TransactionParser.parseTransactionType(rs.getString("type"));
          BigDecimal amount = rs.getBigDecimal("amount");
          String nameOrig = rs.getString("name_orig");
          BigDecimal oldBalanceOrig = rs.getBigDecimal("old_balance_orig");
          BigDecimal newBalanceOrig = rs.getBigDecimal("new_balance_orig");
          String nameDest = rs.getString("name_Dest");
          BigDecimal oldBalanceDest = rs.getBigDecimal("old_balance_dest");
          BigDecimal newBalanceDest = rs.getBigDecimal("new_balance_dest");
          boolean isFraud = rs.getBoolean("is_fraud");
          boolean isFlaggedFraud = rs.getBoolean("is_flagged_fraud");

          return Optional.of(
              new Transaction(
                  step,
                  type,
                  amount,
                  new TransactionCustomer(nameOrig, oldBalanceOrig, newBalanceOrig),
                  new TransactionCustomer(nameDest, newBalanceOrig, newBalanceDest),
                  isFraud,
                  isFlaggedFraud));
        }
      }

    } catch (SQLException e) {
      throw new RuntimeException(e);
    }

    return Optional.empty();
  }

  @Override
  public void save(Transaction transaction) {

    try (Connection conn = ConnectionFactory.getConnection();
        PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

      setParameters(transaction, ps);

      ps.executeUpdate();

    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void save(Collection<Transaction> transactions) {

    try (Connection conn = ConnectionFactory.getConnection();
        PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

      transactions.forEach(
          transaction -> {
            try {
              setParameters(transaction, ps);
              ps.addBatch();
            } catch (SQLException e) {
              throw new RuntimeException(e);
            }
          });

      ps.executeBatch();

    } catch (SQLException e) {
      throw new RuntimeException("Erro ao salvar transações em lote.", e);
    }
  }

  @Override
  public void deleteAll() {

    final String sql = "DELETE FROM transactions";
    try (Connection conn = ConnectionFactory.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.executeUpdate();

    } catch (SQLException e) {
      throw new RuntimeException("Erro ao excluir transações.", e);
    }
  }

  private static void setParameters(Transaction transaction, PreparedStatement ps)
      throws SQLException {
    ps.setLong(1, transaction.step());
    ps.setString(2, transaction.type().name());
    ps.setBigDecimal(3, transaction.amount());

    ps.setString(4, transaction.origin().name());
    ps.setBigDecimal(5, transaction.origin().oldBalance());
    ps.setBigDecimal(6, transaction.origin().newBalance());

    ps.setString(7, transaction.recipient().name());
    ps.setBigDecimal(8, transaction.recipient().oldBalance());
    ps.setBigDecimal(9, transaction.recipient().newBalance());

    ps.setBoolean(10, transaction.isFraud());
    ps.setBoolean(11, transaction.isFlaggedFraud());
  }
}
