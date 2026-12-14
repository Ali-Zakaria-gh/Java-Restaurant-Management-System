package RestaurantSystem;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private JTextField emailField;
    private JPasswordField passField;
    private Runnable onLoginSuccess;
    private Runnable onSwitchToSignup;

    public LoginPanel(Runnable onLoginSuccess, Runnable onSwitchToSignup) {
        this.onLoginSuccess = onLoginSuccess;
        this.onSwitchToSignup = onSwitchToSignup;

        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Larger padding
        gbc.gridx = 0;
        gbc.gridy = 0;

        // Title
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 40)); // Larger Font
        title.setForeground(new Color(11, 61, 66));
        add(title, gbc);

        gbc.gridy++;
        emailField = createStyledTextField("Email Address");
        add(emailField, gbc);

        gbc.gridy++;
        passField = createStyledPasswordField("Password");
        add(passField, gbc);

        gbc.gridy++;
        JButton loginBtn = new JButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(300, 50)); // Bigger Button
        loginBtn.setBackground(new Color(11, 61, 66));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false); // Force color
        loginBtn.setOpaque(true); // Force color
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginBtn.addActionListener(e -> attemptLogin());
        add(loginBtn, gbc);

        gbc.gridy++;
        JButton signupLink = new JButton("Don't have an account? Sign Up");
        signupLink.setBorderPainted(false);
        signupLink.setContentAreaFilled(false);
        signupLink.setForeground(new Color(191, 89, 41));
        signupLink.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        signupLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupLink.addActionListener(e -> onSwitchToSignup.run());
        add(signupLink, gbc);
    }

    private JTextField createStyledTextField(String title) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(300, 60)); // Bigger Field
        field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        field.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                title,
                0,
                0,
                new Font("Segoe UI", Font.BOLD, 14)));
        return field;
    }

    private JPasswordField createStyledPasswordField(String title) {
        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(300, 60)); // Bigger Field
        field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        field.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                title,
                0,
                0,
                new Font("Segoe UI", Font.BOLD, 14)));
        return field;
    }

    private void attemptLogin() {
        String email = emailField.getText();
        String pass = new String(passField.getPassword());

        if (AuthService.login(email, pass)) {
            onLoginSuccess.run();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
