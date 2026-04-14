package br.com.zenon.fraud.repository;

import br.com.zenon.fraud.model.Transaction;

import java.util.Collection;
import java.util.Optional;

public interface TransactionRepository {

  public Optional<Transaction> findByOriginName(String name);
  public void save(Transaction transaction);

  public default void save(Collection<Transaction> transaction) {
    transaction.forEach(this::save);
  }

  public void deleteAll();
}
