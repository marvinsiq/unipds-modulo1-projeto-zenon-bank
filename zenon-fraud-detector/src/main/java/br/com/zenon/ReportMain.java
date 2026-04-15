package br.com.zenon;

import br.com.zenon.fraud.constants.DataFile;
import br.com.zenon.fraud.model.TransactionReport;

import java.text.NumberFormat;
import java.util.*;

public class ReportMain {

  static void main(String[] args) {
    IO.println("=================================================");
    TransactionReport transactionReport = new TransactionReport(DataFile.ZENON_FILE);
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
