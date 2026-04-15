package br.com.zenon;

import br.com.zenon.fraud.repository.TransactionRepository;
import br.com.zenon.fraud.repository.TransactionSQLRepository;

public class DBMain {

  static void main(String[] args) {
    IO.println("=================================================");

    TransactionRepository repository = new TransactionSQLRepository();
    repository
        .findByOriginName("C1231006815")
        .ifPresentOrElse(
            IO::println, () -> IO.println("Transação não encontrada para o cliente C1231006815"));
    repository
        .findByOriginName("C12345")
        .ifPresentOrElse(
            IO::println, () -> IO.println("Transação não encontrada para o cliente C12345"));
  }
}
