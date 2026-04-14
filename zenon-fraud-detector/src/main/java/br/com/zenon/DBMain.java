package br.com.zenon;

import br.com.zenon.fraud.TransactionIngestor;
import br.com.zenon.fraud.model.Transaction;
import br.com.zenon.fraud.model.TransactionReport;
import br.com.zenon.fraud.repository.TransactionRepository;
import br.com.zenon.fraud.repository.TransactionSQLRepository;

import java.util.Locale;

public class DBMain {

  public static final String DATA_FILE = "data/PS_20174392719_1491204439457_log.csv";

  static void main(String[] args) {
    IO.println("=================================================");

    TransactionRepository repository = new TransactionSQLRepository();
    repository.findByOriginName("C1231006815").ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente C1231006815"));
    repository.findByOriginName("C12345").ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente C12345"));
  }
}
