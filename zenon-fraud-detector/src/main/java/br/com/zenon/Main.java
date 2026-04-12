package br.com.zenon;

import br.com.zenon.fraud.FraudAnalyzer;
import br.com.zenon.fraud.Transaction;
import br.com.zenon.fraud.TransactionIngestor;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {

  static void main() {

    IO.println("=================================================");
    TransactionIngestor transactionIngestor =
        new TransactionIngestor("data/PS_20174392719_1491204439457_log.csv");
    IO.println("Total de itens: " + transactionIngestor.getTransactions().size());
    transactionIngestor.getTransactions().stream().limit(10).forEach(IO::println);

    IO.println("=================================================");
    transactionIngestor = new TransactionIngestor("data/paysim_with_bad_data.txt");
    IO.println("Total de itens: " + transactionIngestor.getTransactions().size());
    transactionIngestor.getTransactions().stream().limit(10).forEach(IO::println);

    IO.println("=================================================");

    FraudAnalyzer fraudAnalyzer = new FraudAnalyzer();
    IO.println("Total de Fraudes: " + fraudAnalyzer.countFrauds());
    IO.println("\nTop 3 fraudes de maior Valor: ");
    fraudAnalyzer.getBiggestFrauds(3).stream()
        .map(Transaction::amount)
        .forEach(amount -> IO.println("%.2f".formatted(amount)));

    IO.println("\nCientes suspeitos com maior valor de fraude: ");
    fraudAnalyzer.getCustomerMapFraudAmountSun().entrySet().stream()
        .limit(5)
        .map(Map.Entry::getKey)
        .collect(Collectors.toCollection(LinkedHashSet::new))
        .forEach(IO::println);

    IO.println("\nPrejuízo Total: %.2f".formatted(fraudAnalyzer.calculateTotalFraussLoss()));

    IO.println("\nFraudes por Tipo: ");
    fraudAnalyzer.countFraudsByType().forEach((k, v) -> IO.println(k + ": " + v));

  }
}
