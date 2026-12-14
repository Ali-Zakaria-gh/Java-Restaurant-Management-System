package RestaurantSystem;

import javax.swing.*;
import java.awt.*;

public class CartPanel extends JPanel {
    private Order currentOrder;
    private JPanel itemsListPanel;
    private JLabel totalLabel;
    private Runnable onUpdate; // Callback to update parent UI (badges etc.)
    private Runnable onCheckout; // Callback for checkout action

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        if (bg != Color.WHITE) {
            btn.setBorderPainted(false);
        }

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (bg != Color.WHITE)
                    btn.setBackground(bg.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
    }

    public CartPanel(Order order, Runnable onUpdate, Runnable onCheckout) {
        this.currentOrder = order;
        this.onUpdate = onUpdate;
        // this.onCheckout = onCheckout; // Logic handled in button

        setLayout(new BorderLayout());

        // Header
        JLabel header = new JLabel("Your Cart");
        header.setFont(new Font("Arial", Font.BOLD, 24));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        add(header, BorderLayout.NORTH);

        // Items List
        itemsListPanel = new JPanel();
        itemsListPanel.setLayout(new BoxLayout(itemsListPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(itemsListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // Footer (Summary + Checkout)
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        footerPanel.setBackground(new Color(245, 245, 245));

        totalLabel = new JLabel("Total: " + String.format("%.2f", currentOrder.getTotalPrice()) + " SAR");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JButton checkoutBtn = new JButton("Confirm Order");
        styleButton(checkoutBtn, new Color(191, 89, 41), Color.WHITE);
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        checkoutBtn.addActionListener(e -> {
            if (currentOrder.getItems().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cart is empty!", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String userEmail = AuthService.getCurrentUserEmail();
            if (userEmail == null) {
                JOptionPane.showMessageDialog(this, "Please login to order!", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int orderId = OrderRepository.saveOrder(userEmail, currentOrder);
            if (orderId > 0) {
                currentOrder.setOrderId(orderId);

                // Show Invoice Dialog
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                new InvoiceDialog(parentFrame, currentOrder).setVisible(true);

                JOptionPane.showMessageDialog(this, "Order received! Thank you.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                currentOrder.clearOrder();
                refresh();
                onUpdate.run();
                onCheckout.run(); // Navigate home or closing dialog
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save order. Try again.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        footerPanel.add(totalLabel, BorderLayout.NORTH);
        footerPanel.add(checkoutBtn, BorderLayout.SOUTH);
        add(footerPanel, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        itemsListPanel.removeAll();

        for (CartItem item : currentOrder.getItems()) {
            itemsListPanel.add(createCartItemRow(item));
            itemsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        totalLabel.setText("Total: " + String.format("%.2f", currentOrder.getTotalPrice()) + " SAR");

        itemsListPanel.revalidate();
        itemsListPanel.repaint();
    }

    private JPanel createCartItemRow(CartItem item) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        panel.setBackground(Color.WHITE);

        // Left: Name & Price
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(Color.WHITE);
        JLabel nameLabel = new JLabel(item.getMenuItem().getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel priceLabel = new JLabel(item.getMenuItem().getPrice() + " SAR");
        infoPanel.add(nameLabel);
        infoPanel.add(priceLabel);
        panel.add(infoPanel, BorderLayout.CENTER);

        // Right: Qty Controls & Remove
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlsPanel.setBackground(Color.WHITE);

        JButton minusBtn = new JButton("-");
        JLabel qtyLabel = new JLabel(String.valueOf(item.getQuantity()));
        JButton plusBtn = new JButton("+");
        JButton removeBtn = new JButton("X");
        removeBtn.setForeground(Color.RED);

        minusBtn.addActionListener(e -> {
            item.decrement();
            qtyLabel.setText(String.valueOf(item.getQuantity()));
            onUpdate.run();
            refresh();
        });

        plusBtn.addActionListener(e -> {
            item.increment();
            qtyLabel.setText(String.valueOf(item.getQuantity()));
            onUpdate.run();
            refresh();
        });

        removeBtn.addActionListener(e -> {
            currentOrder.removeItem(item);
            onUpdate.run();
            refresh();
        });

        controlsPanel.add(minusBtn);
        controlsPanel.add(qtyLabel);
        controlsPanel.add(plusBtn);
        controlsPanel.add(removeBtn);

        panel.add(controlsPanel, BorderLayout.EAST);

        return panel;
    }
}
