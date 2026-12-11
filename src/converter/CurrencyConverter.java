package converter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class CurrencyConverter extends JFrame {
    private final JTextField amount = new JTextField(18);
    private final JComboBox<Currency> currency = new JComboBox<>(Currency.values());
    private final JLabel result = new JLabel("Result will appear here.");
    private final JLabel source = new JLabel("Live-Rates market quotes (internet required)");
    private final JButton convert = new JButton("Convert");
    private final MarketRates rates = new MarketRates();
    private static final DateTimeFormatter UTC = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    public CurrencyConverter() {
        super("Currency Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel title = new JLabel("INR currency converter");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        panel.add(title, BorderLayout.NORTH);
        panel.add(createForm(), BorderLayout.CENTER);
        panel.add(result, BorderLayout.SOUTH);
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 5));
        form.add(source);
        form.add(new JLabel("India - Indian rupee (INR) amount"));
        form.add(amount);
        form.add(new JLabel("Convert to"));
        form.add(currency);
        convert.addActionListener(event -> showConversion());
        form.add(convert);
        getRootPane().setDefaultButton(convert);
        return form;
    }

    private void showConversion() {
        String input = amount.getText().trim();
        // Accept whole numbers (830) or decimals (12.50 or .50).
        if (!input.matches("[0-9]+|[0-9]*[.][0-9]+")) {
            result.setForeground(new Color(160, 36, 36));
            result.setText("Enter a non-negative number in INR.");
            return;
        }
        BigDecimal rupees = new BigDecimal(input);
        Currency selected = (Currency) currency.getSelectedItem();
        setBusy(true);
        source.setText("Live-Rates market quotes");
        result.setText("Getting market quote...");
        new SwingWorker<MarketRates.Conversion, Void>() {
            protected MarketRates.Conversion doInBackground() throws Exception {
                return rates.convert(rupees, selected);
            }

            protected void done() {
                try {
                    var quote = get();
                    source.setText("Live-Rates | " + UTC.format(quote.quotedAt()));
                    result.setForeground(new Color(18, 92, 72));
                    result.setText("Result: " + quote.amount().toPlainString() + " " + selected.name());
                } catch (ExecutionException | InterruptedException ex) {
                    result.setForeground(new Color(160, 36, 36));
                    result.setText("Quote unavailable. Try again later.");
                } finally {
                    setBusy(false);
                    pack();
                }
            }
        }.execute();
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

