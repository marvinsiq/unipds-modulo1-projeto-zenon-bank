package br.com.zenon.fraud;

import br.com.zenon.fraud.ingestor.TransactionIngestor;
import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.model.TransactionType;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {

  private final TransactionIngestor transactionIngestor;

  public FraudAnalyzer() {
    this.transactionIngestor =
        new TransactionIngestor("data/PS_20174392719_1491204439457_log.csv", 50000);
  }

  protected Stream<Transaction> getTransactionFrauds() {
    return transactionIngestor.getTransactions().stream().filter(Transaction::isFraud);
  }

  public long countFrauds() {
    return getTransactionFrauds().count();
  }

  public List<Transaction> getBiggestFrauds() {
    return getBiggestFrauds(null);
  }

  public List<Transaction> getBiggestFrauds(Integer maxSize) {
    Stream<Transaction> stream =
        getTransactionFrauds().sorted(Comparator.comparing(Transaction::amount).reversed());
    if (maxSize != null) {
      return stream.limit(maxSize).toList();
    }
    return stream.toList();
  }

  /** Gera um mapa dos clientes com a quantidade de transçãoes fraudulentas. */
  public Map<String, Long> getCustomerMapFraudCount() {

    Map<String, Long> map =
        getTransactionFrauds()
            .collect(Collectors.groupingBy(t -> t.origin().name(), Collectors.counting()));

    // map.forEach((k, v) -> System.out.println(k + ": " + v));

    // retorna um novo mapa ordenado (LinkedHashMap)
    return map.entrySet().stream()
        .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
        .collect(
            Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
  }

  /** Gera um mapa dos cliente com a soma do valor de todas as transações fraudulentas */
  public Map<String, BigDecimal> getCustomerMapFraudAmountSun() {

    // Gera um mapa onde a chave é o nome do cliente e o valor a soma de todos os amount
    Map<String, BigDecimal> map =
        getTransactionFrauds()
            .collect(
                Collectors.groupingBy(
                    t -> t.origin().name(),
                    Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)));

    // map.forEach((k, v) -> System.out.println(k + ": " + v));

    // retorna um novo mapa ordenado (LinkedHashMap)
    return map.entrySet().stream()
        .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
        .collect(
            Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
  }

  public BigDecimal calculateTotalFraussLoss() {
    return getTransactionFrauds().map(Transaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public Map<TransactionType, Long> countFraudsByType() {
    return getTransactionFrauds()
        .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
  }
}
