package br.com.zenon;

import br.com.zenon.fraud.*;
import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.repository.TransactionListRepository;
import br.com.zenon.fraud.repository.TransactionMapRepository;
import br.com.zenon.fraud.repository.TransactionRepository;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Main {

  public static final String DATA_FILE = "data/PS_20174392719_1491204439457_log.csv";

  static void main() {

    IO.println("=================================================");
    TransactionIngestor transactionIngestor =
        new TransactionIngestor(DATA_FILE);

    IO.println("Total de itens: " + transactionIngestor.getTransactions().size());
    transactionIngestor.getTransactions().stream().limit(10).forEach(IO::println);

    IO.println("=================================================");
    TransactionIngestor transactionIngestorBadData =
        new TransactionIngestor("data/paysim_with_bad_data.txt");
    IO.println("Total de itens: " + transactionIngestorBadData.getTransactions().size());
    transactionIngestorBadData.getTransactions().stream().limit(10).forEach(IO::println);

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

    IO.println("=================================================");
    TransactionRepository transactionRepositoryList, transactionRepositoryMap;

    transactionRepositoryList =
        new TransactionListRepository(transactionIngestor.getTransactions());
    transactionRepositoryMap = new TransactionMapRepository(transactionIngestor.getTransactions());

    findClient(transactionRepositoryList, "C12345");
    findClient(transactionRepositoryMap, "C12345");

    findClient(transactionRepositoryList, "C1231006815");
    findClient(transactionRepositoryMap, "C1231006815");

    findClient(transactionRepositoryList, "C1868032458");
    findClient(transactionRepositoryMap, "C1868032458");
  }

  private static void findClient(
      TransactionRepository transactionListRepository, String clientName) {
    Optional<Transaction> transaction =
        transactionListRepository.findByOriginName(clientName);
    transaction.ifPresentOrElse(
        IO::println, () -> IO.println("Transação não encontrada para o cliente " + clientName));
  }
}
