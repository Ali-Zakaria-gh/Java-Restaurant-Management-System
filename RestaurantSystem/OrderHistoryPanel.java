package RestaurantSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class OrderHistoryPanel extends JPanel {

    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private Runnable onBack;

    public OrderHistoryPanel(Runnable onBack) {
        this.onBack = onBack;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 50, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("My Previous Orders");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JButton backBtn = new JButton("Back to Menu");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setBackground(new Color(255, 255, 255));
        backBtn.setForeground(Color.BLACK);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> onBack.run());

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(backBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = { "Order ID", "Date", "Total Price (SAR)" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        ordersTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ordersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        ordersTable.getTableHeader().setBackground(new Color(230, 230, 230));

        // Row Selection Listener
        ordersTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && ordersTable.getSelectedRow() != -1) {
                int row = ordersTable.getSelectedRow();
                String orderId = (String) tableModel.getValueAt(row, 0);
                showOrderDetails(Integer.parseInt(orderId));
                ordersTable.clearSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadOrders() {
        tableModel.setRowCount(0); // Clear existing
        String userEmail = AuthService.getCurrentUserEmail();

        if (userEmail == null)
            return;

        List<String[]> orders = OrderRepository.getUserOrders(userEmail);
        for (String[] order : orders) {
            // Order: {id, total, date}
            tableModel.addRow(new Object[] { order[0], order[2], order[1] });
        }
    }

    private void showOrderDetails(int orderId) {
        List<String[]> items = OrderRepository.getOrderItems(orderId);

        StringBuilder details = new StringBuilder();
        details.append("Order #").append(orderId).append("\n\n");
        details.append("Items:\n--------------------------------\n");

        for (String[] item : items) {
            details.append(String.format("- %s (x%s): %s SAR\n", item[0], item[1], item[2]));
        }

        JOptionPane.showMessageDialog(this, new JTextArea(details.toString()), "Order Details",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
