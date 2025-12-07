import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;


public class AgricultureDatabaseSystem2 extends JFrame {

    private JTextField farmerNameField, contactInfoField, userNameField;
    private JPasswordField farmerPasswordField, confirmFarmerPasswordField, userPasswordField, confirmUserPasswordField;
    private JButton registerFarmerButton, registerUserButton, farmerLoginButton, userLoginButton, logoutButton;
    private JPanel welcomePanel, farmerRegistrationPanel, userRegistrationPanel, farmerDashboardPanel, userDashboardPanel, farmerLoginPanel, userLoginPanel;

    // Database connection instance
    private Connection connection;
    private void updateProductDetails(int productId, String newPrice, String newStock) {
        try {
            String query = "UPDATE products SET price = ?, stock = ? WHERE product_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, newPrice);
            stmt.setString(2, newStock);
            stmt.setInt(3, productId); // Using setInt for productId
    
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Product updated successfully!");
            } else {
                System.out.println("No product found with ID: " + productId);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void forgotPasswordUsers() {
        String contactInfo = JOptionPane.showInputDialog(this, "Enter your contact information to reset password:");
        if (contactInfo != null && !contactInfo.trim().isEmpty()) {
            try {
                String query = "SELECT * FROM users WHERE contact_info = ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, contactInfo);
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    String newPassword = JOptionPane.showInputDialog(this, "Enter your new password:");
                    if (newPassword != null && !newPassword.trim().isEmpty()) {
                        String updateQuery = "UPDATE users SET password = ? WHERE contact_info = ?";
                        PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
                        updateStmt.setString(1, newPassword);
                        updateStmt.setString(2, contactInfo);
                        updateStmt.executeUpdate();
                        JOptionPane.showMessageDialog(this, "Password reset successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Please enter a valid new password.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Contact information not found.");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error resetting password: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please enter valid contact information.");
        }
    }
    
    private void forgotPasswordFarmer() {
        String contactInfo = JOptionPane.showInputDialog(this, "Enter your contact information (phone number or email) to reset password:");
        
        if (contactInfo != null && !contactInfo.trim().isEmpty()) {
            try {
                // Check if the contact information exists in the farmers table
                String query = "SELECT * FROM farmers WHERE contact_info = ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setString(1, contactInfo);
                
                ResultSet rs = stmt.executeQuery();
    
                if (rs.next()) {
                    // Contact info found, ask the user to enter a new password
                    String newPassword = JOptionPane.showInputDialog(this, "Enter your new password:");
                    
                    // Validate the new password (e.g., minimum length, special characters, etc.)
                    if (newPassword != null && !newPassword.trim().isEmpty()) {
                        String updateQuery = "UPDATE farmers SET password = ? WHERE contact_info = ?";
                        PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
                        updateStmt.setString(1, newPassword);
                        updateStmt.setString(2, contactInfo);
                        
                        updateStmt.executeUpdate();
    
                        // Notify the user that the password has been reset
                        JOptionPane.showMessageDialog(this, "Password reset successfully! You can now log in with your new password.");
                    } else {
                        // User did not enter a valid password
                        JOptionPane.showMessageDialog(this, "Please enter a valid password.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    // Contact info not found
                    JOptionPane.showMessageDialog(this, "Contact information not found", "Error", JOptionPane.ERROR_MESSAGE);
                }
    
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error resetting password: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Contact info was not provided
            JOptionPane.showMessageDialog(this, "Please enter valid contact information.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    private void addProductToDatabase(String name, String category, String price, String stock) {
        try {
            String query = "INSERT INTO products (product_name, category, price, stock) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, name);
            stmt.setString(2, category);
            stmt.setString(3, price);
            stmt.setString(4, stock);
            stmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    

    public AgricultureDatabaseSystem2() {
        setTitle("Agriculture Management System");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize database connection
        initializeConnection();

        // Create panels
        welcomePanel = createWelcomePanel();
        farmerRegistrationPanel = createFarmerRegistrationPanel();
        userRegistrationPanel = createUserRegistrationPanel();
        farmerDashboardPanel = createFarmerDashboardPanel();
        userDashboardPanel = createUserDashboardPanel();
        farmerLoginPanel = createFarmerLoginPanel(); // New farmer login panel
        userLoginPanel = createUserLoginPanel();     // New user login panel

        // Show the welcome panel
        setContentPane(welcomePanel);
    }

    private void initializeConnection() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/agriculturedb2", "root", "root");
            System.out.println("Database connection established.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Modified Welcome Panel to include login buttons
    private JPanel createWelcomePanel() {
        JPanel panel = createPanelWithBackground("c:/Users/sg/Desktop/mark3/wp1.jpg");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel welcomeLabel = new JLabel("Welcome to Agriculture Management System");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.GREEN);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);

        JButton farmerRegButton = new JButton("Register as Farmer");
        farmerRegButton.addActionListener(e -> {
            setContentPane(farmerRegistrationPanel);
            revalidate();
            repaint();
        });
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(farmerRegButton, gbc);

        JButton userRegButton = new JButton("Register as User");
        userRegButton.addActionListener(e -> {
            setContentPane(userRegistrationPanel);
            revalidate();
            repaint();
        });
        gbc.gridx = 1;
        panel.add(userRegButton, gbc);

        // New Login buttons
        JButton farmerLoginButton = new JButton("Login as Farmer");
        farmerLoginButton.addActionListener(e -> {
            setContentPane(farmerLoginPanel);
            revalidate();
            repaint();
        });
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(farmerLoginButton, gbc);

        JButton userLoginButton = new JButton("Login as User");
        userLoginButton.addActionListener(e -> {
            setContentPane(userLoginPanel);
            revalidate();
            repaint();
        });
        gbc.gridx = 1;
        panel.add(userLoginButton, gbc);

        return panel;
    }

    private JPanel createFarmerRegistrationPanel() {
        JPanel panel = createPanelWithBackground("c:/Users/sg/Desktop/mark3/fd.jpg");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
    
        JLabel farmerNameLabel = new JLabel("Farmer Name:");
        farmerNameLabel.setForeground(Color.white);
        farmerNameField = new JTextField(20);
        JLabel contactInfoLabel = new JLabel("Contact Info:");
        contactInfoLabel.setForeground(Color.white);
        contactInfoField = new JTextField(20);
        JLabel farmerPasswordLabel = new JLabel("Password:");
        farmerPasswordLabel.setForeground(Color.white);
        farmerPasswordField = new JPasswordField(20);
        JLabel confirmFarmerPasswordLabel = new JLabel("Confirm Password:");
        confirmFarmerPasswordLabel.setForeground(Color.white);
        confirmFarmerPasswordField = new JPasswordField(20);
        
        registerFarmerButton = new JButton("Register Farmer");
        registerFarmerButton.addActionListener(e -> registerFarmer());
    
        // Add components to the panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(farmerNameLabel, gbc);
        gbc.gridx = 1;
        panel.add(farmerNameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(contactInfoLabel, gbc);
        gbc.gridx = 1;
        panel.add(contactInfoField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(farmerPasswordLabel, gbc);
        gbc.gridx = 1;
        panel.add(farmerPasswordField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(confirmFarmerPasswordLabel, gbc);
        gbc.gridx = 1;
        panel.add(confirmFarmerPasswordField, gbc);
        
        gbc.gridy = 4;  // Place the Register Farmer button on row 4
        panel.add(registerFarmerButton, gbc);
        
        // Create and add the Back button
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            setContentPane(welcomePanel);  // Switch to the welcome panel
            revalidate();
            repaint();
        });
    
        // Add the back button to a new row
        gbc.gridy = 5;  // Place the Back button on row 5
        panel.add(backButton, gbc);
    
        return panel;
    }
    
  
    
  // Farmer login logic
private void loginFarmer(String farmerName, String password) {
    try {
        String query = "SELECT * FROM farmers WHERE farmer_name = ? AND password = ?";
        PreparedStatement stmt = connection.prepareStatement(query);
        stmt.setString(1, farmerName);
        stmt.setString(2, password);

        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            // Farmer exists and the password is correct
            JOptionPane.showMessageDialog(this, "Login successful! Welcome, " + farmerName);
            // Switch to farmer dashboard
            setContentPane(farmerDashboardPanel);
            revalidate();
            repaint();
        } else {
            // Invalid credentials
            JOptionPane.showMessageDialog(this, "Invalid farmer name or password", "Error", JOptionPane.ERROR_MESSAGE);
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error logging in: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

// Method to set up the login interface
private void setupFarmerLoginPanel() {
    // Create your login components (e.g., text fields for farmerName and password)
    JTextField farmerNameField = new JTextField(20);
    JPasswordField passwordField = new JPasswordField(20);

    // Create the login button
    JButton loginButton = new JButton("Login");
    loginButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            String farmerName = farmerNameField.getText();
            String password = new String(passwordField.getPassword());
            loginFarmer(farmerName, password);
        }
    });

    // Create the "Forgot Password?" button
    JButton forgotPasswordButton = new JButton("Forgot Password?");
    forgotPasswordButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            forgotPasswordFarmer(); // Call the method to reset password
        }
    });

    // Add components to your panel
    JPanel loginPanel = new JPanel();
    loginPanel.add(new JLabel("Farmer Name:"));
    loginPanel.add(farmerNameField);
    loginPanel.add(new JLabel("Password:"));
    loginPanel.add(passwordField);
    loginPanel.add(loginButton);
    loginPanel.add(forgotPasswordButton); // Add the button to the panel

    // Set up your main frame or container
    setContentPane(loginPanel);
    revalidate();
    repaint();
}


// User login logic
private void loginUser(String userName, String password) {
    try {
        String query = "SELECT * FROM users WHERE user_name = ? AND password = ?";
        PreparedStatement stmt = connection.prepareStatement(query);
        stmt.setString(1, userName);
        stmt.setString(2, password);

        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            // User exists and the password is correct
            JOptionPane.showMessageDialog(this, "Login successful! Welcome, " + userName);
            // Switch to user dashboard
            setContentPane(userDashboardPanel);
            revalidate();
            repaint();
        } else {
            // Invalid credentials
            JOptionPane.showMessageDialog(this, "Invalid user name or password", "Error", JOptionPane.ERROR_MESSAGE);
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error logging in: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private JPanel createUserRegistrationPanel() {
        JPanel panel = createPanelWithBackground("c:/Users/sg/Desktop/mark3/fd.jpg");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel userNameLabel = new JLabel("User Name:");
        userNameLabel.setForeground(Color.white);
        userNameField = new JTextField(20);
        JLabel userPasswordLabel = new JLabel("Password:");
        userPasswordLabel.setForeground(Color.white);
        userPasswordField = new JPasswordField(20);
        JLabel confirmUserPasswordLabel = new JLabel("Confirm Password:");
        confirmUserPasswordLabel.setForeground(Color.white);
        confirmUserPasswordField = new JPasswordField(20);

        registerUserButton = new JButton("Register User");
        registerUserButton.addActionListener(e -> registerUser());

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(userNameLabel, gbc);
        gbc.gridx = 1;
        panel.add(userNameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(userPasswordLabel, gbc);
        gbc.gridx = 1;
        panel.add(userPasswordField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(confirmUserPasswordLabel, gbc);
        gbc.gridx = 1;
        panel.add(confirmUserPasswordField, gbc);
        gbc.gridy = 3;
        panel.add(registerUserButton, gbc);
        JButton backButton = new JButton("Back");
    backButton.addActionListener(e -> {
        setContentPane(welcomePanel);  // Switch to the welcome panel
        revalidate();
        repaint();
    });

    // Add the back button to the panel layout
    gbc.gridy = 4;
    panel.add(backButton, gbc);
    return panel;
    }
    private JPanel createForgotPasswordPanel() {
        // Create components for the forgot password panel
        JTextField contactField = new JTextField(20); // Field for contact info (e.g., phone number)
        JPasswordField newPasswordField = new JPasswordField(20); // New password field
        JPasswordField confirmPasswordField = new JPasswordField(20); // Confirm password field
        JButton resetButton = new JButton("Reset Password");
        JButton backButton = new JButton("Back"); // Create the Back button
        JLabel messageLabel = new JLabel(); // For displaying messages to the user
    
        // Action listener for the reset button
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String contactInfo = contactField.getText();
                String newPassword = new String(newPasswordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());
    
                handlePasswordReset(contactInfo, newPassword, confirmPassword); // Call the method to handle the password reset
            }
        });
    
        // Action listener for the back button
        backButton.addActionListener(e -> {
            setContentPane(farmerLoginPanel); // Assuming 'farmerLoginPanel' is your farmer login panel
            revalidate();
            repaint();
        });
    
        // Add components to your panel
        JPanel forgotPasswordPanel = new JPanel();
        forgotPasswordPanel.setLayout(new GridLayout(0, 2)); // Set a grid layout for better alignment
        forgotPasswordPanel.add(new JLabel("Enter your contact info:"));
        forgotPasswordPanel.add(contactField);
        forgotPasswordPanel.add(new JLabel("New Password:"));
        forgotPasswordPanel.add(newPasswordField);
        forgotPasswordPanel.add(new JLabel("Confirm Password:"));
        forgotPasswordPanel.add(confirmPasswordField);
        forgotPasswordPanel.add(resetButton);
        forgotPasswordPanel.add(backButton); // Add the Back button
        forgotPasswordPanel.add(messageLabel); // Add message label for feedback
    
        return forgotPasswordPanel; // Return the created panel
    }
    
    
    // Example method to handle password reset
    private void handlePasswordReset(String contactInfo, String newPassword, String confirmPassword) {
        // Implement your logic for resetting the password using the contact info
        if (contactInfo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your contact information.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    
        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a new password and confirm it.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    
        // Implement the logic to verify contact information
        boolean contactExists = true; // Replace this with actual check against your database
    
        if (contactExists) {
            // Here you would typically update the password in your database
            // For example, hash the password and store it
    
            JOptionPane.showMessageDialog(this, "Your password has been successfully reset.", "Success", JOptionPane.INFORMATION_MESSAGE);
            // Optionally, redirect to login or main page
        } else {
            JOptionPane.showMessageDialog(this, "Contact information not found. Please check and try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Method to set up the panel
    private void setupForgotPasswordPanel() {
        JPanel forgotPasswordPanel = createForgotPasswordPanel();
        setContentPane(forgotPasswordPanel);
        revalidate();
        repaint();
    }
    
   
    private JPanel createFarmerLoginPanel() {
    JPanel panel = createPanelWithBackground("c:/Users/sg/Desktop/mark3/fd.jpg");
    panel.setLayout(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);

    JLabel farmerNameLabel = new JLabel("Farmer Name:");
    farmerNameLabel.setForeground(Color.white);
    JTextField farmerNameField = new JTextField(20);
    JLabel farmerPasswordLabel = new JLabel("Password:");
    farmerPasswordLabel.setForeground(Color.white);
    JPasswordField farmerPasswordField = new JPasswordField(20);

    JButton farmerLoginButton = new JButton("Login");
    farmerLoginButton.addActionListener(e -> loginFarmer(farmerNameField.getText(), new String(farmerPasswordField.getPassword())));

    // "Forgot Password?" button
    JButton forgotPasswordButton = new JButton("Forgot Password?");
    forgotPasswordButton.addActionListener(e -> setupForgotPasswordPanel()); // Redirect to forgot password panel

    // "Back" button to redirect to the welcome page
    JButton backButton = new JButton("Back");
    backButton.addActionListener(e -> {
        setContentPane(welcomePanel); // Assuming welcomePanel is the panel for the welcome page
        revalidate();
        repaint();
    });

    gbc.gridx = 0;
    gbc.gridy = 0;
    panel.add(farmerNameLabel, gbc);
    gbc.gridx = 1;
    panel.add(farmerNameField, gbc);
    gbc.gridx = 0;
    gbc.gridy = 1;
    panel.add(farmerPasswordLabel, gbc);
    gbc.gridx = 1;
    panel.add(farmerPasswordField, gbc);
    gbc.gridy = 2;
    panel.add(farmerLoginButton, gbc);
    gbc.gridy = 3;
    panel.add(forgotPasswordButton, gbc); // Add the "Forgot Password?" button
    gbc.gridy = 4;
    panel.add(backButton, gbc); // Add the "Back" button

    return panel;
}


    private JPanel createFarmerDashboardPanel() {
        JPanel panel = createPanelWithBackground("farmer_dashboard_bg.jpg");
        panel.setLayout(new BorderLayout());
    
        JLabel dashboardLabel = new JLabel("Farmer Dashboard", SwingConstants.CENTER);
        dashboardLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(dashboardLabel, BorderLayout.NORTH);
    
        // Create a tabbed pane for different sections of the dashboard
        JTabbedPane tabbedPane = new JTabbedPane();
    
        // Manage Products Section
        JPanel manageProductsPanel = new JPanel();
        manageProductsPanel.setLayout(new BorderLayout());
        JLabel manageProductsLabel = new JLabel("Manage Products", SwingConstants.CENTER);
        manageProductsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        manageProductsPanel.add(manageProductsLabel, BorderLayout.NORTH);
    
        // Create the product table and populate it with data from the database
        JTable productTable = new JTable();
        refreshProductTable(productTable); // Populate with initial data
        JScrollPane productScrollPane = new JScrollPane(productTable);
        manageProductsPanel.add(productScrollPane, BorderLayout.CENTER);
    
        // Add Update Product Button and logic
        JButton updateProductButton = new JButton("Update Product");
        updateProductButton.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow != -1) {
                int productId = (int) productTable.getValueAt(selectedRow, 0);
                String productName = (String) productTable.getValueAt(selectedRow, 1);
                String newPrice = JOptionPane.showInputDialog(this, "Enter new price for " + productName);
                String newStock = JOptionPane.showInputDialog(this, "Enter new stock for " + productName);
                if (newPrice != null && newStock != null) {
                    updateProductDetails(productId, newPrice, newStock);  // Update the product in the database
                    refreshProductTable(productTable); // Refresh the table to show updated data
                    JOptionPane.showMessageDialog(this, "Product updated successfully!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a product to update.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        manageProductsPanel.add(updateProductButton, BorderLayout.SOUTH);
    
        // Add Product Section
        JPanel addProductPanel = new JPanel();
        addProductPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
    
        JLabel productNameLabel = new JLabel("Product Name:");
        JTextField productNameField = new JTextField(20);
        JLabel productCategoryLabel = new JLabel("Category:");
        JTextField productCategoryField = new JTextField(20);
        JLabel productPriceLabel = new JLabel("Price:");
        JTextField productPriceField = new JTextField(20);
        JLabel productStockLabel = new JLabel("Stock:");
        JTextField productStockField = new JTextField(20);
    
        JButton addProductButton = new JButton("Add Product");
        addProductButton.addActionListener(e -> {
            String productName = productNameField.getText();
            String productCategory = productCategoryField.getText();
            String productPrice = productPriceField.getText();
            String productStock = productStockField.getText();
    
            // Logic for adding a new product
            addProductToDatabase(productName, productCategory, productPrice, productStock);
            refreshProductTable(productTable); // Refresh the table to include the new product
            JOptionPane.showMessageDialog(this, "Product added successfully!");
        });
    
        gbc.gridx = 0;
        gbc.gridy = 0;
        addProductPanel.add(productNameLabel, gbc);
        gbc.gridx = 1;
        addProductPanel.add(productNameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        addProductPanel.add(productCategoryLabel, gbc);
        gbc.gridx = 1;
        addProductPanel.add(productCategoryField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        addProductPanel.add(productPriceLabel, gbc);
        gbc.gridx = 1;
        addProductPanel.add(productPriceField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        addProductPanel.add(productStockLabel, gbc);
        gbc.gridx = 1;
        addProductPanel.add(productStockField, gbc);
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        addProductPanel.add(addProductButton, gbc);
    
        // Add the add product panel to the tabbed pane
        tabbedPane.addTab("Manage Products", manageProductsPanel);
        tabbedPane.addTab("Add Product", addProductPanel);
    
        // View Purchase List Section (Optional)
        JPanel purchaseListPanel = new JPanel();
        purchaseListPanel.setLayout(new BorderLayout());
        JLabel purchaseListLabel = new JLabel("Purchase List", SwingConstants.CENTER);
        purchaseListLabel.setFont(new Font("Arial", Font.BOLD, 18));
        purchaseListPanel.add(purchaseListLabel, BorderLayout.NORTH);
    
        // Assuming you have a JTable for displaying the purchase list (Add this only if needed)
        JTable purchaseTable = new JTable();
        // Uncomment if you have data to show:
        // refreshPurchaseTable(purchaseTable); 
        JScrollPane purchaseScrollPane = new JScrollPane(purchaseTable);
        purchaseListPanel.add(purchaseScrollPane, BorderLayout.CENTER);
    
        // Add the purchase list panel to the tabbed pane (Only if needed)
        // tabbedPane.addTab("Purchase List", purchaseListPanel);
    
        // Add the tabbed pane to the dashboard panel
        panel.add(tabbedPane, BorderLayout.CENTER);
    
        // Logout button at the bottom
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            setContentPane(welcomePanel);
            revalidate();
            repaint();
        });
        panel.add(logoutButton, BorderLayout.SOUTH);
    
        return panel;
    }
    
    // Method to refresh the product table with data from the database
    private void refreshProductTable(JTable productTable) {
        try {
            String query = "SELECT product_id, product_name, category, price, stock FROM products";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            productTable.setModel(buildTableModel(rs)); // Method to convert ResultSet to TableModel
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching product data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Utility method to convert ResultSet to TableModel
    private TableModel buildTableModel(ResultSet rs) {
        DefaultTableModel model = new DefaultTableModel();
        try {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
    
            // Add column names
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i));
            }
    
            // Add rows
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error building table model: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return model;
    }
    private JPanel createUserLoginPanel() {
        JPanel panel = createPanelWithBackground("c:/Users/sg/Desktop/mark3/fd.jpg");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
    
        JLabel userNameLabel = new JLabel("User Name:");
        userNameLabel.setForeground(Color.white);
        JTextField userNameField = new JTextField(20);
        JLabel userPasswordLabel = new JLabel("Password:");
        userPasswordLabel.setForeground(Color.white);
        JPasswordField userPasswordField = new JPasswordField(20);
    
        JButton userLoginButton = new JButton("Login");
        userLoginButton.addActionListener(e -> loginUser(userNameField.getText(), new String(userPasswordField.getPassword())));
    
        // Create the "Forgot Password?" button
        JButton forgotPasswordButton = new JButton("Forgot Password?");
        forgotPasswordButton.addActionListener(e -> setupForgotPasswordPanel()); // Redirect to forgot password panel
    
        // Create the Back button
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            setContentPane(welcomePanel); // Assuming 'welcomePanel' is your welcome page
            revalidate();
            repaint();
        });
    
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(userNameLabel, gbc);
        gbc.gridx = 1;
        panel.add(userNameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(userPasswordLabel, gbc);
        gbc.gridx = 1;
        panel.add(userPasswordField, gbc);
        gbc.gridy = 2;
        panel.add(userLoginButton, gbc);
        gbc.gridy = 3;
        panel.add(forgotPasswordButton, gbc); // Add the Forgot Password button
        gbc.gridy = 4; // Adjusted position for the Back button
        panel.add(backButton, gbc); // Add the Back button
    
        return panel;
    }
    private void refreshCartTable(JTable cartTable) {
        try {
            int userId = getCurrentUserId(); // Replace with your logic to get the current user ID
            String query = "SELECT product_name, quantity, price FROM cart WHERE user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            cartTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching cart data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
// Declare cartTable as an instance variable
// Declare cartTable as an instance variable
// Declare necessary components as instance variables
private JTable cartTable; // For cart items
private JLabel totalAmountLabel; // To show the total amount

public JPanel createUserDashboardPanel() {
    JPanel panel = createPanelWithBackground("user_dashboard_bg.jpg");
    panel.setLayout(new BorderLayout());

    JLabel dashboardLabel = new JLabel("User Dashboard", SwingConstants.CENTER);
    dashboardLabel.setFont(new Font("Arial", Font.BOLD, 24));
    panel.add(dashboardLabel, BorderLayout.NORTH);

    JTabbedPane tabbedPane = new JTabbedPane();

    // Products Section
    JPanel productsPanel = new JPanel();
    productsPanel.setLayout(new BorderLayout());
    JLabel productsLabel = new JLabel("Available Products", SwingConstants.CENTER);
    productsLabel.setFont(new Font("Arial", Font.BOLD, 18));
    productsPanel.add(productsLabel, BorderLayout.NORTH);

    JTable productsTable = new JTable();
    refreshProductsTable(productsTable); // Populate table with product data
    JScrollPane scrollPane = new JScrollPane(productsTable);
    productsPanel.add(scrollPane, BorderLayout.CENTER);

    JButton addToCartButton = new JButton("Add to Cart");
    addToCartButton.addActionListener(e -> {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow != -1) {
            int productId = (int) productsTable.getValueAt(selectedRow, 0);
            String productName = (String) productsTable.getValueAt(selectedRow, 1);
            int quantity = Integer.parseInt(JOptionPane.showInputDialog(null, "Enter quantity for " + productName));
            addToCart(productId, productName, quantity);
            refreshCartTable(cartTable);
            calculateTotalAmount(); // Calculate total after adding to cart
            JOptionPane.showMessageDialog(null, productName + " added to cart!");
        } else {
            JOptionPane.showMessageDialog(null, "Please select a product to add to cart.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    });
    productsPanel.add(addToCartButton, BorderLayout.SOUTH);
    tabbedPane.addTab("Products", productsPanel);

    // Cart Section
    JPanel cartPanel = new JPanel();
    cartPanel.setLayout(new BorderLayout());
    JLabel cartLabel = new JLabel("My Cart", SwingConstants.CENTER);
    cartLabel.setFont(new Font("Arial", Font.BOLD, 18));
    cartPanel.add(cartLabel, BorderLayout.NORTH);

    cartTable = new JTable();
    refreshCartTable(cartTable); // Populate cart table
    JScrollPane cartScrollPane = new JScrollPane(cartTable);
    cartPanel.add(cartScrollPane, BorderLayout.CENTER);

    // Total amount label
    totalAmountLabel = new JLabel("Total Amount: $0.00", SwingConstants.RIGHT);
    totalAmountLabel.setFont(new Font("Arial", Font.BOLD, 16));
    cartPanel.add(totalAmountLabel, BorderLayout.SOUTH);

    // Payment method options
    JLabel paymentLabel = new JLabel("Select Payment Method:", SwingConstants.CENTER);
    String[] paymentMethods = {"Credit Card", "Debit Card", "PayPal", "Cash on Delivery"};
    JComboBox<String> paymentComboBox = new JComboBox<>(paymentMethods);

    JPanel paymentPanel = new JPanel(new FlowLayout());
    paymentPanel.add(paymentLabel);
    paymentPanel.add(paymentComboBox);
    cartPanel.add(paymentPanel, BorderLayout.NORTH);

    JButton purchaseButton = new JButton("Purchase");
    purchaseButton.addActionListener(e -> {
        String selectedPaymentMethod = (String) paymentComboBox.getSelectedItem();
        purchaseItems(selectedPaymentMethod);
        refreshCartTable(cartTable);
        calculateTotalAmount(); // Recalculate total after purchase
        JOptionPane.showMessageDialog(null, "Purchase successful with payment method: " + selectedPaymentMethod);
    });
    cartPanel.add(purchaseButton, BorderLayout.SOUTH);
    tabbedPane.addTab("My Cart", cartPanel);

    panel.add(tabbedPane, BorderLayout.CENTER);

    JButton logoutButton = new JButton("Logout");
    logoutButton.addActionListener(e -> {
        setContentPane(welcomePanel);
        revalidate();
        repaint();
    });
    panel.add(logoutButton, BorderLayout.SOUTH);

    return panel;
}

// Method to calculate the total amount of items in the cart
private double calculateTotalAmount() {
    double totalAmount = 0.0;

    for (int row = 0; row < cartTable.getRowCount(); row++) {
        try {
            // Ensure you're accessing the correct columns in the cartTable
            // Assuming column 1 is quantity and column 2 is price, adjust based on your actual table structure
            int quantity = Integer.parseInt(cartTable.getValueAt(row, 1).toString());
            double price = Double.parseDouble(cartTable.getValueAt(row, 2).toString());

            totalAmount += quantity * price;
        } catch (ArrayIndexOutOfBoundsException e) {
            JOptionPane.showMessageDialog(null, "Error calculating total: Column index out of bounds", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error calculating total: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    return totalAmount;
}


    
    // Refresh product table
    private void refreshProductsTable1(JTable productsTable) {
        try {
            String query = "SELECT product_id, product_name, category, price, stock FROM availableproducts";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            productsTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching product data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Refresh cart table
    
    
    // Add item to the cart
    private void addToCart(int productId, String productName, int quantity) {
        int userId = getCurrentUserId(); // Replace with your logic to get the current user ID
        try {
            // Fetch the price separately to avoid issues with nested queries
            String priceQuery = "SELECT price FROM products WHERE product_id = ?";
            PreparedStatement priceStmt = connection.prepareStatement(priceQuery);
            priceStmt.setInt(1, productId);
            ResultSet rs = priceStmt.executeQuery();
    
            if (rs.next()) {
                double price = rs.getDouble("price");
    
                // Now insert into the cart
                String query = "INSERT INTO cart (user_id, product_id, product_name, quantity, price) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setInt(1, userId);
                stmt.setInt(2, productId);
                stmt.setString(3, productName);
                stmt.setInt(4, quantity);
                stmt.setDouble(5, price);
                stmt.executeUpdate();
            } else {
                JOptionPane.showMessageDialog(this, "Product not found", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding to cart: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    // Purchase items from the cart
    private void purchaseItems(String paymentMethod) {
        int userId = getCurrentUserId(); // Replace with your logic to get the current user ID
        try {
            String query = "INSERT INTO orders (user_id, product_name, quantity, total_price) SELECT user_id, product_name, quantity, price * quantity FROM cart WHERE user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.executeUpdate();
    
            // Optionally clear the cart after purchase
            clearCart(userId);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error during purchase: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Clear the cart after purchase
    private void clearCart(int userId) {
        try {
            String query = """
                DELETE FROM cart 
                WHERE user_id = ? 
                  AND EXISTS (
                      SELECT 1 FROM users 
                      WHERE user_id = cart.user_id AND status = 'active'
                  )
                """;
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error clearing cart: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    // Utility method to convert ResultSet to TableModel
    private TableModel buildTableModel1Model(ResultSet rs) {
        DefaultTableModel model = new DefaultTableModel();
        try {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
    
            // Add column names
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i));
            }
    
            // Add rows
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error building table model: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return model;
    }
    
    
    // Refresh products table method
    private void refreshProductsTable(JTable productsTable) {
        try {
            String query = "SELECT product_id, product_name, category, price, stock FROM products";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            productsTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching product data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Add to cart method
    private void addToCart1(int productId, String productName, int quantity) {
        try {
            String query = "INSERT INTO cart (user_id, product_id, quantity) " +
            "VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";

            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, getCurrentUserId()); // Assume this method retrieves the logged-in user's ID
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity);
            stmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding to cart: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Refresh cart table method
    private void refreshCartTable1(JTable cartTable) {
        try {
            String query = "SELECT p.product_name, c.quantity, p.price FROM cart c JOIN products p ON c.product_id = p.product_id WHERE c.user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, getCurrentUserId());
            ResultSet rs = stmt.executeQuery();
            cartTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching cart data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Purchase items method
    private void purchaseItems1() {
        try {
            String query = "INSERT INTO purchases (user_id, product_id, quantity) SELECT user_id, product_id, quantity FROM cart WHERE user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, getCurrentUserId());
            stmt.executeUpdate();
    
            // Optionally clear the cart after purchase
            clearCart();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error purchasing items: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Clear cart method
    private void clearCart() {
        try {
            String query = "DELETE FROM cart WHERE user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, getCurrentUserId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error clearing cart: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshPurchaseHistoryTable(JTable historyTable) {
        try {
            String query = "SELECT order_id, order_date, total_price FROM user_purchase_history WHERE user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, getCurrentUserId());
            ResultSet rs = stmt.executeQuery();
            historyTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching purchase history: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    // Utility method to convert ResultSet to TableModel
    private TableModel buildTableModel1(ResultSet rs) {
        DefaultTableModel model = new DefaultTableModel();
        try {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
    
            // Add column names
            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i));
            }
    
            // Add rows
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error building table model: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return model;
    }
    
    // Method to get the current user's ID
    private int getCurrentUserId() {
        // Logic to retrieve the logged-in user's ID (e.g., from a session or user management system)
        return 1; // Placeholder for actual user ID retrieval
    }
    
    // Farmer registration logic
    private void registerFarmer() {
        String farmerName = farmerNameField.getText();
        String contactInfo = contactInfoField.getText();
        String password = new String(farmerPasswordField.getPassword());
        String confirmPassword = new String(confirmFarmerPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String query = "INSERT INTO farmers (farmer_name, contact_info, password) VALUES (?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, farmerName);
            stmt.setString(2, contactInfo);
            stmt.setString(3, password);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Farmer registered successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error registering farmer: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // User registration logic
    private void registerUser() {
        String userName = userNameField.getText();
        String password = new String(userPasswordField.getPassword());
        String confirmPassword = new String(confirmUserPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String query = "INSERT INTO users (user_name, password) VALUES (?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, userName);
            stmt.setString(2, password);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "User registered successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error registering user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method to create a panel with a background image
    private JPanel createPanelWithBackground(String imagePath) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon icon = new ImageIcon(imagePath);
                
                if (icon.getImageLoadStatus() != MediaTracker.COMPLETE) {
                    System.err.println("Image not loaded: " + imagePath);
                } else {
                    Image image = icon.getImage();
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        return panel;
    }
    

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AgricultureDatabaseSystem2 system = new AgricultureDatabaseSystem2();
            system.setVisible(true);
        });
    }
}