package br.com.zenon.fraud.model;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {
  public TransactionCustomer {

    Objects.requireNonNull(name);
    if (name.trim().isEmpty()) {
      throw new IllegalArgumentException("Nome não pode ser vazio.");
    }

    Objects.requireNonNull(oldBalance);
    if (oldBalance.signum() < 0) {
      throw new RuntimeException(
          "O valor de oldBalance não pode ser negativo: " + oldBalance + ".");
    }

    Objects.requireNonNull(newBalance);
    if (newBalance.signum() < 0) {
      throw new RuntimeException(
          "O valor de newBalance não pode ser negativo: " + newBalance + ".");
    }
  }
}
