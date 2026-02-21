import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class OnlineTaxationSystem {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(OnlineTaxationSystem::showTaxationSystem);
    }

    static void showTaxationSystem() {
        JFrame frame = new JFrame("Online Taxation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        ImageIcon bgIcon = new ImageIcon("C:\\Users\\Jatin\\IdeaProjects\\newProject\\src\\photos/img.png");
        Image backgroundImage = bgIcon.getImage();

        JPanel cardPanel = new JPanel(new CardLayout());

        // -------------- LOGIN PANEL ------------------
        JPanel loginPanel = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        };

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int centerX = screenSize.width / 2;
        int centerY = 200;

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(centerX - 150, centerY, 100, 30);
        JTextField userField = new JTextField();
        userField.setBounds(centerX - 40, centerY, 200, 30);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(centerX - 150, centerY + 50, 100, 30);
        JPasswordField passField = new JPasswordField();
        passField.setBounds(centerX - 40, centerY + 50, 200, 30);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(centerX - 40, centerY + 100, 200, 30);

        JLabel loginMsg = new JLabel("", SwingConstants.CENTER);
        loginMsg.setForeground(Color.RED);
        loginMsg.setBounds(centerX - 150, centerY + 140, 300, 30);

        loginPanel.add(userLabel);
        loginPanel.add(userField);
        loginPanel.add(passLabel);
        loginPanel.add(passField);
        loginPanel.add(loginBtn);
        loginPanel.add(loginMsg);

        // -------------- TAXATION PANEL ------------------
        JPanel taxPanel = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        };

        int startY = 150;
        int labelWidth = 100;
        int fieldWidth = 300;
        int height = 30;

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBounds(centerX - 200, startY, labelWidth, height);
        JTextField nameField = new JTextField();
        nameField.setBounds(centerX - 100, startY, fieldWidth, height);

        JLabel panLabel = new JLabel("PAN:");
        panLabel.setForeground(Color.WHITE);
        panLabel.setBounds(centerX - 200, startY + 50, labelWidth, height);
        JTextField panField = new JTextField();
        panField.setBounds(centerX - 100, startY + 50, fieldWidth, height);

        JLabel incomeLabel = new JLabel("Income:");
        incomeLabel.setForeground(Color.WHITE);
        incomeLabel.setBounds(centerX - 200, startY + 100, labelWidth, height);
        JTextField incomeField = new JTextField();
        incomeField.setBounds(centerX - 100, startY + 100, fieldWidth, height);

        JButton calcBtn = new JButton("Calculate & Save");
        calcBtn.setBounds(centerX - 75, startY + 160, 150, height);

        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBounds(centerX - 250, startY + 210, 500, 300);

        taxPanel.add(nameLabel);
        taxPanel.add(nameField);
        taxPanel.add(panLabel);
        taxPanel.add(panField);
        taxPanel.add(incomeLabel);
        taxPanel.add(incomeField);
        taxPanel.add(calcBtn);
        taxPanel.add(scrollPane);

        // -------------- Add Panels to Card Layout ------------------
        cardPanel.add(loginPanel, "Login");
        cardPanel.add(taxPanel, "Tax");

        frame.setContentPane(cardPanel);
        frame.setVisible(true);

        CardLayout cl = (CardLayout) cardPanel.getLayout();

        // ----------------- LOGIN BUTTON ACTION -----------------
        loginBtn.addActionListener((ActionEvent e) -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            // You can replace this with a database check
            if (username.equals("admin") && password.equals("admin123")) {
                cl.show(cardPanel, "Tax");
            } else {
                loginMsg.setText("Invalid username or password!");
            }
        });

        // ----------------- CALCULATE BUTTON ACTION -----------------
        calcBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String pan = panField.getText().trim();
            String incomeText = incomeField.getText().trim();

            if (name.isEmpty() || pan.isEmpty() || incomeText.isEmpty()) {
                resultArea.setText("Please fill in all fields.");
                return;
            }

            try {
                double income = Double.parseDouble(incomeText);
                double tax;
                if (income <= 250000) tax = 0;
                else if (income <= 500000) tax = (income - 250000) * 0.05;
                else if (income <= 1000000) tax = (250000 * 0.05) + (income - 500000) * 0.2;
                else tax = (250000 * 0.05) + (500000 * 0.2) + (income - 1000000) * 0.3;

                try {
                    Class.forName("com.mysql.jdbc.Driver");
                    Connection conn = DriverManager.getConnection(
                            "jdbc:mysql://localhost:3306/student", "root", "1234");
                    String sql = "INSERT INTO income (name, pan, salary) VALUES (?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, name);
                    pstmt.setString(2, pan);
                    pstmt.setDouble(3, income);
                    int rows = pstmt.executeUpdate();
                    conn.close();

                    if (rows > 0) {
                        resultArea.setText("----- Tax Summary -----\n"
                                + "Name: " + name + "\n"
                                + "PAN: " + pan + "\n"
                                + "Income: ₹" + income + "\n"
                                + "Calculated Tax: ₹" + tax + "\n"
                                + "\nData stored in database successfully.");
                    } else {
                        resultArea.setText("Error inserting data into database.");
                    }

                } catch (Exception dbEx) {
                    resultArea.setText("Database Error: " + dbEx.getMessage());
                }

            } catch (NumberFormatException ex) {
                resultArea.setText("Please enter a valid number for income.");
            }
        });
    }
}
