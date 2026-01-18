package curecart;

import javax.swing.*; 
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Company extends JFrame implements ActionListener {
    private JTextField companyNameField, companyAddressField, companyPhoneField, companyExperienceField;
    private DefaultTableModel companyTableModel;
    private JTable companyTable;
    private Connection connection;

    public Company() {
        setTitle("Manage Company");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(800, 600));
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

        companyTableModel = new DefaultTableModel(null, new String[]{"ID", "NAME", "ADDRESS", "PHONE", "EXPERIENCE"});
        companyTable = new JTable(companyTableModel);

        companyNameField = new JTextField(20);
        companyAddressField = new JTextField(20);
        companyPhoneField = new JTextField(20);
        companyExperienceField = new JTextField(20);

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

        // Add buttons for navigation
        JButton goToCompanyButton = new JButton("GO TO MEDICINE");
        goToCompanyButton.setBackground(new Color(0x00, 0x66, 0x66));
        goToCompanyButton.setForeground(Color.WHITE);
        JButton goToBillingButton = new JButton("GO TO BILLING PAGE");
        goToBillingButton.setBackground(new Color(0x00, 0x66, 0x66));
        goToBillingButton.setForeground(Color.WHITE);
        JButton logOutButton = new JButton("LOG OUT");
        logOutButton.setBackground(new Color(0x00, 0x66, 0x66));
        logOutButton.setForeground(Color.WHITE);

        addButton.addActionListener(this);
        updateButton.addActionListener(this);
        deleteButton.addActionListener(this);
        clearButton.addActionListener(this);
        displayAllButton.addActionListener(this);
        showRecordButton.addActionListener(this);
        goToCompanyButton.addActionListener(this);
        goToBillingButton.addActionListener(this);
        logOutButton.addActionListener(this);

        JPanel leftInputPanel = createInputPanel();
        JPanel rightInputPanel = createInputPanel();
        JPanel buttonPanel = createButtonPanel();
        JPanel searchPanel = createSearchPanel();

        addComponentsToPanel(leftInputPanel, new JLabel("Name:"), companyNameField,
                new JLabel("Address:"), companyAddressField,
                new JLabel("Phone:"), companyPhoneField);

        addComponentsToPanel(rightInputPanel, new JLabel("Experience:"), companyExperienceField,
                goToCompanyButton,  goToBillingButton, logOutButton);

        addComponentsToPanel(buttonPanel, addButton, updateButton, deleteButton, clearButton, displayAllButton, showRecordButton);

        JPanel inputButtonPanel = new JPanel(new BorderLayout());
        inputButtonPanel.add(leftInputPanel, BorderLayout.WEST);
        inputButtonPanel.add(rightInputPanel, BorderLayout.CENTER);
        inputButtonPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel companyTablePanel = new JPanel(new BorderLayout());
        companyTablePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        companyTablePanel.add(new JScrollPane(companyTable), BorderLayout.CENTER);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(inputButtonPanel, BorderLayout.NORTH);
        mainPanel.add(companyTablePanel, BorderLayout.CENTER);

        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 6, 6, 6)); // 0 rows, 2 columns
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private void addComponentsToPanel(JPanel panel, Component... components) {
        for (Component component : components) {
            panel.add(component);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        switch (command) {
            case "ADD":
                addCompany();
                break;
            case "UPDATE":
                updateCompany();
                break;
            case "DELETE":
                deleteCompany();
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
            case "GO TO MEDICINE":
                // Navigate to the Medicine page
                Medicine medicinePage = new Medicine();
                medicinePage.setVisible(true);
                dispose(); // Close the current page
                break;
            case "GO TO BILLING PAGE":
                // Navigate to the BillingPage page
                BillingPage billingPage = new BillingPage();
                billingPage.setVisible(true);
                dispose(); // Close the current page
                break;
            case "LOG OUT":
                // Navigate to the login page or perform logout action
                // Assuming there is a Login class for login functionality
                Login loginPage = new Login();
                loginPage.setVisible(true);
                dispose(); // Close the current page
                break;
        }
    }

    private void addCompany() {
        String name = companyNameField.getText();
        String address = companyAddressField.getText();
        String phone = companyPhoneField.getText();
        String experience = companyExperienceField.getText();

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty() || experience.isEmpty()) {
            showMessage("Please fill in all fields.");
            return;
        }

        try {
            String query = "INSERT INTO company (name, address, phone, experience) VALUES (?, ?, ?, ?)";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, address);
            preparedStatement.setString(3, phone);
            preparedStatement.setString(4, experience);
            int rowsInserted = preparedStatement.executeUpdate();
            if (rowsInserted > 0) {
                showMessage("Company added successfully.");
                clearFields();
                displayAllRecords();
            } else {
                showMessage("Failed to add company.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void updateCompany() {
        String[] options = {"Search by ID", "Search by Name"};
        int choice = JOptionPane.showOptionDialog(this, "Choose search method:", "Update Company",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            // Search by ID
            String id = JOptionPane.showInputDialog(this, "Enter company ID:");
            if (id != null && !id.isEmpty()) {
                updateCompanyById(id);
            } else {
                showMessage("Please enter a valid company ID.");
            }
        } else if (choice == 1) {
            // Search by Name
            String name = JOptionPane.showInputDialog(this, "Enter company name:");
            if (name != null && !name.isEmpty()) {
                updateCompanyByName(name);
            } else {
                showMessage("Please enter a valid company name.");
            }
        }
    }

    private void updateCompanyById(String id) {
        try {
            String query = "SELECT * FROM company WHERE id = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                showUpdateCompanyDialog(resultSet);
            } else {
                showMessage("Company not found with the provided ID.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void updateCompanyByName(String name) {
        try {
            String query = "SELECT * FROM company WHERE name = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, name);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                showUpdateCompanyDialog(resultSet);
            } else {
                showMessage("Company not found with the provided name.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void showUpdateCompanyDialog(ResultSet resultSet) throws SQLException {
        String id = resultSet.getString("id");
        String name = resultSet.getString("name");
        String address = resultSet.getString("address");
        String phone = resultSet.getString("phone");
        String experience = resultSet.getString("experience");

        JPanel editPanel = new JPanel(new GridLayout(5, 2));
        editPanel.add(new JLabel("Name:"));
        JTextField nameField = new JTextField(name);
        editPanel.add(nameField);
        editPanel.add(new JLabel("Address:"));
        JTextField addressField = new JTextField(address);
        editPanel.add(addressField);
        editPanel.add(new JLabel("Phone:"));
        JTextField phoneField = new JTextField(phone);
        editPanel.add(phoneField);
        editPanel.add(new JLabel("Experience:"));
        JTextField experienceField = new JTextField(experience);
        editPanel.add(experienceField);

        int result = JOptionPane.showConfirmDialog(this, editPanel, "Edit Company", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText();
            String newAddress = addressField.getText();
            String newPhone = phoneField.getText();
            String newExperience = experienceField.getText();

            String updateQuery = "UPDATE company SET name = ?, address = ?, phone = ?, experience = ? WHERE id = ?";
            PreparedStatement updateStatement = connection.prepareStatement(updateQuery);
            updateStatement.setString(1, newName);
            updateStatement.setString(2, newAddress);
            updateStatement.setString(3, newPhone);
            updateStatement.setString(4, newExperience);
            updateStatement.setString(5, id);
            int rowsUpdated = updateStatement.executeUpdate();
            if (rowsUpdated > 0) {
                showMessage("Company updated successfully.");
                displayAllRecords();
            } else {
                showMessage("Failed to update company.");
            }
        }
    }

    private void deleteCompany() {
        String[] options = {"Search by ID", "Search by Name"};
        int choice = JOptionPane.showOptionDialog(this, "Choose search method:", "Delete Company",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            // Search by ID
            String id = JOptionPane.showInputDialog(this, "Enter company ID:");
            if (id != null && !id.isEmpty()) {
                deleteCompanyById(id);
            } else {
                showMessage("Please enter a valid company ID.");
            }
        } else if (choice == 1) {
            // Search by Name
            String name = JOptionPane.showInputDialog(this, "Enter company name:");
            if (name != null && !name.isEmpty()) {
                deleteCompanyByName(name);
            } else {
                showMessage("Please enter a valid company name.");
            }
        }
    }

    private void deleteCompanyById(String id) {
        try {
            String query = "DELETE FROM company WHERE id = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, id);
            int rowsDeleted = preparedStatement.executeUpdate();
            if (rowsDeleted > 0) {
                showMessage("Company deleted successfully.");
                displayAllRecords();
            } else {
                showMessage("Company not found with the provided ID.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void deleteCompanyByName(String name) {
        try {
            String query = "DELETE FROM company WHERE name = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, name);
            int rowsDeleted = preparedStatement.executeUpdate();
            if (rowsDeleted > 0) {
                showMessage("Company deleted successfully.");
                displayAllRecords();
            } else {
                showMessage("Company not found with the provided name.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }


    private void clearFields() {
        companyNameField.setText("");
        companyAddressField.setText("");
        companyPhoneField.setText("");
        companyExperienceField.setText("");
    }

    private void displayAllRecords() {
        try {
            String query = "SELECT * FROM company";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();

            companyTableModel.setRowCount(0); // Clear the existing table rows

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String address = resultSet.getString("address");
                String phone = resultSet.getString("phone");
                String experience = resultSet.getString("experience");
                companyTableModel.addRow(new Object[]{id, name, address, phone, experience});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void showRecord() {
        String[] options = {"Search by ID", "Search by Name"};
        int choice = JOptionPane.showOptionDialog(this, "Choose search method:", "Show Company Record",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            // Search by ID
            String id = JOptionPane.showInputDialog(this, "Enter company ID:");
            if (id != null && !id.isEmpty()) {
                showCompanyById(id);
            } else {
                showMessage("Please enter a valid company ID.");
            }
        } else if (choice == 1) {
            // Search by Name
            String name = JOptionPane.showInputDialog(this, "Enter company name:");
            if (name != null && !name.isEmpty()) {
                showCompanyByName(name);
            } else {
                showMessage("Please enter a valid company name.");
            }
        }
    }

    private void showCompanyById(String id) {
        try {
            String query = "SELECT * FROM company WHERE id = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            companyTableModel.setRowCount(0); // Clear the existing table rows

            if (resultSet.next()) {
                int companyId = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String address = resultSet.getString("address");
                String phone = resultSet.getString("phone");
                String experience = resultSet.getString("experience");
                companyTableModel.addRow(new Object[]{companyId, name, address, phone, experience});
            } else {
                showMessage("Company not found with the provided ID.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void showCompanyByName(String name) {
        try {
            String query = "SELECT * FROM company WHERE name = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, name);
            ResultSet resultSet = preparedStatement.executeQuery();

            companyTableModel.setRowCount(0); // Clear the existing table rows

            if (resultSet.next()) {
                int companyId = resultSet.getInt("id");
                String companyName = resultSet.getString("name");
                String address = resultSet.getString("address");
                String phone = resultSet.getString("phone");
                String experience = resultSet.getString("experience");
                companyTableModel.addRow(new Object[]{companyId, companyName, address, phone, experience});
            } else {
                showMessage("Company not found with the provided name.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Error: " + ex.getMessage());
        }
    }

    private void createTableIfNotExists() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS company (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100), " +
                "address VARCHAR(200), " +
                "phone VARCHAR(15), " +
                "experience VARCHAR(100)" +
                ")";
        PreparedStatement preparedStatement = connection.prepareStatement(createTableSQL);
        preparedStatement.executeUpdate();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    
}
