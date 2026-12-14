package RestaurantSystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    public static int saveOrder(String userEmail, Order order) {
        String insertOrderSQL = "INSERT INTO orders (user_email, total_price) VALUES (?, ?)";
        String insertItemSQL = "INSERT INTO order_items (order_id, item_name, quantity, price) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Insert Order
            int orderId = -1;
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSQL, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setString(1, userEmail);
                orderStmt.setDouble(2, order.getTotalPrice());
                orderStmt.executeUpdate();

                try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        orderId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating order failed, no ID obtained.");
                    }
                }
            }

            // 2. Insert Items
            try (PreparedStatement itemStmt = conn.prepareStatement(insertItemSQL)) {
                for (CartItem item : order.getItems()) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setString(2, item.getMenuItem().getName());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setDouble(4, item.getMenuItem().getPrice());
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            conn.commit(); // Commit Transaction
            return orderId;

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static List<String[]> getUserOrders(String userEmail) {
        List<String[]> orders = new ArrayList<>();
        String sql = "SELECT id, total_price, order_date FROM orders WHERE user_email = ? ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String id = String.valueOf(rs.getInt("id"));
                    String total = String.valueOf(rs.getDouble("total_price"));
                    String date = rs.getTimestamp("order_date").toString();
                    orders.add(new String[] { id, total, date });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public static List<String[]> getOrderItems(int orderId) {
        List<String[]> items = new ArrayList<>();
        String sql = "SELECT item_name, quantity, price FROM order_items WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("item_name");
                    String qty = String.valueOf(rs.getInt("quantity"));
                    String price = String.valueOf(rs.getDouble("price"));
                    items.add(new String[] { name, qty, price });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}
