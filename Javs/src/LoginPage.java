import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginPage extends JFrame implements ActionListener {
    private JLabel titleLabel, userLabel, passLabel, messageLabel, strengthLabel;
    private JTextField userText;
    private JPasswordField passText;
    private JButton loginButton, signupButton;
    private JCheckBox showPass;
    private Timer colorTimer;
    private float hue = 0f;

    public LoginPage() {
        setTitle("Air Traffic Control - Login");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        // Main Panel (Animated Gradient Background)
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = Color.getHSBColor(hue, 0.8f, 0.8f);
                Color color2 = Color.getHSBColor(hue + 0.1f, 0.9f, 0.9f);
                GradientPaint gradient = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Animate Gradient
        colorTimer = new Timer(50, e -> {
            hue += 0.005f;
            if (hue > 1f) hue = 0f;
            mainPanel.repaint();
        });
        colorTimer.start();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Label
        titleLabel = new JLabel("AIR TRAFFIC CONTROL");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(titleLabel, gbc);

        // Username Field
        userLabel = new JLabel("Admin ID:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(userLabel, gbc);

        userText = new JTextField(20);
        styleTextField(userText);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(userText, gbc);

        // Password Field
        passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(passLabel, gbc);

        passText = new JPasswordField(20);
        styleTextField(passText);
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(passText, gbc);

        // Password Strength Indicator (Optional - you can remove if not needed)
        strengthLabel = new JLabel("");
        strengthLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1;
        gbc.gridy = 3;
        mainPanel.add(strengthLabel, gbc);

        // Show Password Checkbox
        showPass = new JCheckBox("Show Password");
        showPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPass.setForeground(Color.WHITE);
        showPass.setOpaque(false);
        showPass.addActionListener(e -> {
            if (showPass.isSelected()) {
                passText.setEchoChar((char) 0);
            } else {
                passText.setEchoChar('•');
            }
        });
        gbc.gridx = 1;
        gbc.gridy = 4;
        mainPanel.add(showPass, gbc);

        // Login Button
        loginButton = new JButton("LOGIN");
        styleButton(loginButton, new Color(0, 180, 120));
        loginButton.addActionListener(this);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        mainPanel.add(loginButton, gbc);

        // Signup Button
        signupButton = new JButton("SIGN UP");
        styleButton(signupButton, new Color(70, 130, 200));
        signupButton.addActionListener(this);
        gbc.gridx = 1;
        gbc.gridy = 5;
        mainPanel.add(signupButton, gbc);

        // Message Label
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        mainPanel.add(messageLabel, gbc);

        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        field.setBackground(new Color(250, 250, 250));
    }

    private void styleButton(JButton button, Color baseColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(baseColor.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            // No regex checking, only matching username and password
            if (username.equals("admin") && password.equals("aish@123")) {
                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("Login Successful! Loading System...");
                new AirTrafficManagementSystem();
                dispose(); // close the login page
            } else {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Invalid Credentials!");
            }
        } else if (e.getSource() == signupButton) {
            messageLabel.setForeground(Color.YELLOW);
            messageLabel.setText("Sign Up feature coming soon!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}
