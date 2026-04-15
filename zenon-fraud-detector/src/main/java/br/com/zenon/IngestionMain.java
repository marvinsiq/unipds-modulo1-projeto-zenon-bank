package br.com.zenon;

import br.com.zenon.fraud.constants.DataFile;
import br.com.zenon.fraud.ingestor.EfficientTransactionIngestor;
import br.com.zenon.fraud.repository.TransactionRepository;
import br.com.zenon.fraud.repository.TransactionSQLRepository;

public class IngestionMain {

  static void main() {

    TransactionRepository repository = new TransactionSQLRepository();
    EfficientTransactionIngestor ingestor = new EfficientTransactionIngestor();

    long inicio;

    /*
    repository.deleteAll();
    inicio = System.currentTimeMillis();
    IO.println("Inicio da leitura e inserção 1 a 1");
    ingestor.readAsStream(DataFile.ZENON_FILE, repository::save);
    IO.println(
        "Tempo de leitura e inserção 1 a 1: %.2f (segundos)"
            .formatted((System.currentTimeMillis() - inicio) / 1_000.0));*/

    repository.deleteAll();
    inicio = System.currentTimeMillis();
    IO.println("Inicio da leitura e inserção em lote dos registros");
    ingestor.readBatch(DataFile.ZENON_FILE, null, 10_000, repository::save);
    IO.println(
        "Tempo de leitura e inserção em lote: %.2f (segundos)"
            .formatted((System.currentTimeMillis() - inicio) / 1_000.0));
  }
}
