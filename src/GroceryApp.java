import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List; 

class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/grocerydb";
    private static final String USER = "root";
    private static final String PASSWORD = "moneca@2005"; 

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}

class PasswordUtil {
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash)
                hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

class LoginPage extends JFrame implements ActionListener {
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginPage() {
        setTitle("Login - Grocery App");
        setSize(350, 200);
        setLayout(new GridLayout(3, 2, 10, 10));
        setLocationRelativeTo(null);

        add(new JLabel("Username:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(this);
        add(btnLogin);

        JButton btnSignUp = new JButton("Sign Up");
        btnSignUp.addActionListener(e -> {
            new SignUpPage();
            dispose();
        });
        add(btnSignUp);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        String hashed = PasswordUtil.hashPassword(password);

        try (Connection conn = Database.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            stmt.setString(1, username);
            stmt.setString(2, hashed);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                new FoodMenuPage(userId);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}

class SignUpPage extends JFrame implements ActionListener {
    private JTextField txtUsername, txtEmail;
    private JPasswordField txtPassword;

    public SignUpPage() {
        setTitle("Sign Up - Grocery App");
        setSize(350, 250);
        setLayout(new GridLayout(4, 2, 10, 10));
        setLocationRelativeTo(null);

        add(new JLabel("Username:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel("Email:"));
        txtEmail = new JTextField();
        add(txtEmail);

        add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        JButton btnRegister = new JButton("Register");
        btnRegister.addActionListener(this);
        add(btnRegister);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String username = txtUsername.getText();
        String email = txtEmail.getText();
        String password = new String(txtPassword.getPassword());
        String hashed = PasswordUtil.hashPassword(password);

        try (Connection conn = Database.getConnection()) {
            PreparedStatement check = conn.prepareStatement("SELECT * FROM users WHERE username=? OR email=?");
            check.setString(1, username);
            check.setString(2, email);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username or Email already exists!");
            } else {
                PreparedStatement insert = conn.prepareStatement("INSERT INTO users(username, email, password) VALUES (?, ?, ?)");
                insert.setString(1, username);
                insert.setString(2, email);
                insert.setString(3, hashed);
                insert.executeUpdate();
                JOptionPane.showMessageDialog(this, "Sign up successful! Please login.");
                new LoginPage();
                dispose();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}

class CartItem {
    int foodId;
    String foodName;
    int quantity;
    double price;

    CartItem(int foodId, String foodName, int quantity, double price) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.price = price;
    }

    double getTotalPrice() {
        return quantity * price;
    }
}

class FoodMenuPage extends JFrame {
    private JTable table;
    private List<CartItem> cart = new ArrayList<>();
    private int userId;

    public FoodMenuPage(int userId) {
        this.userId = userId;
        setTitle("Menu - Grocery App");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Category", "Name", "Price"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();

        JButton btnAdd = new JButton("Add to Cart");
        btnAdd.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) model.getValueAt(row, 0);
                String name = model.getValueAt(row, 2).toString();
                double price = (double) model.getValueAt(row, 3);
                String qtyStr = JOptionPane.showInputDialog("Enter quantity:");
                try {
                    int qty = Integer.parseInt(qtyStr);
                    cart.add(new CartItem(id, name, qty, price));
                    JOptionPane.showMessageDialog(this, "Added to cart!");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity!");
                }
            }
        });

        JButton btnCheckout = new JButton("Place Order");
        btnCheckout.addActionListener(e -> showCartSummary());

        JButton btnHistory = new JButton("Order History");
        btnHistory.addActionListener(e -> new OrderHistoryPage(userId));

        bottom.add(btnAdd);
        bottom.add(btnCheckout);
        bottom.add(btnHistory);

        add(bottom, BorderLayout.SOUTH);
        loadMenu(model);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void loadMenu(DefaultTableModel model) {
        try (Connection conn = Database.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM menu");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("category"),
                        rs.getString("food_name"),
                        rs.getDouble("price")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void showCartSummary() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        DefaultTableModel summary = new DefaultTableModel(new String[]{"Food", "Qty", "Unit Price", "Total"}, 0);
        double total = 0;

        for (CartItem item : cart) {
            double itemTotal = item.getTotalPrice();
            total += itemTotal;
            summary.addRow(new Object[]{
                    item.foodName,
                    item.quantity,
                    String.format("₹%.2f", item.price),
                    String.format("₹%.2f", itemTotal)
            });
        }

        JTable summaryTable = new JTable(summary);
        JScrollPane scroll = new JScrollPane(summaryTable);
        summaryTable.setEnabled(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        JLabel totalLabel = new JLabel("Total: ₹" + String.format("%.2f", total) + " | Payment Mode: Cash on Delivery");
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(totalLabel, BorderLayout.SOUTH);

        int confirm = JOptionPane.showConfirmDialog(this, panel, "Checkout Summary",
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            placeOrder();
        }
    }

    private void placeOrder() {
        try (Connection conn = Database.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO orders (user_id, food_name, quantity, total_price) VALUES (?, ?, ?, ?)");
            for (CartItem item : cart) {
                stmt.setInt(1, userId);
                stmt.setString(2, item.foodName);
                stmt.setInt(3, item.quantity);
                stmt.setDouble(4, item.getTotalPrice());
                stmt.executeUpdate();
            }
            cart.clear();
            JOptionPane.showMessageDialog(this, "Order placed! Cash on Delivery.");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}

class OrderHistoryPage extends JFrame {
    public OrderHistoryPage(int userId) {
        setTitle("Order History");
        setSize(600, 350);
        setLocationRelativeTo(null);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Food", "Qty", "Total", "Date & Time"}, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table));

        try (Connection conn = Database.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT food_name, quantity, total_price, order_time FROM orders WHERE user_id = ? ORDER BY order_time DESC"
            );
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("food_name"),
                        rs.getInt("quantity"),
                        "₹" + String.format("%.2f", rs.getDouble("total_price")),
                        rs.getTimestamp("order_time").toString()
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        setVisible(true);
    }
}


public class GroceryApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
