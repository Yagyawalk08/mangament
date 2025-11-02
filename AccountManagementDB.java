import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AccountManagementDB extends JFrame implements ActionListener {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton createBtn, loginBtn, deleteBtn;
    private JTextArea displayArea;
    private Connection conn;

    public AccountManagementDB() {
        setTitle("Account Management System (JDBC)");
        setSize(450, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connectDB();

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        inputPanel.add(usernameField);

        inputPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        inputPanel.add(passwordField);

        createBtn = new JButton("Create Account");
        loginBtn = new JButton("Login");
        deleteBtn = new JButton("Delete Account");

        inputPanel.add(createBtn);
        inputPanel.add(loginBtn);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setBorder(BorderFactory.createTitledBorder("System Log"));

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteBtn);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        createBtn.addActionListener(this);
        loginBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
    }

    private void connectDB() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/accountdb", "root", "yourpassword");
            displayArea.append("Connected to Database.\n");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        try {
            if (e.getSource() == createBtn) {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO accounts VALUES(?, ?)");
                ps.setString(1, user);
                ps.setString(2, pass);
                ps.executeUpdate();
                displayArea.append("Account created: " + user + "\n");

            } else if (e.getSource() == loginBtn) {
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM accounts WHERE username=? AND password=?");
                ps.setString(1, user);
                ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();
                if (rs.next())
                    JOptionPane.showMessageDialog(this, "Login successful!");
                else
                    JOptionPane.showMessageDialog(this, "Invalid credentials!");

            } else if (e.getSource() == deleteBtn) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE username=?");
                ps.setString(1, user);
                ps.executeUpdate();
                displayArea.append("Deleted account: " + user + "\n");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AccountManagementDB().setVisible(true));
    }
}
