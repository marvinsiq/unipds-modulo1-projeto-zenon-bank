package br.com.zenon.fraud.ingestor;

import br.com.zenon.fraud.ingestor.parser.TransactionParser;
import br.com.zenon.fraud.model.Transaction;
import java.io.*;
import java.util.*;

public class FileInputStreamTransactionIngestor {

  private static final int MAX_LINES = 100000;
  protected final List<Transaction> transactions = new ArrayList<>();

  public FileInputStreamTransactionIngestor(String fileName) {
    parseFile(fileName, MAX_LINES);
  }

  public FileInputStreamTransactionIngestor(String fileName, int maxLines) {
    parseFile(fileName, maxLines);
  }

  private void parseFile(String fileName, int maxLines) {

    transactions.clear();
    try (FileInputStream fis = new FileInputStream(fileName);
        Scanner scanner = new Scanner(fis); ) {

      int cont = 0;
      while (scanner.hasNextLine() && cont <= maxLines + 1) {
        String line = scanner.nextLine();
        cont++;
        if (cont == 1) {
          continue; // cabeçalho
        }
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
