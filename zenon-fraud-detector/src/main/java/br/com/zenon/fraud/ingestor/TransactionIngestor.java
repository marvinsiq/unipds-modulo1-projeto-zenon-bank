package br.com.zenon.fraud.ingestor;

import br.com.zenon.fraud.ingestor.parser.TransactionParser;
import br.com.zenon.fraud.model.Transaction;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class TransactionIngestor {

  private static final int MAX_LINES = 100000;
  protected final List<Transaction> transactions = new ArrayList<>();

  public TransactionIngestor(String fileName) {
    parseFile(fileName, MAX_LINES);
  }

  public TransactionIngestor(String fileName, int maxLines) {
    parseFile(fileName, maxLines);
  }

  private void parseFile(String fileName, int maxLines) {
    transactions.clear();
    Path filePath = Paths.get(fileName);
    try {
      List<String> lines = Files.readAllLines(filePath);
      transactions.addAll(
          lines.stream()
              .skip(1)
              .map(TransactionParser::parseLine)
              .filter(Optional::isPresent)
              .map(Optional::get)
              .limit(maxLines)
              .toList());
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public List<Transaction> getTransactions() {
    return transactions;
  }
}
