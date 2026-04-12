package br.com.zenon;

import br.com.zenon.fraud.TransactionIngestor;

public class Main {

  static void main() {

    IO.println("=================================================");
    TransactionIngestor transactionIngestor =
        new TransactionIngestor("data/PS_20174392719_1491204439457_log.csv");
    IO.println("Total de itens: " + transactionIngestor.getTransactions().size());
    transactionIngestor.getTransactions().stream().limit(10).forEach(IO::println);


    IO.println("=================================================");
    transactionIngestor =
            new TransactionIngestor("data/paysim_with_bad_data.txt");
    IO.println("Total de itens: " + transactionIngestor.getTransactions().size());
    transactionIngestor.getTransactions().stream().limit(10).forEach(IO::println);

    IO.println("=================================================");
  }
}
