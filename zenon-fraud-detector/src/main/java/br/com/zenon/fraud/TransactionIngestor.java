package br.com.zenon.fraud;

import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.model.TransactionCustomer;
import br.com.zenon.fraud.model.TransactionType;
import br.com.zenon.fraud.parser.TransactionParser;

import java.io.*;
import java.math.BigDecimal;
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
    parseUsingNIO(fileName, maxLines);
    // parseUsingBufferedReader(fileName, maxLines);
    // parseUsingFileInputStream(fileName, maxLines);
  }

  public void parseUsingNIO(String fileName, int maxLines) {
    transactions.clear();
    Path filePath = Paths.get(fileName);
    try {
      List<String> lines = Files.readAllLines(filePath);
      transactions.addAll(
          lines.stream()
              .skip(1)
              .map(this::parseLine)
              .filter(Optional::isPresent)
              .map(Optional::get)
              .limit(maxLines)
              .toList());
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public void parseUsingBufferedReader(String fileName, int maxLines) {
    transactions.clear();
    Path filePath = Paths.get(fileName);
    try (BufferedReader br = new BufferedReader(new FileReader(filePath.toFile()))) {
      int cont = 0;
      String line = br.readLine(); // cabeçalho
      while (line != null && cont <= maxLines + 1) {
        cont++;
        line = br.readLine();
        Optional<Transaction> transaction = parseLine(line);
        transaction.ifPresent(transactions::add);
      }
    } catch (FileNotFoundException e) {
      throw new RuntimeException("Arquivo não encontrado: " + fileName, e);
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public void parseUsingFileInputStream(String fileName, int maxLines) {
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
        Optional<Transaction> transaction = parseLine(line);
        transaction.ifPresent(transactions::add);
      }
    } catch (FileNotFoundException e) {
      throw new RuntimeException("Arquivo não encontrado: " + fileName, e);
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  private Optional<Transaction> parseLine(String line) {
    if (line != null) {
      String[] splitLine = line.split(",");
      try {

        if (splitLine.length == 11) {
          int index = 0;

          String stepString = splitLine[index++];
          String typeString = splitLine[index++];
          String amountString = splitLine[index++];
          String nameOrig = splitLine[index++];
          String oldbalanceOrgString = splitLine[index++];
          String newbalanceOrigString = splitLine[index++];
          String nameDest = splitLine[index++];
          String oldbalanceDestString = splitLine[index++];
          String newbalanceDestString = splitLine[index++];
          String isFraudString = splitLine[index++];
          String isFlaggedFraudString = splitLine[index];

          // convert
          long step;
          try {
            step = Long.parseLong(stepString);
          } catch (Exception e) {
            throw new RuntimeException(
                "Erro ao converter valor de step para numérico: " + stepString + ".");
          }

          TransactionType type = TransactionParser.parseTransactionType(typeString);

          BigDecimal amount = convertToValidMoney(amountString);
          BigDecimal oldbalanceOrg = convertToValidMoney(oldbalanceOrgString);
          BigDecimal newbalanceOrig = convertToValidMoney(newbalanceOrigString);
          BigDecimal oldbalanceDest = convertToValidMoney(oldbalanceDestString);
          BigDecimal newbalanceDest = convertToValidMoney(newbalanceDestString);

          boolean isFraud = "1".equals(isFraudString);
          boolean isFlaggedFraud = "1".equals(isFlaggedFraudString);

          return Optional.of(
              new Transaction(
                  step,
                  type,
                  amount,
                  new TransactionCustomer(nameOrig, oldbalanceOrg, newbalanceOrig),
                  new TransactionCustomer(nameDest, oldbalanceDest, newbalanceDest),
                  isFraud,
                  isFlaggedFraud));
        } else {
          throw new RuntimeException("Quantidade de campos inválido: " + splitLine.length);
        }
      } catch (Exception e) {
        System.err.println("Erro: " + line + " - " + e.getMessage());
        return Optional.empty();
      }
    }

    return Optional.empty();
  }

  private BigDecimal convertToValidMoney(String valor) {

    if (valor == null || "".equals(valor.trim())) {
      throw new RuntimeException("Valor não pode ser vazio.");
    }
    BigDecimal valorBigDecimal = null;
    try {
      valorBigDecimal = new BigDecimal(valor);
    } catch (Exception e) {
      throw new RuntimeException("Erro ao converter valor monetário '" + valor + "'.");
    }
    return valorBigDecimal;
  }

  public List<Transaction> getTransactions() {
    return transactions;
  }
}
