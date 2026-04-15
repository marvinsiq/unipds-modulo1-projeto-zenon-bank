package br.com.zenon.fraud.ingestor;

import br.com.zenon.fraud.ingestor.parser.TransactionParser;
import br.com.zenon.fraud.model.Transaction;
import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class BuffedReaderTransactionIngestor {

  private static final int MAX_LINES = 100000;
  protected final List<Transaction> transactions = new ArrayList<>();

  public BuffedReaderTransactionIngestor(String fileName) {
    parseFile(fileName, MAX_LINES);
  }

  public BuffedReaderTransactionIngestor(String fileName, int maxLines) {
    parseFile(fileName, maxLines);
  }

  private void parseFile(String fileName, int maxLines) {

    transactions.clear();
    Path filePath = Paths.get(fileName);
    try (BufferedReader br = new BufferedReader(new FileReader(filePath.toFile()))) {
      int cont = 0;
      String line = br.readLine(); // cabeçalho
      while (line != null && cont <= maxLines + 1) {
        cont++;
        line = br.readLine();
        Optional<Transaction> transaction = TransactionParser.parseLine(line);
        transaction.ifPresent(transactions::add);
      }
    } catch (FileNotFoundException e) {
      throw new RuntimeException("Arquivo não encontrado: " + fileName, e);
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public List<Transaction> getTransactions() {
    return transactions;
  }
}
