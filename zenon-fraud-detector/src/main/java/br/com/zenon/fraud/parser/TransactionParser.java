package br.com.zenon.fraud.parser;

import br.com.zenon.fraud.model.TransactionType;

public class TransactionParser {
  public static TransactionType parseTransactionType(String typeString) {
    TransactionType type;
    try {
      type = TransactionType.valueOf(typeString);
    } catch (Exception e) {
      throw new RuntimeException("Tipo invalido: " + typeString + ".");
    }
    return type;
  }
}
