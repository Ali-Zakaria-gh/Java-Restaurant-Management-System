package RestaurantSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthService {

    private static String currentUserEmail = null;
    private static String currentUsername = null;

    public static String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static void logout() {
        currentUserEmail = null;
        currentUsername = null;
    }

    public static boolean login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password); // In real app, hash this!

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    currentUserEmail = email;
                    currentUsername = rs.getString("username");
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean signup(String username, String email, String password) {
        String sql = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, password); // In real app, hash this!

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            // e.g. Duplicate email
            System.err.println("Signup failed: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage(), "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
