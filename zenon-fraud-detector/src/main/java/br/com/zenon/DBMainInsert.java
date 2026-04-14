package br.com.zenon;

import br.com.zenon.fraud.TransactionIngestor;
import br.com.zenon.fraud.repository.TransactionRepository;
import br.com.zenon.fraud.repository.TransactionSQLRepository;

public class DBMainInsert {

  public static final String DATA_FILE = "data/PS_20174392719_1491204439457_log.csv";

  static void main(String[] args) {
    IO.println("=================================================");
    TransactionIngestor transactionIngestor = new TransactionIngestor(DATA_FILE, 10_000);

    TransactionRepository repository = new TransactionSQLRepository();
    long inicio;

    repository.deleteAll();
    inicio = System.currentTimeMillis();
    transactionIngestor.getTransactions().forEach(repository::save);
    IO.println("Tempo de inserção 1 a 1: %.2f (segundos)".formatted((System.currentTimeMillis() - inicio) / 1_000.0));

    repository.deleteAll();
    inicio = System.currentTimeMillis();
    repository.save(transactionIngestor.getTransactions());
    IO.println("Tempo de inserção em lote: %.2f (segundos)".formatted((System.currentTimeMillis() - inicio) / 1_000.0));


    IO.println("=================================================");
    repository.findByOriginName("C1231006815").ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente C1231006815"));
    repository.findByOriginName("C12345").ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente C12345"));
  }
}
