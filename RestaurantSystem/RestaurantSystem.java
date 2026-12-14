package RestaurantSystem;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantSystem extends JFrame {
    private CardLayout cardLayout;
    private JPanel centerPanel;
    private Order currentOrder;
    private JButton cartButton;
    private JPanel topBar;
    private boolean isLoggedIn = false;
    private JPanel rightWrapper;

    // Panels
    private MenuPanel menuPanel;
    private CartPanel cartPanel;
    private OrderHistoryPanel orderHistoryPanel;

    public RestaurantSystem() {
        // Init Data
        currentOrder = new Order();
        List<MenuItem> menuItems = initializeMenu();

        // Setup Frame
        setTitle("M.A.T.H. KITCHEN");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Load Logo
        ImageIcon logoIcon = null;
        try {
            logoIcon = new ImageIcon(getClass().getResource("logo.jpg"));
            setIconImage(logoIcon.getImage());
        } catch (Exception e) {
            System.out.println("Logo not found");
        }

        // --- Top Navigation Bar ---
        topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(11, 61, 66)); // Deep Teal
        topBar.setPreferredSize(new Dimension(getWidth(), 80));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        topBar.setVisible(true); // Always visible

        // Brand & Logo Area
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        brandPanel.setOpaque(false);
        brandPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        brandPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                showCard("Home");
            }
        });

        if (logoIcon != null) {
            Image img = logoIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(img));
            brandPanel.add(logoLabel);
        }

        JLabel brandLabel = new JLabel("M.A.T.H. KITCHEN");
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brandPanel.add(brandLabel);

        JPanel brandWrapper = new JPanel(new GridBagLayout());
        brandWrapper.setOpaque(false);
        brandWrapper.add(brandPanel);

        // Nav Buttons
        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        navButtons.setOpaque(false);

        JButton menuBtn = createNavButton("Menu");
        // Update Menu Button Color to be distinct (Orange-ish)
        styleButton(menuBtn, new Color(191, 89, 41), Color.WHITE);

        menuBtn.addActionListener(e -> showCard("Menu"));

        navButtons.add(menuBtn);

        JPanel navWrapper = new JPanel(new GridBagLayout());
        navWrapper.setOpaque(false);
        navWrapper.add(navButtons);

        // Right Side (Dynamic)
        rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);
        updateTopBar(); // Initial State

        topBar.add(brandWrapper, BorderLayout.WEST);
        topBar.add(navWrapper, BorderLayout.CENTER);
        topBar.add(rightWrapper, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // --- Center Panel (CardLayout) ---
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        centerPanel.setBackground(Color.WHITE);

        // 0. Auth Panels
        LoginPanel loginPanel = new LoginPanel(this::loginSuccess, () -> showCard("Signup"));
        SignupPanel signupPanel = new SignupPanel(() -> showCard("Login"), () -> showCard("Login"));

        // 1. Home Panel
        JPanel homePanel = createHomePanel(logoIcon);

        // 2. Menu Panel
        menuPanel = new MenuPanel(menuItems, currentOrder, this::updateCartBadge,
                () -> isLoggedIn,
                () -> showCard("Login"));

        // 3. Cart Panel
        cartPanel = new CartPanel(currentOrder, this::updateCartBadge, this::checkout);

        // 4. Order History Panel
        orderHistoryPanel = new OrderHistoryPanel(() -> showCard("Home"));

        centerPanel.add(loginPanel, "Login");
        centerPanel.add(signupPanel, "Signup");
        centerPanel.add(homePanel, "Home");
        centerPanel.add(menuPanel, "Menu");
        centerPanel.add(cartPanel, "Cart");
        centerPanel.add(orderHistoryPanel, "Orders"); // Add to CardLayout

        add(centerPanel, BorderLayout.CENTER);

        // Start at Home
        showCard("Home");
    }

    private void updateTopBar() {
        rightWrapper.removeAll();
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        if (!isLoggedIn) {
            // Guest Mode
            JButton signInBtn = new JButton("Sign In");
            styleButton(signInBtn, Color.WHITE, new Color(11, 61, 66));
            signInBtn.addActionListener(e -> showCard("Login"));

            JButton signUpBtn = new JButton("Sign Up");
            styleButton(signUpBtn, new Color(191, 89, 41), Color.WHITE);
            signUpBtn.addActionListener(e -> showCard("Signup"));

            rightPanel.add(signInBtn);
            rightPanel.add(signUpBtn);
        } else {
            // User Mode
            // Welcome Label
            String username = AuthService.getCurrentUsername();
            if (username != null) {
                JLabel welcomeLabel = new JLabel("Welcome " + username);
                welcomeLabel.setForeground(Color.WHITE);
                welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15)); // Spacing
                rightPanel.add(welcomeLabel);
            }

            JButton ordersBtn = new JButton("My Orders");
            styleButton(ordersBtn, new Color(11, 61, 66), Color.WHITE); // Same as specific nav setup
            ordersBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            ordersBtn.addActionListener(e -> {
                orderHistoryPanel.loadOrders(); // Refresh list
                showCard("Orders");
            });

            cartButton = new JButton("Cart (0)");
            styleButton(cartButton, new Color(191, 89, 41), Color.WHITE);
            cartButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
            cartButton.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
            cartButton.addActionListener(e -> {
                cartPanel.refresh();
                showCard("Cart");
            });

            JButton logoutBtn = new JButton("Logout");
            styleButton(logoutBtn, Color.RED.darker(), Color.WHITE);
            logoutBtn.addActionListener(e -> logout());

            rightPanel.add(ordersBtn);
            rightPanel.add(cartButton);
            rightPanel.add(logoutBtn);
        }

        rightWrapper.add(rightPanel);
        rightWrapper.revalidate();
        rightWrapper.repaint();
    }

    private void loginSuccess() {
        isLoggedIn = true;
        updateTopBar();
        showCard("Home");
    }

    private void logout() {
        isLoggedIn = false;
        AuthService.logout(); // Clear auth state
        currentOrder.clearOrder();
        updateTopBar();
        showCard("Home"); // Go home instead of login screen for better UX
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (bg != Color.WHITE) {
            btn.setBorderPainted(false);
        }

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

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, new Color(11, 61, 66), Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        return btn;
    }

    private JPanel createHomePanel(ImageIcon logoIcon) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 20, 10);

        if (logoIcon != null) {
            Image img = logoIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(img));
            p.add(logoLabel, gbc);
            gbc.gridy++;
        }

        JLabel welcome = new JLabel("Welcome to M.A.T.H. KITCHEN", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(new Color(11, 61, 66));
        p.add(welcome, gbc);

        gbc.gridy++;
        JLabel slogan = new JLabel("Precision & Flavor", SwingConstants.CENTER);
        slogan.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        slogan.setForeground(Color.GRAY);
        p.add(slogan, gbc);

        gbc.gridy++;
        JButton startBtn = new JButton("Start Ordering");
        styleButton(startBtn, new Color(191, 89, 41), Color.WHITE);
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 22)); // Override font size
        startBtn.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        startBtn.addActionListener(e -> showCard("Menu"));

        p.add(startBtn, gbc);
        return p;
    }

    private void showCard(String name) {
        cardLayout.show(centerPanel, name);
    }

    private void updateCartBadge() {
        int count = currentOrder.getTotalItemsCount();
        cartButton.setText("Cart (" + count + ")");
    }

    private void checkout() {
        // Navigation callback only, logic is in CartPanel
        updateCartBadge();
        showCard("Home");
    }

    private List<MenuItem> initializeMenu() {
        List<MenuItem> items = new ArrayList<>();
        // Main Courses
        items.add(new MenuItem("The \"Golden Ratio\" Filet Mignon", "Main", 180.00,
                "A prime cut of filet mignon, cooked to precise, uniform doneness. Served with crispy, multi-layered \"Pavé\" potato cubes, grilled asparagus, and a rich demi-glace reduction.",
                "filet_mignon.jpg"));
        items.add(new MenuItem("The Thermal Wagyu Block", "Main", 360.00,
                "An interactive luxury experience. Highly marbled A5 Wagyu slices, served raw for self-searing on a super-heated volcanic stone to your exact preference. Accompanied by a trio of distinct Asian dipping sauces.",
                "wagyu.png"));
        items.add(new MenuItem("\"Mosaic\" Duck Breast", "Main", 145.00,
                "Slow-cooked duck breast featuring crispy skin scored with a precise diamond grid pattern. Artfully sliced and arranged, served with perfectly spherical caramelized apples and concentrated orange gel dots.",
                "duck.png"));
        items.add(new MenuItem("Concentric Risotto", "Main", 120.00,
                "Creamy risotto infused with premium Italian saffron. The surface is precisely decorated with concentric rings of green pea and red pepper purées, centered with a grilled porcini mushroom.",
                "risotto.jpg"));

        // Appetizers
        items.add(new MenuItem("Geometric Tuna & Avocado Mosaic", "Appetizer", 75.00,
                "A precise, artistic construction of fresh tuna and avocado cubes, layered upon a crispy base and accented with tangy yuzu sauce.",
                "tuna.jpg"));
        items.add(new MenuItem("Seared Scallop Cylinders", "Appetizer", 95.00,
                "Large, pan-seared sea scallops with a caramelized crust, resting on identical cylindrical pedestals of smooth parsnip purée, topped with a single caviar pearl.",
                "scallops.png"));
        items.add(new MenuItem("Layered Garden Terrine", "Appetizer", 60.00,
                "An artistic slice showcasing precisely layered colorful vegetables, cooked via \"sous-vide\" technique to preserve texture and vibrant flavor. Served with a light herb emulsion.",
                "terrine.png"));

        // Desserts
        items.add(new MenuItem("The \"Pi\" (π) Chocolate Sphere", "Dessert", 48.00,
                "A stunning visual experience. A flawless chocolate sphere that dramatically melts under hot caramel sauce to reveal a luxurious mousse cake and a hidden surprise within.",
                "pi_sphere.png"));
        items.add(new MenuItem("Structural Lemon Tart", "Dessert", 36.00,
                "A sharp-edged rectangular lemon tart, topped with Italian meringue precisely piped into small, torched architectural pyramids. A perfect balance of tartness and sweetness.",
                "lemon_tart.png"));

        // Beverages
        items.add(new MenuItem("Density Gradient Mojito", "Drink", 12.00,
                "A refreshing mojito presented in distinct, clearly separated colorful layers based on liquid density principles, served in a tall glass beaker.",
                "mojito.png"));
        items.add(new MenuItem("Geometric Art Latte", "Drink", 17.00,
                "A rich caffe latte featuring milk foam adorned with precise, complex geometric patterns and shapes instead of traditional latte art.",
                "latte.png"));
        items.add(new MenuItem("Color-Changing \"Chemical\" Tea", "Drink", 20.00,
                "A mesmerizing chemical experience. Natural blue butterfly pea flower tea that instantly transforms into vibrant purple upon adding fresh lemon juice.",
                "tea.png"));

        return items;
    }

    public static void main(String[] args) {
        // Set Look and Feel to System default for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }

        SwingUtilities.invokeLater(() -> {
            new RestaurantSystem().setVisible(true);
        });
    }
}
