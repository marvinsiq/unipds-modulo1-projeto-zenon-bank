package br.com.zenon;

import br.com.zenon.fraud.*;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;

public class ReportMain {

  public static final String DATA_FILE = "data/PS_20174392719_1491204439457_log.csv";

  static void main(String[] args) {
    IO.println("=================================================");
    TransactionReport transactionReport = new TransactionReport(DATA_FILE);
    TransactionReport.Statistics statistics = transactionReport.genertateReport();

    Locale locale = Locale.of("pt");
    if (args.length > 0) {
      if (args[0].equalsIgnoreCase("en")) {
        locale = Locale.US;
      } else {
        IO.println("Valor inválido para internacionalização. Valores permitidos: [pt, en]");
      }
    }

    ResourceBundle bundle = ResourceBundle.getBundle("report", locale);

    String totalLines = bundle.getString("report.total.lines");
    String totalFrauds = bundle.getString("report.total.frauds");
    String totalAmount = bundle.getString("report.total.amount");

    String formattedTotalTransactions =
        NumberFormat.getIntegerInstance(locale).format(statistics.totalTransactions());
    String formattedTotalFrauds =
        NumberFormat.getIntegerInstance(locale).format(statistics.totalFrauds());

    var decimalFormat = NumberFormat.getCurrencyInstance(locale);
    decimalFormat.setCurrency(Currency.getInstance("USD"));
    String formattedTotalAmount = decimalFormat.format(statistics.totalAmount());

    IO.println(totalLines + ": " + formattedTotalTransactions);
    IO.println(totalFrauds + ": " + formattedTotalFrauds);
    IO.println(totalAmount + ": " + formattedTotalAmount);
  }
}
