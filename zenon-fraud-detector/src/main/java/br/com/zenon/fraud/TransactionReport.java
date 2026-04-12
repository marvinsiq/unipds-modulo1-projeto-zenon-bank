package br.com.zenon.fraud;

import java.io.Closeable;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

  private final String fileName;

  private record ReportTransaction(boolean isFraude, BigDecimal amount) {}

  public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount) {
    private static final Statistics ZERO = new Statistics(0, 0, BigDecimal.ZERO);

    private Statistics addReportTransaction(ReportTransaction reportTransaction) {
      return new Statistics(totalTransactions + 1, totalFrauds + (reportTransaction.isFraude() ? 1 : 0), totalAmount.add(reportTransaction.amount()));
    }
    private Statistics add(Statistics other) {
      return new Statistics(totalTransactions + other.totalTransactions(), totalFrauds + other.totalFrauds(), totalAmount.add(other.totalAmount()));
    }
  }

  public TransactionReport(String fileName) {
    this.fileName = fileName;
  }

  public Statistics genertateReport() {

    Path filePath = Paths.get(fileName);
    try (Stream<String> stream = Files.lines(filePath)) {
      return stream
          .skip(1)
          .map(this::parseLines)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .reduce(Statistics.ZERO,
                  Statistics::addReportTransaction,
                  Statistics::add);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private Optional<ReportTransaction> parseLines(String line) {
    String[] splitLine = line.split(",");
    try {
      if (splitLine.length == 11) {
        String isFraudString = splitLine[9];
        boolean isFraude = "1".equals(isFraudString);

        String amountString = splitLine[2];
        BigDecimal amount = new BigDecimal(amountString);

        return Optional.of(new ReportTransaction(isFraude, amount));
      }
    } catch (Exception e) {
      System.err.println("Erro: " + line + " - " + e.getMessage());
    }
    return Optional.empty();
  }
}
