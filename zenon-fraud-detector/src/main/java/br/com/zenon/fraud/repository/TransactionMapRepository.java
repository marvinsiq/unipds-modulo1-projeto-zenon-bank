package br.com.zenon.fraud.repository;

import br.com.zenon.fraud.model.Transaction;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {

  private final Map<String, Transaction> transactions;

  public TransactionMapRepository(List<Transaction> transactions) {
    this.transactions = transactions.stream()
            .collect(Collectors.toMap(
                    transaction -> transaction.origin().name(), // Chave
                    Function.identity(),                        // Valor (a própria transação)
                    (existente, nova) -> existente              // Mantém a primeira ocorrência
            ));
  }

  @Override
  public Optional<Transaction> findByOriginName(String name) {
    long inicio = System.nanoTime();
    IO.println("\nBuscandp por '%s' no mapa.".formatted(name));
    Optional<Transaction> transaction =  Optional.ofNullable(this.transactions.get(name));
    IO.println("Tempo gasto (map): %fms".formatted((System.nanoTime() - inicio) / 1_000_000.0));
    return transaction;
  }

  @Override
  public void save(Transaction transaction) {
    Objects.requireNonNull(transaction);
    transactions.put(transaction.origin().name(), transaction);
  }

  @Override
  public void deleteAll() {
    transactions.clear();
  }
}
