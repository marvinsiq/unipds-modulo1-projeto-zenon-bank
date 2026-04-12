package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

public record Transaction(
    Long step,
    TransactionType type,
    BigDecimal amount,
    TransactionCustomer origin,
    TransactionCustomer recipient,
    boolean isFraud,
    boolean isFlaggedFraud) {

  public Transaction {

    Objects.requireNonNull(step);
    if (step < 1) {
      throw new IllegalArgumentException("O valor de step deve ser positivo: " + step);
    }

    Objects.requireNonNull(type);

    Objects.requireNonNull(amount);
    if (amount.signum() < 0) {
      throw new RuntimeException("O valor de amount não pode ser negativo: " + amount + ".");
    }

    Objects.requireNonNull(origin);
    Objects.requireNonNull(recipient);
  }
}
