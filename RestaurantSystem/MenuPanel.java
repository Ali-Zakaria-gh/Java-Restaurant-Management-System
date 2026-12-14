package RestaurantSystem;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class MenuPanel extends JPanel {
    private List<MenuItem> allItems;
    private Order currentOrder;
    private Runnable onAdd; // Callback when item added
    private JPanel gridPanel;
    private Supplier<Boolean> isLoggedIn;
    private Runnable onRequireAuth;

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        if (bg != Color.WHITE) {
            btn.setBorderPainted(false);
        }
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (bg != Color.WHITE) {
                    btn.setBackground(bg.darker());
                } else {
                    btn.setBackground(new Color(230, 230, 230));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
    }

    public MenuPanel(List<MenuItem> allItems, Order order, Runnable onAdd, Supplier<Boolean> isLoggedIn,
            Runnable onRequireAuth) {
        this.allItems = allItems;
        this.currentOrder = order;
        this.onAdd = onAdd;
        this.isLoggedIn = isLoggedIn;
        this.onRequireAuth = onRequireAuth;

        setLayout(new BorderLayout());

        // Category Toolbar
        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        categoryPanel.setBackground(new Color(245, 245, 245));

        String[] categories = { "All", "Main", "Appetizer", "Drink", "Dessert" };
        for (String cat : categories) {
            JButton btn = new JButton(cat);
            styleButton(btn, Color.WHITE, Color.BLACK);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            btn.addActionListener(e -> filterMenu(cat));
            categoryPanel.add(btn);
        }
        add(categoryPanel, BorderLayout.NORTH);

        // Grid View
        gridPanel = new JPanel(new GridLayout(0, 3, 20, 20)); // 3 Cols, Larger Gap
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100)); // Increased side margins
        gridPanel.setBackground(Color.WHITE);

        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(Color.WHITE);
        wrapperPanel.add(gridPanel, BorderLayout.NORTH);

        add(new JScrollPane(wrapperPanel), BorderLayout.CENTER);

        // Initial load
        filterMenu("All");
    }

    private void filterMenu(String category) {
        gridPanel.removeAll();

        List<MenuItem> filtered = category.equals("All") ? allItems
                : allItems.stream().filter(i -> i.getCategory().equalsIgnoreCase(category))
                        .collect(Collectors.toList());

        for (MenuItem item : filtered) {
            gridPanel.add(createItemCard(item));
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createItemCard(MenuItem item) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10))); // Larger padding
        card.setBackground(Color.WHITE);

        // Image
        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(200, 200)); // Large Square
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setOpaque(true);
        imageLabel.setBackground(Color.WHITE);

        try {
            String imagePath = (item.getImageFile() != null) ? item.getImageFile() : "food_placeholder.jpg";
            ImageIcon icon = new ImageIcon(getClass().getResource(imagePath));
            Image img = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            imageLabel.setText("No Image");
        }

        card.add(imageLabel, BorderLayout.NORTH);

        // Name & Desc
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Color.WHITE);
        textPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Large Font
        nameLabel.setForeground(new Color(11, 61, 66));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><body style='width: 180px'>" + item.getDescription() + "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Large Font
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel priceLabel = new JLabel(String.format("%.0f SAR", item.getPrice())); // SAR Currency
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 16)); // Large Font
        priceLabel.setForeground(new Color(191, 89, 41));
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(nameLabel);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(descLabel);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(priceLabel);

        // Quantity & Add Panel
        JPanel actionPanel = new JPanel(new BorderLayout(5, 0));
        actionPanel.setBackground(Color.WHITE);

        // Quantity Controls
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        qtyPanel.setBackground(Color.WHITE);

        JLabel qtyLabel = new JLabel("1");
        qtyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        qtyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        qtyLabel.setPreferredSize(new Dimension(20, 20));

        int[] count = { 1 }; // Local state for this card

        JButton minusBtn = new JButton("-");
        styleButton(minusBtn, Color.LIGHT_GRAY, Color.BLACK);
        minusBtn.setPreferredSize(new Dimension(50, 30)); // Larger buttons
        minusBtn.setMargin(new Insets(0, 0, 0, 0));
        minusBtn.addActionListener(e -> {
            if (count[0] > 1) {
                count[0]--;
                qtyLabel.setText(String.valueOf(count[0]));
            }
        });

        JButton plusBtn = new JButton("+");
        styleButton(plusBtn, Color.LIGHT_GRAY, Color.BLACK);
        plusBtn.setPreferredSize(new Dimension(50, 30)); // Larger buttons
        plusBtn.setMargin(new Insets(0, 0, 0, 0));
        plusBtn.addActionListener(e -> {
            count[0]++;
            qtyLabel.setText(String.valueOf(count[0]));
        });

        qtyPanel.add(minusBtn);
        qtyPanel.add(qtyLabel);
        qtyPanel.add(plusBtn);

        // Add Button
        JButton addBtn = new JButton("Add");
        styleButton(addBtn, new Color(11, 61, 66), Color.WHITE);
        addBtn.addActionListener(e -> {
            // AUTH CHECK
            if (isLoggedIn != null && isLoggedIn.get()) {
                // Add item 'count' times
                for (int i = 0; i < count[0]; i++) {
                    currentOrder.addItem(item);
                }
                onAdd.run();
                // Reset count
                count[0] = 1;
                qtyLabel.setText("1");
            } else {
                // Trigger Login Redirect
                if (onRequireAuth != null)
                    onRequireAuth.run();
            }
        });

        actionPanel.add(qtyPanel, BorderLayout.CENTER);
        actionPanel.add(addBtn, BorderLayout.EAST);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.SOUTH);

        return card;
    }
}
