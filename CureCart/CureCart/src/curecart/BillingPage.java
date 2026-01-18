package curecart;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class BillingPage extends JFrame  {

    // Logged-in user id (comes from Login.java)
    private final int loginId;

    private JTextField medicineField;
    private JTextField quantityField;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel totalPriceLabel;
    private double totalPrice = 0.0;

    // ✅ Constructor that receives loginId from Login.java
    public BillingPage(int loginId) {
        this.loginId = loginId;
        initUI();
    }

    // (Optional) If somewhere else you call BillingPage() without id,
    // it will still work, but loginId will be -1.
    public BillingPage() {
        this.loginId = -1;
        initUI();
    }

    private void initUI() {
        setTitle("Billing Page");
        setSize(830, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(10, 10));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel medicineLabel = new JLabel("Medicine:");
        inputPanel.add(medicineLabel);

        medicineField = new JTextField(15);
        inputPanel.add(medicineField);

        JLabel quantityLabel = new JLabel("Quantity:");
        inputPanel.add(quantityLabel);

        quantityField = new JTextField(5);
        inputPanel.add(quantityField);

        panel.add(inputPanel);

        Color buttonColor = new Color(0x00, 0x66, 0x66);

        JButton showButton = new JButton("Show");
        showButton.setBackground(buttonColor);
        showButton.setForeground(Color.WHITE);
        showButton.addActionListener(e -> fetchData());
        panel.add(showButton);

        JButton printBillButton = new JButton("Print Bill");
        printBillButton.setBackground(Color.YELLOW);
        printBillButton.addActionListener(e -> printBill());
        panel.add(printBillButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(Color.GREEN);
        clearButton.setForeground(Color.WHITE);
        clearButton.addActionListener(e -> clearTable());
        panel.add(clearButton);

        add(panel, BorderLayout.WEST);

        // Table
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);

        tableModel.addColumn("ID");
        tableModel.addColumn("Medicine Name");
        tableModel.addColumn("Quantity");
        tableModel.addColumn("Manufacture Date");
        tableModel.addColumn("Expiry Date");
        tableModel.addColumn("Company");
        tableModel.addColumn("Price");

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton goToCompanyButton = new JButton("GO TO COMPANY");
        JButton goToMedicineButton = new JButton("MEDICINE PAGE");
        JButton logOutButton = new JButton("LOG OUT");

        goToCompanyButton.setBackground(buttonColor);
        goToCompanyButton.setForeground(Color.WHITE);
        goToMedicineButton.setBackground(buttonColor);
        goToMedicineButton.setForeground(Color.WHITE);
        logOutButton.setBackground(buttonColor);
        logOutButton.setForeground(Color.WHITE);

        buttonPanel.add(goToCompanyButton);
        buttonPanel.add(goToMedicineButton);
        buttonPanel.add(logOutButton);

        totalPriceLabel = new JLabel("Total Price: 0.00");
        buttonPanel.add(totalPriceLabel);

        add(buttonPanel, BorderLayout.SOUTH);

        // ✅ No popup now — direct navigation
        goToCompanyButton.addActionListener(e -> {
            Company companyPage = new Company();
            companyPage.setVisible(true);
            dispose();
        });

        goToMedicineButton.addActionListener(e -> {
            Medicine medicinePage = new Medicine();
            medicinePage.setVisible(true);
            dispose();
        });

        logOutButton.addActionListener(e -> {
            Login loginPage = new Login();
            loginPage.setVisible(true);
            dispose();
        });
    }

    private void fetchData() {
        String medicineName = medicineField.getText().trim();
        String quantityText = quantityField.getText().trim();
        int enteredQuantity;

        if (medicineName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter medicine name", "Missing Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            enteredQuantity = Integer.parseInt(quantityText);
            if (enteredQuantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity should be above zero", "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for quantity", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            String query =
                    "SELECT m.ID, m.MEDNAME, m.QUANTITY, m.MDATE, m.EDATE, c.name AS COMPANY, m.PRICE " +
                    "FROM medicine m JOIN company c ON m.COMPANY = c.name " +
                    "WHERE m.MEDNAME = ?";

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, medicineName);

                try (ResultSet resultSet = statement.executeQuery()) {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

                    if (resultSet.next()) {
                        int availableQuantity = resultSet.getInt("QUANTITY");

                        if (enteredQuantity > availableQuantity) {
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Only " + availableQuantity + " units of " + medicineName + " are available.",
                                    "Insufficient Stock",
                                    JOptionPane.WARNING_MESSAGE
                            );
                            return;
                        }

                        Object[] row = {
                                resultSet.getInt("ID"),
                                resultSet.getString("MEDNAME"),
                                enteredQuantity,
                                parseDate(resultSet.getString("MDATE"), dateFormat),
                                parseDate(resultSet.getString("EDATE"), dateFormat),
                                resultSet.getString("COMPANY"),
                                resultSet.getDouble("PRICE")
                        };
                        tableModel.addRow(row);

                        totalPrice += enteredQuantity * resultSet.getDouble("PRICE");
                        totalPriceLabel.setText(String.format("Total Price: %.2f", totalPrice));
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "No medicine found with the name: " + medicineName,
                                "No Data",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private java.sql.Date parseDate(String dateString, SimpleDateFormat dateFormat) {
        if (dateString == null) return null;
        try {
            java.util.Date parsedDate = dateFormat.parse(dateString);
            return new java.sql.Date(parsedDate.getTime());
        } catch (ParseException e) {
            // If date format mismatch, return null (to avoid crash)
            return null;
        }
    }

    private void printBill() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No items in bill.", "Empty Bill", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder bill = new StringBuilder();
        bill.append("Bill Summary\n");
        bill.append("====================================\n");

        double totalAmount = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int id = (int) tableModel.getValueAt(i, 0);
            String medName = (String) tableModel.getValueAt(i, 1);
            int quantity = (int) tableModel.getValueAt(i, 2);
            double price = (double) tableModel.getValueAt(i, 6);

            double amount = quantity * price;
            totalAmount += amount;

            bill.append(String.format("%-15s: %d\n", "ID", id));
            bill.append(String.format("%-15s: %s\n", "Medicine Name", medName));
            bill.append(String.format("%-15s: %d\n", "Quantity", quantity));
            bill.append(String.format("%-15s: %.2f\n", "Price per unit", price));
            bill.append("------------------------------------\n");
        }

        bill.append(String.format("%-15s: %.2f\n", "Total Price", totalAmount));
        bill.append("====================================\n");

        JTextArea textArea = new JTextArea(bill.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        int option = JOptionPane.showOptionDialog(
                this,
                scrollPane,
                "Bill",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"OK", "Print", "Cancel"},
                "OK"
        );

        if (option == 0) { // OK
            deductStocks();
            JOptionPane.showMessageDialog(this, "Bill saved and stock updated.");
        } else if (option == 1) { // Print
            System.out.println("Printing Bill:\n" + bill);
            deductStocks();
            JOptionPane.showMessageDialog(this, "Printed! Stock updated.");
        }
    }

    private void clearTable() {
        tableModel.setRowCount(0);
        totalPrice = 0.0;
        totalPriceLabel.setText(String.format("Total Price: %.2f", totalPrice));
    }

    private void deductStocks() {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int id = (int) tableModel.getValueAt(i, 0);
            int quantity = (int) tableModel.getValueAt(i, 2);
            deductStock(id, quantity);
        }
    }

    private void deductStock(int id, int quantityToDeduct) {
        String updateQuery = "UPDATE medicine SET QUANTITY = QUANTITY - ? WHERE ID = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {
                preparedStatement.setInt(1, quantityToDeduct);
                preparedStatement.setInt(2, id);
                preparedStatement.executeUpdate();
            }

            connection.commit();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deducting stock: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
