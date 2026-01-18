package curecart;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends JFrame {

    private JTextField jTextField1;
    private JPasswordField jPasswordField1;
    private JButton jButton1;
    private JButton jButton2;

    public Login() {
        setTitle("LOGIN PAGE");
        setPreferredSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(null);
        main.setBackground(Color.WHITE);
        main.setPreferredSize(new Dimension(800, 500));
        setContentPane(main);

        JPanel right = new JPanel(null);
        right.setBackground(new Color(0x00, 0x66, 0x66));
        right.setBounds(0, 0, 400, 500);
        main.add(right);

        JPanel left = new JPanel(null);
        left.setBackground(Color.WHITE);
        left.setBounds(400, 0, 400, 500);
        main.add(left);

        JLabel title = new JLabel("LOGIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setBounds(140, 50, 200, 30);
        left.add(title);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setBounds(30, 130, 100, 20);
        left.add(emailLabel);

        jTextField1 = new JTextField();
        jTextField1.setBounds(30, 160, 343, 40);
        left.add(jTextField1);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setBounds(30, 210, 100, 20);
        left.add(passLabel);

        jPasswordField1 = new JPasswordField();
        jPasswordField1.setBounds(30, 240, 343, 40);
        left.add(jPasswordField1);

        jButton1 = new JButton("Login");
        jButton1.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jButton1.setForeground(Color.WHITE);
        jButton1.setBackground(new Color(0x00, 0x66, 0x66));
        jButton1.setBounds(30, 286, 343, 36);
        left.add(jButton1);

        jButton2 = new JButton("Sign Up");
        jButton2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jButton2.setForeground(Color.WHITE);
        jButton2.setBackground(new Color(0x00, 0x66, 0x66));
        jButton2.setBounds(225, 355, 140, 36);
        left.add(jButton2);

        jButton1.addActionListener(e -> doLogin());
        jButton2.addActionListener(e -> {
            new SignUp().setVisible(true);
            dispose();
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void doLogin() {
        String email = jTextField1.getText().trim();
        String password = new String(jPasswordField1.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.");
            return;
        }

        String dbPassword = encryptPassword(password); // currently same text

        try (Connection connection = DatabaseConnection.getConnection()) {

            String sql = "SELECT id FROM users WHERE email = ? AND password = ?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setString(2, dbPassword);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int loginId = rs.getInt("id");
                        new BillingPage(loginId).setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid email or password");
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private String encryptPassword(String password) {
        return password; // no encryption for now
    }
}
