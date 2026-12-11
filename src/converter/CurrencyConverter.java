package converter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.*;

public class CurrencyConverter extends JFrame {
    private final JTextField amount = new JTextField(18);
    private final JComboBox<Currency> currency = new JComboBox<>(Currency.values());
    private final JLabel result = new JLabel("Result will appear here.");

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
        form.add(new JLabel("Predefined sample rates (offline)"));
        form.add(new JLabel("Amount in INR"));
        form.add(amount);
        form.add(new JLabel("Convert to"));
        form.add(currency);
        JButton convert = new JButton("Convert");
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
        result.setForeground(new Color(18, 92, 72));
        result.setText("Result: " + selected.convert(rupees).toPlainString() + " " + selected);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurrencyConverter().setVisible(true));
    }
}

