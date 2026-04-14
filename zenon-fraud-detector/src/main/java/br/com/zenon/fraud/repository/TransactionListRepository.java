package br.com.zenon.fraud.repository;

import br.com.zenon.fraud.model.Transaction;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TransactionListRepository implements TransactionRepository {

    private final List<Transaction> transactions;

    public TransactionListRepository(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        long inicio = System.nanoTime();
        IO.println("\nBuscandp por '%s' na lista.".formatted(name));
        Optional<Transaction> first = this.transactions.stream().filter(t -> t.origin().name().equals(name)).findFirst();
        IO.println("Tempo gasto (list): %fms".formatted((System.nanoTime() - inicio) / 1_000_000.0));
        return first;
    }

    @Override
    public void save(Transaction transaction) {
        Objects.requireNonNull(transaction);
        transactions.add(transaction);
    }

    @Override
    public void deleteAll() {
        transactions.clear();
    }

}
