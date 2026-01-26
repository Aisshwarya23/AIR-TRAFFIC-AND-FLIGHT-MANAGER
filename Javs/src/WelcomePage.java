import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;  // Added this import for BufferedImage
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class WelcomePage extends JFrame {
    private Timer colorTimer;
    private float hue = 0f;
    private JPanel mainPanel;
    private int currentImageIndex = 0;
    private ImageIcon[] backgroundImages;
    private JLabel imageLabel;
    private ScheduledExecutorService scheduler;

    public WelcomePage() {
        setTitle("Welcome to Air Traffic Control");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        // Create image placeholders (in real implementation, replace with actual images)
        backgroundImages = new ImageIcon[3];
        backgroundImages[0] = createPlaceholderImage("Air Traffic Monitoring", 800, 400);
        backgroundImages[1] = createPlaceholderImage("Aircraft Navigation", 800, 400);
        backgroundImages[2] = createPlaceholderImage("Air Traffic Management", 800, 400);

        // Main Panel with Gradient Background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = Color.getHSBColor(hue, 0.7f, 0.9f);
                Color color2 = Color.getHSBColor(hue + 0.3f, 0.8f, 0.7f);
                GradientPaint gradient = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Animate Gradient
        colorTimer = new Timer(50, e -> {
            hue += 0.005f;
            if (hue > 1f) hue = 0f;
            mainPanel.repaint();
        });
        colorTimer.start();

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(10, 30, 30, 30));

        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("WELCOME TO AIR TRAFFIC MANAGER", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(new EmptyBorder(20, 0, 20, 0));
        
        JLabel subtitleLabel = new JLabel("Advanced Air Traffic Control System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        subtitleLabel.setForeground(new Color(240, 240, 240));
        
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);
        
        // Image Panel with rotating images
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setOpaque(false);
        imagePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 2),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        imageLabel = new JLabel(backgroundImages[0]);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        
        // Start image rotation
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
            currentImageIndex = (currentImageIndex + 1) % backgroundImages.length;
            SwingUtilities.invokeLater(() -> {
                imageLabel.setIcon(backgroundImages[currentImageIndex]);
            });
        }, 3, 3, TimeUnit.SECONDS);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);

        JButton startButton = new JButton("LET'S START");
        styleButton(startButton, new Color(0, 150, 200));
        startButton.addActionListener(e -> {
            // Close welcome page and open login page
            new LoginPage();
            dispose();
            // Shutdown the scheduler properly
            scheduler.shutdown();
        });

        JButton aboutButton = new JButton("ABOUT SYSTEM");
        styleButton(aboutButton, new Color(100, 100, 200));
        aboutButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "Air Traffic Control System v1.0\n\n" +
                "This advanced system provides real-time air traffic management,\n" +
                "flight path optimization, and safety monitoring capabilities.\n\n" +
                "Developed by Team Aishree",
                "About Air Traffic Control System",
                JOptionPane.INFORMATION_MESSAGE);
        });

        buttonPanel.add(startButton);
        buttonPanel.add(aboutButton);

        // Assemble the content panel
        contentPanel.add(titlePanel, BorderLayout.NORTH);
        contentPanel.add(imagePanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add to main panel
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Add footer
        JLabel footerLabel = new JLabel("© 2025 Air Traffic Control System. All rights reserved.", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(220, 220, 220));
        footerLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        mainPanel.add(footerLabel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private void styleButton(JButton button, Color baseColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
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

    private ImageIcon createPlaceholderImage(String text, int width, int height) {
        // Create a placeholder image with text
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        // Set background color
        g2d.setColor(new Color(30, 30, 50, 150));
        g2d.fillRect(0, 0, width, height);
        
        // Draw some decorative elements
        g2d.setColor(new Color(50, 100, 200, 100));
        for (int i = 0; i < 5; i++) {
            int x = (int)(Math.random() * width);
            int y = (int)(Math.random() * height);
            int size = 50 + (int)(Math.random() * 100);
            g2d.fillOval(x, y, size, size);
        }
        
        // Draw grid lines (radar-like effect)
        g2d.setColor(new Color(100, 255, 100, 50));
        g2d.setStroke(new BasicStroke(1.5f));
        int gridSize = 40;
        for (int i = 0; i < width; i += gridSize) {
            g2d.drawLine(i, 0, i, height);
        }
        for (int i = 0; i < height; i += gridSize) {
            g2d.drawLine(0, i, width, i);
        }
        
        // Draw the text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();
        g2d.drawString(text, (width - textWidth) / 2, height / 2 + textHeight / 4);
        
        // Draw airplane icon
        drawAirplaneIcon(g2d, width / 2, height / 4, 60, new Color(255, 255, 255, 180));
        
        g2d.dispose();
        return new ImageIcon(image);
    }

    private void drawAirplaneIcon(Graphics2D g2d, int x, int y, int size, Color color) {
        g2d.setColor(color);
        
        // Simple airplane shape
        int[] xPoints = {
            x - size/2, // left wing tip
            x - size/6, // left wing connect
            x - size/6, // tail left
            x,          // tail tip
            x + size/6, // tail right
            x + size/6, // right wing connect
            x + size/2, // right wing tip
            x          // nose
        };
        
        int[] yPoints = {
            y,          // left wing tip
            y - size/6, // left wing connect
            y + size/3, // tail left
            y + size/2, // tail tip
            y + size/3, // tail right
            y - size/6, // right wing connect
            y,          // right wing tip
            y - size/3  // nose
        };
        
        g2d.fillPolygon(xPoints, yPoints, 8);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomePage());
    }
}