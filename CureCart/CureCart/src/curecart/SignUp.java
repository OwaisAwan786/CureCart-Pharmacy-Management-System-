 package curecart;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignUp extends JFrame {

    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    private JLabel jLabel1;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel6;
    private JLabel jLabel7;
    private JLabel jLabel8;
    private JTextField jTextField1;
    private JTextField jTextField2;
    private JPasswordField jPasswordField1;
    private JButton jButton1;
    private JButton jButton2;

    public SignUp() {
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sign Up");
        setPreferredSize(new Dimension(800, 500));
        setLayout(null);

        jPanel1 = new JPanel();
        jPanel1.setBackground(new Color(255, 255, 255));
        jPanel1.setPreferredSize(new Dimension(800, 500));
        jPanel1.setLayout(null);
        add(jPanel1);
        jPanel1.setBounds(0, 0, 800, 500);

        jPanel2 = new JPanel();
        jPanel2.setBackground(new Color(0, 66, 66));
        jPanel2.setLayout(null);
        jPanel1.add(jPanel2);
        jPanel2.setBounds(0, 0, 400, 500);

        jLabel1 = new JLabel(new ImageIcon("E:\\EclipseJAVA\\CureCart\\Icon\\logo2.png"));
        jPanel2.add(jLabel1);
        jLabel1.setBounds(0, 137, 400, 137);

        jPanel3 = new JPanel();
        jPanel3.setBackground(new Color(255, 255, 255));
        jPanel3.setLayout(null);
        jPanel1.add(jPanel3);
        jPanel3.setBounds(400, 0, 400, 500);

        jLabel4 = new JLabel("SIGN UP");
        jLabel4.setFont(new Font("Segoe UI", Font.BOLD, 26));
        jLabel4.setForeground(Color.BLACK);
        jPanel3.add(jLabel4);
        jLabel4.setBounds(145, 28, 110, 30);

        jLabel5 = new JLabel("Full name");
        jLabel5.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jLabel5.setForeground(new Color(66, 66, 66));
        jPanel3.add(jLabel5);
        jLabel5.setBounds(28, 87, 110, 20);

        jTextField1 = new JTextField();
        jTextField1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jTextField1.setForeground(new Color(66, 66, 66));
        jPanel3.add(jTextField1);
        jTextField1.setBounds(28, 117, 332, 40);

        jLabel6 = new JLabel("Email");
        jLabel6.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jLabel6.setForeground(new Color(66, 66, 66));
        jPanel3.add(jLabel6);
        jLabel6.setBounds(28, 177, 110, 20);

        jTextField2 = new JTextField();
        jTextField2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jTextField2.setForeground(new Color(66, 66, 66));
        jPanel3.add(jTextField2);
        jTextField2.setBounds(28, 207, 332, 40);

        jLabel7 = new JLabel("Password");
        jLabel7.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jLabel7.setForeground(new Color(66, 66, 66));
        jPanel3.add(jLabel7);
        jLabel7.setBounds(28, 267, 110, 20);

        jPasswordField1 = new JPasswordField();
        jPasswordField1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jPasswordField1.setForeground(new Color(66, 66, 66));
        jPanel3.add(jPasswordField1);
        jPasswordField1.setBounds(28, 297, 332, 40);

        jButton1 = new JButton("Sign Up");
        jButton1.setFont(new Font("Segoe UI", Font.BOLD, 15));
        jButton1.setBackground(new Color(0, 66, 66));
        jButton1.setForeground(Color.WHITE);
        jPanel3.add(jButton1);
        jButton1.setBounds(28, 357, 91, 37);

        jLabel8 = new JLabel("I've an account");
        jLabel8.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jPanel3.add(jLabel8);
        jLabel8.setBounds(129, 396, 100, 20);

        jButton2 = new JButton("Login");
        jButton2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        jButton2.setBackground(new Color(0, 66, 66));
        jButton2.setForeground(Color.WHITE);
        jPanel3.add(jButton2);
        jButton2.setBounds(239, 396, 84, 31);

        jButton1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void jButton1ActionPerformed(ActionEvent evt) {
        String fullName = jTextField1.getText();
        String email = jTextField2.getText();
        String password = new String(jPasswordField1.getPassword());

        // Validating email format using regex
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }

        // Validating password format using regex
        if (!isValidPassword(password)) {
            JOptionPane.showMessageDialog(this, "Password must contain at least 8 characters, including uppercase, lowercase, and a number.");
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO users (full_name, email, password) VALUES (?, ?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, fullName);
                preparedStatement.setString(2, email);
                preparedStatement.setString(3, password);
                preparedStatement.executeUpdate();
                JOptionPane.showMessageDialog(this, "Sign Up Successful");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }

    }

    private void jButton2ActionPerformed(ActionEvent evt) {
        new Login().setVisible(true);
        this.dispose();
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        Pattern pattern = Pattern.compile(emailRegex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    private boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$";
        Pattern pattern = Pattern.compile(passwordRegex);
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }

   
}
