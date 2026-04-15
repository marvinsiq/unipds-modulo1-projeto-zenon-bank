package br.com.zenon;

import br.com.zenon.fraud.*;
import br.com.zenon.fraud.constants.DataFile;
import br.com.zenon.fraud.ingestor.TransactionIngestor;
import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.repository.TransactionListRepository;
import br.com.zenon.fraud.repository.TransactionMapRepository;
import br.com.zenon.fraud.repository.TransactionRepository;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Main {



  static void main() {

    IO.println("=================================================");
    TransactionIngestor transactionIngestor = new TransactionIngestor(DataFile.ZENON_FILE);

    IO.println("Total de itens: " + transactionIngestor.getTransactions().size());
    transactionIngestor.getTransactions().stream().limit(10).forEach(IO::println);

    IO.println("=================================================");
    TransactionIngestor transactionIngestorBadData =
        new TransactionIngestor(DataFile.DATA_PAYSIM_WITH_BAD_DATA_TXT);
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
    Optional<Transaction> transaction = transactionListRepository.findByOriginName(clientName);
    transaction.ifPresentOrElse(
        IO::println, () -> IO.println("Transação não encontrada para o cliente " + clientName));
  }
}
