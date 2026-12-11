package converter;

import java.math.BigDecimal;
import javax.swing.*;

public class CurrencyConverter extends JFrame {
    private final JTextField amount = new JTextField(22);
    private final JComboBox<Currency> from = new JComboBox<>(Currency.values());
    private final JComboBox<Currency> to = new JComboBox<>(Currency.values());
    private final JButton swap = new JButton("Swap");
    private final JButton convert = new JButton("Convert");
    private final JLabel result = new JLabel("Result will appear here.");
    private final JLabel source = new JLabel("Live-Rates market quotes (UTC)");
    private final MarketRates rates = new MarketRates();

    public CurrencyConverter() {
        super("Currency Converter");
        to.setSelectedItem(Currency.USD);
        swap.addActionListener(event -> swapCurrencies());
        convert.addActionListener(event -> startConversion());
        setContentPane(createForm());
        getRootPane().setDefaultButton(convert);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createForm() {
        JPanel form = new JPanel();
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GroupLayout layout = new GroupLayout(form);
        form.setLayout(layout);

        JComponent[] rows = {
            new JLabel("Amount"), amount, new JLabel("From"), from, swap,
            new JLabel("To"), to, convert, result, source
        };
        var column = layout.createParallelGroup();
        var stack = layout.createSequentialGroup();
        for (JComponent row : rows) {
            column.addComponent(row, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE);
            stack.addComponent(row);
            if (row != source) stack.addGap(5);
        }
        layout.setHorizontalGroup(column);
        layout.setVerticalGroup(stack);
        layout.linkSize(SwingConstants.VERTICAL, rows);
        return form;
    }

    private void swapCurrencies() {
        Object previous = from.getSelectedItem();
        from.setSelectedItem(to.getSelectedItem());
        to.setSelectedItem(previous);
        if (amount.getText().trim().isEmpty()) {
            result.setText("Enter an amount to convert.");
            source.setText(" ");
        } else {
            startConversion();
        }
    }

    private void startConversion() {
        String input = amount.getText().trim();
        // Accept whole numbers and decimals, including amounts such as .50.
        if (!input.matches("[0-9]+|[0-9]*[.][0-9]+")) {
            result.setText("Enter a non-negative number.");
            source.setText(" ");
            return;
        }
        BigDecimal value = new BigDecimal(input);
        Currency origin = (Currency) from.getSelectedItem();
        Currency target = (Currency) to.getSelectedItem();
        setBusy(true);
        result.setText("Getting market quote...");
        source.setText("Live-Rates market quotes (UTC)");
        new Thread(() -> fetchResult(value, origin, target), "rate-lookup").start();
    }

    // Fetch on a worker thread. Update Swing controls on the UI thread.
    private void fetchResult(BigDecimal input, Currency origin, Currency target) {
        try {
            var quote = rates.convert(input, origin, target);
            String value = "Result: " + quote.amount().toPlainString() + " " + target.name();
            SwingUtilities.invokeLater(() -> finish(value, quote.sourceLabel()));
        } catch (Exception error) {
            System.err.println("Rate lookup failed: " + error);
            SwingUtilities.invokeLater(() -> finish("Quote unavailable. Try again later.",
                    "Check internet access to Live-Rates and ECB."));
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
        from.setEnabled(!busy);
        to.setEnabled(!busy);
        swap.setEnabled(!busy);
        convert.setEnabled(!busy);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurrencyConverter().setVisible(true));
    }
}
