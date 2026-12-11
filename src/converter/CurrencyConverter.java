package converter;

import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class CurrencyConverter extends JFrame {
    private final JTextField amount = new JTextField(22);
    private final JComboBox<Currency> currency = new JComboBox<>(Currency.values());
    private final JButton convert = new JButton("Convert");
    private final JLabel result = new JLabel("Result will appear here.");
    private final JLabel source = new JLabel("Live-Rates market quotes (UTC)");
    private final MarketRates rates = new MarketRates();
    private static final DateTimeFormatter UTC = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    public CurrencyConverter() {
        super("Currency Converter");
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 5));
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        form.add(new JLabel("India - Indian rupee (INR) amount"));
        form.add(amount);
        form.add(new JLabel("Convert to"));
        form.add(currency);
        form.add(convert);
        form.add(result);
        form.add(source);
        convert.addActionListener(event -> startConversion());
        setContentPane(form);
        getRootPane().setDefaultButton(convert);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void startConversion() {
        String input = amount.getText().trim();
        // Accept whole numbers and decimals, including amounts such as .50.
        if (!input.matches("[0-9]+|[0-9]*[.][0-9]+")) {
            result.setText("Enter a non-negative number in INR.");
            return;
        }
        BigDecimal rupees = new BigDecimal(input);
        Currency target = (Currency) currency.getSelectedItem();
        setBusy(true);
        result.setText("Getting market quote...");
        source.setText("Live-Rates market quotes (UTC)");
        new Thread(() -> fetchResult(rupees, target), "rate-lookup").start();
    }

    // Fetch on a worker thread. Update Swing controls on the UI thread.
    private void fetchResult(BigDecimal rupees, Currency target) {
        try {
            var quote = rates.convert(rupees, target);
            String value = "Result: " + quote.amount().toPlainString() + " " + target.name();
            String time = "Live-Rates | " + UTC.format(quote.quotedAt());
            SwingUtilities.invokeLater(() -> finish(value, time));
        } catch (Exception error) {
            SwingUtilities.invokeLater(() -> finish("Quote unavailable. Try again later.", "Live-Rates"));
        }
    }

    private void finish(String message, String quoteTime) {
        result.setText(message);
        source.setText(quoteTime);
        setBusy(false);
        pack();
    }

    private void setBusy(boolean busy) {
        amount.setEnabled(!busy);
        currency.setEnabled(!busy);
        convert.setEnabled(!busy);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurrencyConverter().setVisible(true));
    }
}
