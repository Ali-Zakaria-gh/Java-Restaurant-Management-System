package RestaurantSystem;

import javax.swing.*;
import java.awt.*;

public class InvoiceDialog extends JDialog {
    public InvoiceDialog(JFrame parent, Order order) {
        super(parent, "M.A.T.H. KITCHEN - Invoice", true);
        setSize(400, 500);
        setLayout(new BorderLayout());
        setLocationRelativeTo(parent);

        // Header
        JPanel headerPanel = new JPanel(new GridLayout(3, 1));
        headerPanel.setBackground(new Color(11, 61, 66)); // Deep Teal
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel brandLabel = new JLabel("M.A.T.H. KITCHEN");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel dateLabel = new JLabel("Date: " + java.time.LocalDate.now());
        dateLabel.setForeground(Color.LIGHT_GRAY);
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel idLabel = new JLabel("Order ID: #" + order.getOrderId());
        idLabel.setForeground(Color.YELLOW);
        idLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        idLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(brandLabel);
        headerPanel.add(dateLabel);
        headerPanel.add(idLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Items List
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (CartItem item : order.getItems()) {
            JPanel row = new JPanel(new BorderLayout());
            row.add(new JLabel(item.getMenuItem().getName() + " x" + item.getQuantity()), BorderLayout.WEST);
            row.add(new JLabel(String.format("%.2f SAR", item.getTotalPrice())), BorderLayout.EAST);
            row.setMaximumSize(new Dimension(350, 25));
            itemsPanel.add(row);
        }

        add(new JScrollPane(itemsPanel), BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel totalLabel = new JLabel("Total: " + String.format("%.2f", order.getTotalPrice()) + " SAR");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton closeButton = new JButton("Close & Print");
        closeButton.addActionListener(e -> dispose());

        footerPanel.add(totalLabel, BorderLayout.NORTH);
        footerPanel.add(closeButton, BorderLayout.SOUTH);

        add(footerPanel, BorderLayout.SOUTH);
    }
}
