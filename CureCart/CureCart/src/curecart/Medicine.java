 package curecart;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;
import javax.swing.border.EmptyBorder;

public class Medicine extends JFrame implements ActionListener {
    private JTextField medicineIdField, medicineNameField, priceField, quantityField, mDateField, eDateField;
    private JComboBox<String> companyComboBox;
    private DefaultTableModel medicineTableModel;
    private JTable medicineTable;
    private Connection connection;

    public Medicine() {
        setTitle("Manage Medicine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(900, 600));
        setBackground(new Color(0x00, 0x66, 0x66));

        // Initialize database connection
        try {
            connection = DatabaseConnection.getConnection();
            createTableIfNotExists();
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Failed to connect to the database.");
            System.exit(1);
        }

        // Create the medicine table model
        medicineTableModel = new DefaultTableModel(null, new String[]{"ID", "MEDNAME", "PRICE", "QUANTITY", "MDATE", "EDATE", "COMPANY"});
        medicineTable = new JTable(medicineTableModel);
        JScrollPane scrollPane = new JScrollPane(medicineTable);
        medicineTable.setFillsViewportHeight(true);
        medicineTable.getTableHeader().setReorderingAllowed(false);
        medicineTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        // Center align text in cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        medicineTable.setDefaultRenderer(Object.class, centerRenderer);

        // Set fixed column widths
        medicineTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        medicineTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        medicineTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        medicineTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        medicineTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        medicineTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        medicineTable.getColumnModel().getColumn(6).setPreferredWidth(200);

        // Initialize input fields and buttons
        medicineIdField = new JTextField(20);
        medicineNameField = new JTextField(10);
        priceField = new JTextField(20);
        quantityField = new JTextField(20);
        mDateField = new JTextField(20);
        eDateField = new JTextField(20);

        // Initialize Company ComboBox
        companyComboBox = new JComboBox<>();
        loadCompanies();

        // Create buttons and add action listeners
        JButton addButton = new JButton("ADD");
        addButton.setBackground(new Color(0x00, 0x66, 0x66));
        addButton.setForeground(Color.WHITE);
        JButton updateButton = new JButton("UPDATE");
        updateButton.setBackground(new Color(0x00, 0x66, 0x66));
        updateButton.setForeground(Color.WHITE);
        JButton deleteButton = new JButton("DELETE");
        deleteButton.setBackground(new Color(0x00, 0x66, 0x66));
        deleteButton.setForeground(Color.WHITE);
        JButton clearButton = new JButton("CLEAR");
        clearButton.setBackground(new Color(0x00, 0x66, 0x66));
        clearButton.setForeground(Color.WHITE);
        JButton displayAllButton = new JButton("DISPLAY ALL RECORDS");
        displayAllButton.setBackground(new Color(0x00, 0x66, 0x66));
        displayAllButton.setForeground(Color.WHITE);
        JButton showRecordButton = new JButton("SHOW RECORD");
        showRecordButton.setBackground(new Color(0x00, 0x66, 0x66));
        showRecordButton.setForeground(Color.WHITE);
        JButton goToBillingPageButton = new JButton("GO TO BILLING PAGE");
        goToBillingPageButton.setBackground(new Color(0x00, 0x66, 0x6));
        goToBillingPageButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        goToBillingPageButton.setForeground(Color.WHITE);
        goToBillingPageButton.addActionListener(this);


        addButton.addActionListener(this);
        updateButton.addActionListener(this);
        deleteButton.addActionListener(this);
        clearButton.addActionListener(this);
        displayAllButton.addActionListener(this);
        showRecordButton.addActionListener(this);

        // Add components to panels
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(displayAllButton);
        buttonPanel.add(showRecordButton);
        buttonPanel.add(goToBillingPageButton);


        JPanel inputPanel = new JPanel(new GridLayout(7, 4, 10, 12));
        inputPanel.setBorder(new EmptyBorder(20, 50, 10, 10));
        
        inputPanel.add(new JLabel("MEDNAME:"));
        inputPanel.add(medicineNameField);
        inputPanel.add(new JLabel("PRICE:"));
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("QUANTITY:"));
        inputPanel.add(quantityField);
        inputPanel.add(new JLabel("MDATE:"));
        inputPanel.add(mDateField);
        inputPanel.add(new JLabel("EDATE:"));
        inputPanel.add(eDateField);

        JPanel companyPanel = new JPanel(new FlowLayout());
        
        companyPanel.add(new JLabel("COMPANY:"));
        companyPanel.add(companyComboBox);
        companyPanel.setBorder(new EmptyBorder(20, 50, 50, 50));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(inputPanel, BorderLayout.WEST);
        mainPanel.add(companyPanel, BorderLayout.EAST);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String command = e.getActionCommand();
            switch (command) {
                case "ADD":
                    addMedicine();
                    break;
                case "UPDATE":
                    updateMedicine();
                    break;
                case "DELETE":
                    deleteMedicine();
                    break;
                case "CLEAR":
                    clearFields();
                    break;
                case "DISPLAY ALL RECORDS":
                    displayAllRecords();
                    break;
                case "SHOW RECORD":
                    showRecord();
                    break;
                case "GO TO BILLING PAGE":
                    // Open Billing Page
                    BillingPage billingPage = new BillingPage();
                    billingPage.setVisible(true);
                    dispose(); // Close the current page
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace(); // Print the stack trace to diagnose the issue
        }
    }
    private void addMedicine() {
        String name = medicineNameField.getText();
        String price = priceField.getText();
        String quantity = quantityField.getText();
        String mDate = mDateField.getText();
        String eDate = eDateField.getText();
        String company = companyComboBox.getSelectedItem().toString();

        if (name.isEmpty() || price.isEmpty() || quantity.isEmpty() || mDate.isEmpty() || eDate.isEmpty() || company.isEmpty()) {
            showMessage("Please fill in all fields.");
            return;
        }

        int quantityValue;
        try {
            quantityValue = Integer.parseInt(quantity);
            if (quantityValue <= 0) {
                showMessage("Quantity should be above zero.");
                return;
            }
        } catch (NumberFormatException ex) {
            showMessage("Invalid quantity. Please enter a numeric value.");
            return;
        }

        try {
            String query = "INSERT INTO medicine (medname, price, quantity, mdate, edate, company) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            preparedStatement.setString(1, name);
            preparedStatement.setString(2, price);
            preparedStatement.setInt(3, quantityValue);
            preparedStatement.setString(4, mDate);
            preparedStatement.setString(5, eDate);
            preparedStatement.setString(6, company);
            int rowsInserted = preparedStatement.executeUpdate();
            if (rowsInserted > 0) {
                showMessage("Medicine added successfully.");
                clearFields();
                displayAllRecords();
            } else {
                showMessage("Failed to add medicine.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void updateMedicine() {
        String[] options = {"Search by ID", "Search by Name"};
        int choice = JOptionPane.showOptionDialog(this, "Choose search method:", "Update Medicine",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            // Search by ID
            String id = JOptionPane.showInputDialog(this, "Enter medicine ID:");
            if (id != null && !id.isEmpty()) {
                searchAndUpdateMedicine("id", id);
            } else {
                showMessage("Invalid medicine ID.");
            }
        } else if (choice == 1) {
            // Search by Name
            String name = JOptionPane.showInputDialog(this, "Enter medicine name:");
            if (name != null && !name.isEmpty()) {
                searchAndUpdateMedicine("medname", name);
            } else {
                showMessage("Invalid medicine name.");
            }
        }
    }

    private void searchAndUpdateMedicine(String field, String value) {
        try {
            String query = "SELECT * FROM medicine WHERE " + field + " = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, value);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                String name = resultSet.getString("medname");
                String price = resultSet.getString("price");
                String quantity = resultSet.getString("quantity");
                String mDate = resultSet.getString("mdate");
                String eDate = resultSet.getString("edate");
                String company = resultSet.getString("company");

                // Create a dialog window to update the medicine information
                JTextField nameField = new JTextField(name);
                JTextField priceField = new JTextField(price);
                JTextField quantityField = new JTextField(quantity);
                JTextField mDateField = new JTextField(mDate);
                JTextField eDateField = new JTextField(eDate);
                JComboBox<String> companyComboBox = new JComboBox<>();
                loadCompaniesToComboBox(companyComboBox, company);

                JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
                panel.add(new JLabel("Medicine Name:"));
                panel.add(nameField);
                panel.add(new JLabel("Price:"));
                panel.add(priceField);
                panel.add(new JLabel("Quantity:"));
                panel.add(quantityField);
                panel.add(new JLabel("Manufacture Date:"));
                panel.add(mDateField);
                panel.add(new JLabel("Expiry Date:"));
                panel.add(eDateField);
                panel.add(new JLabel("Company:"));
                panel.add(companyComboBox);

                int option = JOptionPane.showConfirmDialog(this, panel, "Update Medicine", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (option == JOptionPane.OK_OPTION) {
                    String newName = nameField.getText();
                    String newPrice = priceField.getText();
                    String newQuantity = quantityField.getText();
                    String newMDate = mDateField.getText();
                    String newEDate = eDateField.getText();
                    String newCompany = companyComboBox.getSelectedItem().toString();

                    // Update the medicine information in the database
                    query = "UPDATE medicine SET medname = ?, price = ?, quantity = ?, mdate = ?, edate = ?, company = ? WHERE id = ?";
                    preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setString(1, newName);
                    preparedStatement.setString(2, newPrice);
                    preparedStatement.setString(3, newQuantity);
                    preparedStatement.setString(4, newMDate);
                    preparedStatement.setString(5, newEDate);
                    preparedStatement.setString(6, newCompany);
                    preparedStatement.setString(7, resultSet.getString("id"));
                    int rowsUpdated = preparedStatement.executeUpdate();
                    if (rowsUpdated > 0) {
                        showMessage("Medicine updated successfully.");
                        displayAllRecords();
                    } else {
                        showMessage("Failed to update medicine.");
                    }
                }
            } else {
                showMessage("Medicine not found.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }


    private void loadCompaniesToComboBox(JComboBox<String> companyComboBox2, String company) {
        // Fetch company names from the company table and populate the combo box
        try {
            String query = "SELECT NAME FROM company";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                companyComboBox2.addItem(resultSet.getString("NAME"));
            }
            // Select the appropriate company in the combo box
            companyComboBox2.setSelectedItem(company);
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void deleteMedicine() {
        String[] options = {"Delete by ID", "Delete by Name"};
        int choice = JOptionPane.showOptionDialog(this, "Choose delete method:", "Delete Medicine",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            // Delete by ID
            String id = JOptionPane.showInputDialog(this, "Enter medicine ID to delete:");
            if (id != null && !id.isEmpty()) {
                try {
                    String query = "DELETE FROM medicine WHERE id = ?";
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setString(1, id);
                    int rowsDeleted = preparedStatement.executeUpdate();
                    if (rowsDeleted > 0) {
                        showMessage("Medicine deleted successfully.");
                        displayAllRecords();
                    } else {
                        showMessage("Medicine not found.");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    showMessage("Error: " + ex.getMessage());
                }
            } else {
                showMessage("Invalid medicine ID.");
            }
        } else if (choice == 1) {
            // Delete by Name
            String name = JOptionPane.showInputDialog(this, "Enter medicine name to delete:");
            if (name != null && !name.isEmpty()) {
                try {
                    String query = "DELETE FROM medicine WHERE medname = ?";
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setString(1, name);
                    int rowsDeleted = preparedStatement.executeUpdate();
                    if (rowsDeleted > 0) {
                        showMessage("Medicine deleted successfully.");
                        displayAllRecords();
                    } else {
                        showMessage("Medicine not found.");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    showMessage("Error: " + ex.getMessage());
                }
            } else {
                showMessage("Invalid medicine name.");
            }
        }
    }

    private void clearFields() {
        medicineIdField.setText("");
        medicineNameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        mDateField.setText("");
        eDateField.setText("");
        companyComboBox.setSelectedIndex(0);
    }

    private void displayAllRecords() {
        try {
            String query = "SELECT * FROM medicine";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);
            medicineTableModel.setRowCount(0);
            while (resultSet.next()) {
                Vector<Object> row = new Vector<>();
                row.add(resultSet.getString("id"));
                row.add(resultSet.getString("medname"));
                row.add(resultSet.getString("price"));
                row.add(resultSet.getString("quantity"));
                row.add(resultSet.getString("mdate"));
                row.add(resultSet.getString("edate"));
                row.add(resultSet.getString("company"));
                medicineTableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void showRecord() {
        String[] options = {"Search by ID", "Search by Name"};
        int choice = JOptionPane.showOptionDialog(this, "Choose search method:", "Show Record",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            // Search by ID
            String id = JOptionPane.showInputDialog(this, "Enter medicine ID to show:");
            if (id != null && !id.isEmpty()) {
                try {
                    String query = "SELECT * FROM medicine WHERE id = ?";
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setString(1, id);
                    ResultSet resultSet = preparedStatement.executeQuery();
                    if (resultSet.next()) {
                        medicineTableModel.setRowCount(0);
                        Vector<Object> row = new Vector<>();
                        row.add(resultSet.getString("id"));
                        row.add(resultSet.getString("medname"));
                        row.add(resultSet.getString("price"));
                        row.add(resultSet.getString("quantity"));
                        row.add(resultSet.getString("mdate"));
                        row.add(resultSet.getString("edate"));
                        row.add(resultSet.getString("company"));
                        medicineTableModel.addRow(row);
                    } else {
                        showMessage("Medicine not found.");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    showMessage("Error: " + ex.getMessage());
                }
            } else {
                showMessage("Invalid medicine ID.");
            }
        } else if (choice == 1) {
            // Search by Name
            String name = JOptionPane.showInputDialog(this, "Enter medicine name to show:");
            if (name != null && !name.isEmpty()) {
                try {
                    String query = "SELECT * FROM medicine WHERE medname = ?";
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setString(1, name);
                    ResultSet resultSet = preparedStatement.executeQuery();
                    if (resultSet.next()) {
                        medicineTableModel.setRowCount(0);
                        do {
                            Vector<Object> row = new Vector<>();
                            row.add(resultSet.getString("id"));
                            row.add(resultSet.getString("medname"));
                            row.add(resultSet.getString("price"));
                            row.add(resultSet.getString("quantity"));
                            row.add(resultSet.getString("mdate"));
                            row.add(resultSet.getString("edate"));
                            row.add(resultSet.getString("company"));
                            medicineTableModel.addRow(row);
                        } while (resultSet.next());
                    } else {
                        showMessage("Medicine not found.");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    showMessage("Error: " + ex.getMessage());
                }
            } else {
                showMessage("Invalid medicine name.");
            }
        }
    }

    private void loadCompanies() {
        try {
            String query = "SELECT NAME FROM company";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                companyComboBox.addItem(resultSet.getString("NAME"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void createTableIfNotExists() throws SQLException {
        Statement statement = connection.createStatement();
        String query = "CREATE TABLE IF NOT EXISTS medicine (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "medname VARCHAR(255), " +
                "price VARCHAR(255), " +
                "quantity VARCHAR(255), " +
                "mdate VARCHAR(255), " +
                "edate VARCHAR(255), " +
                "company VARCHAR(255))";
        statement.execute(query);
    }

    
}
