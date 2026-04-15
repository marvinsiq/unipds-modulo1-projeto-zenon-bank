package br.com.zenon.fraud.ingestor.parser;

import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.model.TransactionCustomer;
import br.com.zenon.fraud.model.TransactionType;
import java.math.BigDecimal;
import java.util.Optional;

public class TransactionParser {

  public static Optional<Transaction> parseLine(String line) {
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

          TransactionType type =
              br.com.zenon.fraud.parser.TransactionParser.parseTransactionType(typeString);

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

  protected static BigDecimal convertToValidMoney(String valor) {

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
}
