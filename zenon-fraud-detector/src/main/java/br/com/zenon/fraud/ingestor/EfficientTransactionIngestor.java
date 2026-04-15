package br.com.zenon.fraud.ingestor;

import br.com.zenon.fraud.ingestor.parser.TransactionParser;
import br.com.zenon.fraud.model.Transaction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

  public void readAsStream(String fileName, Integer maxLines, Consumer<Transaction> consumer) {

    Path filePath = Paths.get(fileName);
    try (Stream<String> lines = Files.lines(filePath); ) {

      Stream<String> stream = lines.skip(1);

      if (maxLines != null) {
        stream = stream.limit(maxLines);
      }

      stream
          .map(TransactionParser::parseLine)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .forEach(consumer);

    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }

  public void readBatch(
      String fileName, Integer maxLines, int batchSize, Consumer<List<Transaction>> consumer) {

    Path filePath = Paths.get(fileName);
    try (ExecutorService executorService = Executors.newFixedThreadPool(10);
        Stream<String> lines = Files.lines(filePath); ) {

      Stream<String> stream = lines.skip(1);

      if (maxLines != null) {
        stream = stream.limit(maxLines);
      }

      Iterator<Transaction> iterator =
          stream
              .map(TransactionParser::parseLine)
              .filter(Optional::isPresent)
              .map(Optional::get)
              .iterator();

      List<Transaction> batch = new ArrayList<>(batchSize);
      while (iterator.hasNext()) {
        batch.add(iterator.next());
        if (batch.size() == batchSize) {
          List<Transaction> batchList = new ArrayList<>(batch);
          batch.clear();
          executorService.submit(() -> consumer.accept(batchList));
        }
      }

      // Envia o último lote caso tenha sobrado itens (menos de BATCH_SIZE)
      if (!batch.isEmpty()) {
        executorService.submit(() -> consumer.accept(batch));
      }

    } catch (IOException e) {
      throw new RuntimeException("Erro de IO", e);
    }
  }
}
