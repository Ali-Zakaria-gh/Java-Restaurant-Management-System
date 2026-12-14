package RestaurantSystem;

import javax.swing.*;
import java.awt.*;

public class SignupPanel extends JPanel {
    private JTextField userField;
    private JTextField emailField;
    private JPasswordField passField;
    private Runnable onSignupSuccess;
    private Runnable onBackToLogin;

    public SignupPanel(Runnable onSignupSuccess, Runnable onBackToLogin) {
        this.onSignupSuccess = onSignupSuccess;
        this.onBackToLogin = onBackToLogin;

        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Larger padding
        gbc.gridx = 0;
        gbc.gridy = 0;

        // Title
        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 40)); // Larger Font
        title.setForeground(new Color(11, 61, 66));
        add(title, gbc);

        gbc.gridy++;
        userField = createStyledTextField("Username");
        add(userField, gbc);

        gbc.gridy++;
        emailField = createStyledTextField("Email");
        add(emailField, gbc);

        gbc.gridy++;
        passField = createStyledPasswordField("Password");
        add(passField, gbc);

        gbc.gridy++;
        JButton signupBtn = new JButton("Sign Up");
        signupBtn.setPreferredSize(new Dimension(300, 50)); // Bigger Button
        signupBtn.setBackground(new Color(191, 89, 41));
        signupBtn.setForeground(Color.WHITE);
        signupBtn.setFocusPainted(false);
        signupBtn.setBorderPainted(false); // Force color
        signupBtn.setOpaque(true); // Force color
        signupBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        signupBtn.addActionListener(e -> attemptSignup());
        add(signupBtn, gbc);

        gbc.gridy++;
        JButton backLink = new JButton("Already have an account? Sign In");
        backLink.setBorderPainted(false);
        backLink.setContentAreaFilled(false);
        backLink.setForeground(new Color(11, 61, 66));
        backLink.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLink.addActionListener(e -> onBackToLogin.run());
        add(backLink, gbc);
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

    private void attemptSignup() {
        String user = userField.getText();
        String email = emailField.getText();
        String pass = new String(passField.getPassword());

        if (user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (AuthService.signup(user, email, pass)) {
            JOptionPane.showMessageDialog(this, "Account created! Please login.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            onSignupSuccess.run();
        } else {
            JOptionPane.showMessageDialog(this, "Signup failed. Email might be taken.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
