package br.com.zenon.fraud;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class TransactionIngestor {

  Logger logger = Logger.getLogger(TransactionIngestor.class.getName());

  private static final int MAX_LINES = 1000;
  private final List<Transaction> transactions = new ArrayList<>();

  public TransactionIngestor(String fileName) {
    parseFile(fileName);
  }

  private void parseFile(String fileName) {
    parseUsingNIO(fileName);
    //parseUsingBufferedReader(fileName);
    //parseUsingFileInputStream(fileName);
  }

  public void parseUsingNIO(String fileName) {
    transactions.clear();
    Path filePath = Paths.get(fileName);
      try {
        List<String> lines = Files.readAllLines(filePath);
        transactions.addAll(lines.stream().skip(1).limit(MAX_LINES).map(this::parseLine).toList());
      } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public void parseUsingBufferedReader(String fileName) {
    transactions.clear();
    Path filePath = Paths.get(fileName);
    try (BufferedReader br = new BufferedReader(new FileReader(filePath.toFile()))) {
      int cont = 0;
      String line = br.readLine(); // cabeçalho
      while (line != null && cont <= MAX_LINES + 1) {
        cont++;
        line = br.readLine();
        Transaction transaction = parseLine(line);
        if (transaction != null) {
          transactions.add(transaction);
        }
      }
    } catch (FileNotFoundException e) {
      throw new RuntimeException("Arquivo não encontrado: " + fileName, e);
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public void parseUsingFileInputStream(String fileName) {
    transactions.clear();
    try (FileInputStream fis = new FileInputStream(fileName);
        Scanner scanner = new Scanner(fis); ) {

      int cont = 0;
      while (scanner.hasNextLine() && cont <= MAX_LINES + 1) {
        String line = scanner.nextLine();
        cont++;
        if (cont == 1) {
          continue; // cabeçalho
        }
        Transaction transaction = parseLine(line);
        if (transaction != null) {
          transactions.add(transaction);
        }
      }
    } catch (FileNotFoundException e) {
      throw new RuntimeException("Arquivo não encontrado: " + fileName, e);
    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  private Transaction parseLine(String line) {
    if (line != null) {
      String[] splitLine = line.split(",");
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
        Long step = Long.valueOf(stepString);
        TransactionType type = TransactionType.valueOf(typeString);
        BigDecimal amount = new BigDecimal(amountString);
        BigDecimal oldbalanceOrg = new BigDecimal(oldbalanceOrgString);
        BigDecimal newbalanceOrig = new BigDecimal(newbalanceOrigString);
        BigDecimal oldbalanceDest = new BigDecimal(oldbalanceDestString);
        BigDecimal newbalanceDest = new BigDecimal(newbalanceDestString);
        boolean isFraud = "1".equals(isFraudString);
        boolean isFlaggedFraud = "1".equals(isFlaggedFraudString);

        return new Transaction(
            step,
            type,
            amount,
            new TransactionCustomer(nameOrig, oldbalanceOrg, newbalanceOrig),
            new TransactionCustomer(nameDest, oldbalanceDest, newbalanceDest),
            isFraud,
            isFlaggedFraud);
      } else {
        logger.warning("Ignorando a linha: " + line);
      }
    }

    return null;
  }

  public List<Transaction> getTransactions() {
    return transactions;
  }
}
