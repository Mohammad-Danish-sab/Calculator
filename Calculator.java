import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Simple Calculator (Java Swing)
 * Supports: addition (+), subtraction (-), multiplication (×), modulus (%), power (^), clear (C)
 *
 * Save as Calculator.java, compile with: javac Calculator.java
 * Run with: java Calculator
 */
public class Calculator extends JFrame implements ActionListener {
    private final JTextField display;
    private String currentOp = "";   // current operator
    private double result = 0;         // stored result / left operand
    private boolean startNumber = true; // indicates whether we're entering a new number

    public Calculator() {
        super("Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(320, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        // Display
        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.PLAIN, 28));
        add(display, BorderLayout.NORTH);

        // Buttons
        String[] buttons = {
            "C", "^", "%", "×",
            "7", "8", "9", "-",
            "4", "5", "6", "+",
            "1", "2", "3", "=",
            "0", "."
        };

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 4, 6, 6));

        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Arial", Font.PLAIN, 20));
            btn.addActionListener(this);
            panel.add(btn);
        }

        // Fill remaining grid cells if needed
        while (panel.getComponentCount() < 20) panel.add(new JLabel());

        add(panel, BorderLayout.CENTER);

        // Make UI look nicer
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("0123456789.".contains(cmd)) {
            numberPressed(cmd);
            return;
        }

        switch (cmd) {
            case "C":
                clearAll();
                break;
            case "+": case "-": case "×": case "%": case "^":
                operatorPressed(cmd);
                break;
            case "=":
                calculateResult();
                currentOp = "";
                break;
        }
    }

    private void numberPressed(String key) {
        if (startNumber) {
            // start a new number
            if (key.equals(".")) display.setText("0.");
            else display.setText(key);
            startNumber = false;
        } else {
            // append
            if (key.equals(".") && display.getText().contains(".")) return; // ignore second dot
            display.setText(display.getText() + key);
        }
    }

    private void operatorPressed(String op) {
        try {
            double x = Double.parseDouble(display.getText());
            if (!currentOp.isEmpty()) {
                // chain calculation
                result = applyOp(result, x, currentOp);
            } else {
                result = x;
            }
        } catch (NumberFormatException ex) {
            display.setText("0");
            result = 0;
        }
        currentOp = op;
        startNumber = true;
        display.setText(trimDouble(result));
    }

    private void calculateResult() {
        if (currentOp.isEmpty()) return;
        try {
            double x = Double.parseDouble(display.getText());
            result = applyOp(result, x, currentOp);
            display.setText(trimDouble(result));
            startNumber = true;
        } catch (NumberFormatException ex) {
            display.setText("Error");
            startNumber = true;
        }
    }

    private double applyOp(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "×": return a * b;
            case "%": return a % b; // modulus
            case "^": return Math.pow(a, b); // power
            default: return b;
        }
    }

    private void clearAll() {
        display.setText("0");
        result = 0;
        currentOp = "";
        startNumber = true;
    }

    private String trimDouble(double val) {
        if (val == (long) val) return String.format("%d", (long) val);
        else return String.format("%s", val);
    }

    public static void main(String[] args) {
        // Use system look and feel if available
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(Calculator::new);
    }
}