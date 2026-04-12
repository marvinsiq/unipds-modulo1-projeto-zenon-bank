package br.com.zenon;

import br.com.zenon.fraud.*;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReportMain {

  public static final String DATA_FILE = "data/PS_20174392719_1491204439457_log.csv";

  static void main() {
    IO.println("=================================================");
    TransactionReport transactionReport = new TransactionReport(DATA_FILE);
    TransactionReport.Statistics statistics = transactionReport.genertateReport();
    IO.println("Total de linhas: " + statistics.totalTransactions());
    IO.println("Total de fraudes: " + statistics.totalFrauds());
    IO.println("Valor total transacionado: %.2f".formatted(statistics.totalAmount()));
  }
}
