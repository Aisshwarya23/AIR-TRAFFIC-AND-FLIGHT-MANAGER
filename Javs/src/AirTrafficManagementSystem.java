import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AirTrafficManagementSystem {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/air_traffic_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "aish@123"; // Change this to your MySQL password
    
    private static final double FUEL_CRITICAL_LEVEL = 300.0; // Critical fuel level in liters
    private static final int CRASH_TIME_THRESHOLD = 15; // Time threshold in minutes for potential crashes
    
    private JFrame mainFrame;
    private JTabbedPane tabbedPane;
    private JPanel flightManagementPanel;
    private JPanel trafficControlPanel;
    private JPanel fuelMonitoringPanel;
    private JPanel dashboardPanel;
    
    private JTable flightsTable;
    private DefaultTableModel flightsTableModel;
    
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;
    
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> refreshTask;
    
    // Store references to UI components that need to be accessed across methods
    private JTable trafficTable;
    private DefaultTableModel trafficTableModel;
    private JList<String> trafficAlertsList;
    private DefaultListModel<String> trafficAlertsListModel;
    
    private JTable fuelTable;
    private DefaultTableModel fuelTableModel;
    private JList<String> fuelAlertsList;
    private DefaultListModel<String> fuelAlertsListModel;
    
    public AirTrafficManagementSystem() {
        initializeUI();
        // Start the refresh timer after UI is fully initialized
        SwingUtilities.invokeLater(this::startRefreshTimer);
    }
    
    private void initializeUI() {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create main frame
        mainFrame = new JFrame("Air Traffic Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 700);
        mainFrame.setLocationRelativeTo(null);
        
        // Add window listener to stop scheduler when closing
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopRefreshTimer();
            }
        });
        
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Create panels for each tab
        createDashboardPanel();
        createFlightManagementPanel();
        createTrafficControlPanel();
        createFuelMonitoringPanel();
        
        // Add panels to tabbed pane
       // Create tabbed pane
JTabbedPane tabbedPane = new JTabbedPane();
tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 28));
tabbedPane.setForeground(new Color(0, 51, 102));  // <-- Make tab titles bigger

// Add panels to tabbed pane (without icons)
tabbedPane.addTab("DASHBOARD *", null, dashboardPanel, "System Overview");
tabbedPane.addTab(" FLIGHT MANAGEMENT *", null, flightManagementPanel, "Manage Flights");
tabbedPane.addTab(" TRAFFIC CONTROL *", null, trafficControlPanel, "Control Air Traffic");
tabbedPane.addTab(" FUEL MONITORING", null, fuelMonitoringPanel, "Monitor Fuel Levels");

// Add tabbed pane to main frame
mainFrame.add(tabbedPane);

        
        // Add tabbed pane to main frame
        mainFrame.add(tabbedPane);
        
        // Display the frame
        mainFrame.setVisible(true);
        
        // Load initial data after UI is fully initialized
        SwingUtilities.invokeLater(() -> {
            refreshDashboard();
            loadFlightsData();
            refreshTrafficData();
            refreshFuelData();
        });
    }
    
    private void createDashboardPanel() {
        dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        dashboardPanel.setBackground(new Color(245, 245, 245)); // Light background
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        statsPanel.setOpaque(false); // Transparent to show parent background
    
        // Create stat cards
        JPanel totalFlightsCard = createStatCard("Total Flights", "0", new Color(66, 133, 244));
        JPanel activeFlightsCard = createStatCard("Active Flights", "0", new Color(52, 168, 83));
        JPanel criticalFuelCard = createStatCard("Critical Fuel Alerts", "0", new Color(234, 67, 53));
        JPanel potentialCrashesCard = createStatCard("Potential Crashes", "0", new Color(251, 188, 5));
    
        statsPanel.add(totalFlightsCard);
        statsPanel.add(activeFlightsCard);
        statsPanel.add(criticalFuelCard);
        statsPanel.add(potentialCrashesCard);
    
        dashboardPanel.add(statsPanel, BorderLayout.NORTH);
    
        // Create table for recent activities
        DefaultTableModel activityModel = new DefaultTableModel();
        activityModel.addColumn("Time");
        activityModel.addColumn("Event Type");
        activityModel.addColumn("Description");
    
        JTable activityTable = new JTable(activityModel);
        activityTable.setRowHeight(24);
        activityTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        activityTable.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JScrollPane activityScrollPane = new JScrollPane(activityTable);
        
        JPanel activityPanel = new JPanel(new BorderLayout());
        activityPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        activityPanel.setOpaque(false);
        
        JLabel activityLabel = new JLabel("Recent Activities");
        activityLabel.setFont(new Font("Arial", Font.BOLD, 16));
        activityLabel.setForeground(new Color(44, 62, 80));
        
        activityPanel.add(activityLabel, BorderLayout.NORTH);
        activityPanel.add(activityScrollPane, BorderLayout.CENTER);
    
        dashboardPanel.add(activityPanel, BorderLayout.CENTER);
    
        // Add refresh button
        JButton refreshButton = new JButton("Refresh Dashboard ^-^");
        refreshButton.setFont(new Font("Verdana", Font.BOLD, 16)); // Changed font to Verdana, made it a bit bigger
refreshButton.setForeground(new Color(0, 102, 0));         // Dark Green Color (RGB 0,102,0)

        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    
        // Hover effect
        refreshButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(new Color(52, 152, 219));
            }
        });
    
        refreshButton.addActionListener(e -> refreshDashboard());
    
        JPanel buttonPanel = new JPanel();
buttonPanel.setBackground(new Color(54, 69, 79)); // Dark Gray
buttonPanel.add(refreshButton);

    
        dashboardPanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Light shade background
                Color lightColor = new Color(
                    Math.min(color.getRed() + 100, 255),
                    Math.min(color.getGreen() + 100, 255),
                    Math.min(color.getBlue() + 100, 255)
                );
                g2.setColor(lightColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
            }
        };
        card.setLayout(new BorderLayout());
        card.setOpaque(false); // Allow custom painting
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(33, 37, 41)); // Dark text for title
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(new Color(66, 133, 244)); // Nice blue color for value
        valueLabel.setFont(new Font("Arial", Font.BOLD, 30));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
    
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
    
        return card;
    }
    
    
    
    private void refreshDashboard() {
        try {
            if (dashboardPanel == null || dashboardPanel.getComponentCount() < 1) {
                return; // Dashboard panel not fully initialized yet
            }
            
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                // Update total flights
                String totalFlightsQuery = "SELECT COUNT(*) FROM flights";
                try (PreparedStatement stmt = conn.prepareStatement(totalFlightsQuery);
                     ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        JPanel statsPanel = (JPanel) dashboardPanel.getComponent(0);
                        if (statsPanel != null && statsPanel.getComponentCount() >= 1) {
                            JPanel card = (JPanel) statsPanel.getComponent(0);
                            if (card != null && card.getComponentCount() >= 2) {
                                ((JLabel) card.getComponent(1)).setText(rs.getString(1));
                            }
                        }
                    }
                }
                
                // Update active flights
                String activeFlightsQuery = "SELECT COUNT(*) FROM flights WHERE status = 'In Air'";
                try (PreparedStatement stmt = conn.prepareStatement(activeFlightsQuery);
                     ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        JPanel statsPanel = (JPanel) dashboardPanel.getComponent(0);
                        if (statsPanel != null && statsPanel.getComponentCount() >= 2) {
                            JPanel card = (JPanel) statsPanel.getComponent(1);
                            if (card != null && card.getComponentCount() >= 2) {
                                ((JLabel) card.getComponent(1)).setText(rs.getString(1));
                            }
                        }
                    }
                }
                
                // Update critical fuel alerts
                String criticalFuelQuery = "SELECT COUNT(*) FROM flights WHERE current_fuel_level < ? AND status = 'In Air'";
                try (PreparedStatement stmt = conn.prepareStatement(criticalFuelQuery)) {
                    stmt.setDouble(1, FUEL_CRITICAL_LEVEL);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            JPanel statsPanel = (JPanel) dashboardPanel.getComponent(0);
                            if (statsPanel != null && statsPanel.getComponentCount() >= 3) {
                                JPanel card = (JPanel) statsPanel.getComponent(2);
                                if (card != null && card.getComponentCount() >= 2) {
                                    ((JLabel) card.getComponent(1)).setText(rs.getString(1));
                                }
                            }
                        }
                    }
                }
                
                // Update potential crashes
                int potentialCrashes = detectPotentialCrashes();
                JPanel statsPanel = (JPanel) dashboardPanel.getComponent(0);
                if (statsPanel != null && statsPanel.getComponentCount() >= 4) {
                    JPanel card = (JPanel) statsPanel.getComponent(3);
                    if (card != null && card.getComponentCount() >= 2) {
                        ((JLabel) card.getComponent(1)).setText(String.valueOf(potentialCrashes));
                    }
                }
                
                // Update recent activities
                String activitiesQuery = "SELECT created_at, log_type, message FROM flight_logs ORDER BY created_at DESC LIMIT 10";
                try (PreparedStatement stmt = conn.prepareStatement(activitiesQuery);
                     ResultSet rs = stmt.executeQuery()) {
                    
                    if (dashboardPanel.getComponentCount() >= 2) {
                        JPanel activityPanel = (JPanel) dashboardPanel.getComponent(1);
                        if (activityPanel != null && activityPanel.getComponentCount() >= 2) {
                            JScrollPane scrollPane = (JScrollPane) activityPanel.getComponent(1);
                            if (scrollPane != null && scrollPane.getViewport() != null) {
                                JTable activityTable = (JTable) scrollPane.getViewport().getView();
                                if (activityTable != null) {
                                    DefaultTableModel model = (DefaultTableModel) activityTable.getModel();
                                    model.setRowCount(0);
                                    
                                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    
                                    while (rs.next()) {
                                        model.addRow(new Object[]{
                                            dateFormat.format(rs.getTimestamp("created_at")),
                                            rs.getString("log_type"),
                                            rs.getString("message")
                                        });
                                    }
                                }
                            }
                        }
                    }
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(mainFrame, "Error refreshing dashboard: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error in refreshDashboard: " + e.getMessage());
        }
    }
    
   private void createFlightManagementPanel() {
    flightManagementPanel = new JPanel(new BorderLayout());
    flightManagementPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
    
    // Create top panel for search and add buttons
    JPanel topPanel = new JPanel(new BorderLayout());
    
    // Create search panel
    JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel searchLabel = new JLabel("Search:");
    searchLabel.setFont(new Font("Arial", Font.PLAIN, 16)); // Increased font size for label
    searchPanel.add(searchLabel);
    
    searchField = new JTextField(20);
    searchField.setFont(new Font("Arial", Font.PLAIN, 16)); // Increased font size for text field
    searchPanel.add(searchField);
    
    searchTypeComboBox = new JComboBox<>(new String[]{"Flight Number", "Airline", "Origin", "Destination"});
    searchTypeComboBox.setFont(new Font("Arial", Font.PLAIN, 16)); // Increased font size for combo box
    searchPanel.add(searchTypeComboBox);
    
    JButton searchButton = new JButton("Search");
    searchButton.setFont(new Font("Arial", Font.BOLD, 16)); // Increased font size for button
    searchButton.addActionListener(e -> searchFlights());
    searchPanel.add(searchButton);
    
    JButton clearButton = new JButton("Clear");
    clearButton.setFont(new Font("Arial", Font.BOLD, 16)); // Increased font size for button
    clearButton.addActionListener(e -> {
        searchField.setText("");
        loadFlightsData();
    });
    searchPanel.add(clearButton);
    
    topPanel.add(searchPanel, BorderLayout.WEST);
    
    // Create button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    
    JButton addButton = new JButton("Add Flight");
    addButton.setFont(new Font("Arial", Font.BOLD, 16)); // Increased font size for button
    addButton.addActionListener(e -> showAddFlightDialog());
    buttonPanel.add(addButton);
    
    JButton deleteButton = new JButton("Delete Flight");
    deleteButton.setFont(new Font("Arial", Font.BOLD, 16)); // Increased font size for button
    deleteButton.addActionListener(e -> deleteSelectedFlight());
    buttonPanel.add(deleteButton);
    
    JButton refreshButton = new JButton("Refresh");
    refreshButton.setFont(new Font("Arial", Font.BOLD, 16)); // Increased font size for button
    refreshButton.addActionListener(e -> loadFlightsData());
    buttonPanel.add(refreshButton);
    
    topPanel.add(buttonPanel, BorderLayout.EAST);
    
    flightManagementPanel.add(topPanel, BorderLayout.NORTH);
    
    // Create table for flights
    flightsTableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    
    flightsTableModel.addColumn("ID");
    flightsTableModel.addColumn("Flight Number");
    flightsTableModel.addColumn("Airline");
    flightsTableModel.addColumn("Origin");
    flightsTableModel.addColumn("Destination");
    flightsTableModel.addColumn("Departure Time");
    flightsTableModel.addColumn("Arrival Time");
    flightsTableModel.addColumn("Aircraft Type");
    flightsTableModel.addColumn("Fuel Capacity (L)");
    flightsTableModel.addColumn("Current Fuel (L)");
    flightsTableModel.addColumn("Status");
    
    flightsTable = new JTable(flightsTableModel);
    flightsTable.setFont(new Font("Arial", Font.PLAIN, 14)); // Increased font size for table
    flightsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    flightsTable.getTableHeader().setReorderingAllowed(false);
    flightsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16)); // Increased font size for table header
    
    // Add double-click listener to edit flight
    flightsTable.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) {
                int selectedRow = flightsTable.getSelectedRow();
                if (selectedRow != -1) {
                    int flightId = Integer.parseInt(flightsTable.getValueAt(selectedRow, 0).toString());
                    showEditFlightDialog(flightId);
                }
            }
        }
    });
    
    JScrollPane scrollPane = new JScrollPane(flightsTable);
    flightManagementPanel.add(scrollPane, BorderLayout.CENTER);
}

    private void createTrafficControlPanel() {
        trafficControlPanel = new JPanel(new BorderLayout());
        trafficControlPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Air Traffic Control");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshButton = new JButton("Refresh Traffic Data");
        refreshButton.addActionListener(e -> refreshTrafficData());
        topPanel.add(refreshButton, BorderLayout.EAST);
        
        trafficControlPanel.add(topPanel, BorderLayout.NORTH);
        
        // Create main content panel with split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(600);
        
        // Left panel - Traffic table
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new EmptyBorder(10, 0, 0, 10));
        
        trafficTableModel = new DefaultTableModel();
        trafficTableModel.addColumn("Flight Number");
        trafficTableModel.addColumn("Status");
        trafficTableModel.addColumn("Origin");
        trafficTableModel.addColumn("Destination");
        trafficTableModel.addColumn("Departure Time");
        trafficTableModel.addColumn("Arrival Time");
        trafficTableModel.addColumn("Clearance Status");
        
        trafficTable = new JTable(trafficTableModel);
        trafficTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        trafficTable.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane trafficScrollPane = new JScrollPane(trafficTable);
        leftPanel.add(new JLabel("Current Air Traffic"), BorderLayout.NORTH);
        leftPanel.add(trafficScrollPane, BorderLayout.CENTER);
        
        // Right panel - Alerts and actions
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new EmptyBorder(10, 10, 0, 0));
        
        JPanel alertsPanel = new JPanel(new BorderLayout());
        alertsPanel.setBorder(BorderFactory.createTitledBorder("Alerts and Warnings"));
        
        trafficAlertsListModel = new DefaultListModel<>();
        trafficAlertsList = new JList<>(trafficAlertsListModel);
        trafficAlertsList.setCellRenderer(new AlertCellRenderer());
        JScrollPane alertsScrollPane = new JScrollPane(trafficAlertsList);
        alertsPanel.add(alertsScrollPane, BorderLayout.CENTER);
        
        JPanel actionsPanel = new JPanel(new BorderLayout());
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Traffic Control Actions"));
        
        JPanel buttonsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        
        JButton clearForLandingButton = new JButton("Clear for Landing");
        clearForLandingButton.addActionListener(e -> {
            int selectedRow = trafficTable.getSelectedRow();
            if (selectedRow != -1) {
                String flightNumber = trafficTable.getValueAt(selectedRow, 0).toString();
                clearFlightForLanding(flightNumber);
                refreshTrafficData();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Please select a flight first", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(clearForLandingButton);
        
        JButton holdPositionButton = new JButton("Hold Position");
        holdPositionButton.addActionListener(e -> {
            int selectedRow = trafficTable.getSelectedRow();
            if (selectedRow != -1) {
                String flightNumber = trafficTable.getValueAt(selectedRow, 0).toString();
                holdFlightPosition(flightNumber);
                refreshTrafficData();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Please select a flight first", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(holdPositionButton);
        
        JButton emergencyLandingButton = new JButton("Emergency Landing");
        emergencyLandingButton.addActionListener(e -> {
            int selectedRow = trafficTable.getSelectedRow();
            if (selectedRow != -1) {
                String flightNumber = trafficTable.getValueAt(selectedRow, 0).toString();
                initiateEmergencyLanding(flightNumber);
                refreshTrafficData();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Please select a flight first", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(emergencyLandingButton);
        
        JButton detectCrashesButton = new JButton("Detect Potential Crashes");
        detectCrashesButton.addActionListener(e -> {
            int crashes = detectPotentialCrashes();
            JOptionPane.showMessageDialog(mainFrame, 
                "Detected " + crashes + " potential crash scenarios.\nAny necessary rescheduling has been applied.", 
                "Crash Detection", 
                JOptionPane.INFORMATION_MESSAGE);
            refreshTrafficData();
        });
        buttonsPanel.add(detectCrashesButton);
        
        actionsPanel.add(buttonsPanel, BorderLayout.CENTER);
        
        rightPanel.add(alertsPanel, BorderLayout.CENTER);
        rightPanel.add(actionsPanel, BorderLayout.SOUTH);
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        
        trafficControlPanel.add(splitPane, BorderLayout.CENTER);
    }
    
    private void createFuelMonitoringPanel() {
        fuelMonitoringPanel = new JPanel(new BorderLayout());
        fuelMonitoringPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Fuel Monitoring System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshButton = new JButton("Refresh Fuel Data");
        refreshButton.addActionListener(e -> refreshFuelData());
        topPanel.add(refreshButton, BorderLayout.EAST);
        
        fuelMonitoringPanel.add(topPanel, BorderLayout.NORTH);
        
        // Create main content panel with split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(600);
        
        // Left panel - Fuel table
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new EmptyBorder(10, 0, 0, 10));
        
        fuelTableModel = new DefaultTableModel();
        fuelTableModel.addColumn("Flight Number");
        fuelTableModel.addColumn("Aircraft Type");
        fuelTableModel.addColumn("Fuel Capacity (L)");
        fuelTableModel.addColumn("Current Fuel (L)");
        fuelTableModel.addColumn("Fuel Percentage");
        fuelTableModel.addColumn("Status");
        fuelTableModel.addColumn("Estimated Range (km)");
        
        fuelTable = new JTable(fuelTableModel);
        fuelTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fuelTable.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane fuelScrollPane = new JScrollPane(fuelTable);
        leftPanel.add(new JLabel("Current Fuel Levels"), BorderLayout.NORTH);
        leftPanel.add(fuelScrollPane, BorderLayout.CENTER);
        
        // Right panel - Fuel alerts and actions
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new EmptyBorder(10, 10, 0, 0));
        
        JPanel alertsPanel = new JPanel(new BorderLayout());
        alertsPanel.setBorder(BorderFactory.createTitledBorder("Fuel Alerts"));
        
        fuelAlertsListModel = new DefaultListModel<>();
        fuelAlertsList = new JList<>(fuelAlertsListModel);
        fuelAlertsList.setCellRenderer(new AlertCellRenderer());
        JScrollPane alertsScrollPane = new JScrollPane(fuelAlertsList);
        alertsPanel.add(alertsScrollPane, BorderLayout.CENTER);
        
        JPanel actionsPanel = new JPanel(new BorderLayout());
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Fuel Management Actions"));
        
        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        
        JButton updateFuelButton = new JButton("Update Fuel Level");
        updateFuelButton.addActionListener(e -> {
            int selectedRow = fuelTable.getSelectedRow();
            if (selectedRow != -1) {
                String flightNumber = fuelTable.getValueAt(selectedRow, 0).toString();
                updateFuelLevel(flightNumber);
                refreshFuelData();
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Please select a flight first", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(updateFuelButton);
        
        JButton detectLeaksButton = new JButton("Detect Fuel Leaks");
        detectLeaksButton.addActionListener(e -> {
            detectFuelLeaks();
            refreshFuelData();
        });
        buttonsPanel.add(detectLeaksButton);
        
        JButton emergencyLandingButton = new JButton("Emergency Landing Options");
        emergencyLandingButton.addActionListener(e -> {
            int selectedRow = fuelTable.getSelectedRow();
            if (selectedRow != -1) {
                String flightNumber = fuelTable.getValueAt(selectedRow, 0).toString();
                showEmergencyLandingOptions(flightNumber);
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Please select a flight first", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(emergencyLandingButton);
        
        actionsPanel.add(buttonsPanel, BorderLayout.CENTER);
        
        rightPanel.add(alertsPanel, BorderLayout.CENTER);
        rightPanel.add(actionsPanel, BorderLayout.SOUTH);
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        
        fuelMonitoringPanel.add(splitPane, BorderLayout.CENTER);
    }
    
    private void loadFlightsData() {
        if (flightsTableModel == null) return;
        
        flightsTableModel.setRowCount(0);
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM flights ORDER BY departure_time";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    flightsTableModel.addRow(new Object[]{
                        rs.getInt("flight_id"),
                        rs.getString("flight_number"),
                        rs.getString("airline"),
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getTimestamp("departure_time"),
                        rs.getTimestamp("arrival_time"),
                        rs.getString("aircraft_type"),
                        rs.getDouble("fuel_capacity"),
                        rs.getDouble("current_fuel_level"),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error loading flights data: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchFlights() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadFlightsData();
            return;
        }
        
        String searchType = searchTypeComboBox.getSelectedItem().toString();
        String columnName;
        
        switch (searchType) {
            case "Flight Number":
                columnName = "flight_number";
                break;
            case "Airline":
                columnName = "airline";
                break;
            case "Origin":
                columnName = "origin";
                break;
            case "Destination":
                columnName = "destination";
                break;
            default:
                columnName = "flight_number";
        }
        
        flightsTableModel.setRowCount(0);
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM flights WHERE " + columnName + " LIKE ? ORDER BY departure_time";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, "%" + searchText + "%");
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        flightsTableModel.addRow(new Object[]{
                            rs.getInt("flight_id"),
                            rs.getString("flight_number"),
                            rs.getString("airline"),
                            rs.getString("origin"),
                            rs.getString("destination"),
                            rs.getTimestamp("departure_time"),
                            rs.getTimestamp("arrival_time"),
                            rs.getString("aircraft_type"),
                            rs.getDouble("fuel_capacity"),
                            rs.getDouble("current_fuel_level"),
                            rs.getString("status")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error searching flights: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddFlightDialog() {
        JDialog dialog = new JDialog(mainFrame, "Add New Flight", true);
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());
    
        // Set a colorful background for the dialog
        dialog.getContentPane().setBackground(new Color(240, 248, 255)); // Light blue background
    
        // Form panel with padding and colorful borders
        JPanel formPanel = new JPanel(new GridLayout(13, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(100, 149, 237), 2)); // Blue border
        formPanel.setBackground(new Color(255, 250, 250)); // Light pink background
    
        // JTextField and ComboBox styling
        JTextField flightNumberField = new JTextField();
        flightNumberField.setToolTipText("Enter flight number");
        flightNumberField.setBackground(new Color(255, 255, 240)); // Off-white background
    
        JComboBox<String> airlineComboBox = new JComboBox<>(new String[]{
            "IndiGo", "Air India", "Emirates", "Qatar Airways", "Singapore Airlines",
            "Lufthansa", "British Airways", "Etihad Airways", "Delta Air Lines", "American Airlines"
        });
        
        JComboBox<String> originComboBox = new JComboBox<>(new String[]{
            "New York", "London", "Tokyo", "Delhi", "Mumbai", "Dubai",
            "Singapore", "Frankfurt", "Paris", "Sydney", "Toronto", "San Francisco"
        });
        
        JComboBox<String> destinationComboBox = new JComboBox<>(new String[]{
            "Paris", "Berlin", "Los Angeles", "Chicago", "Bangkok", "Istanbul",
            "Melbourne", "Doha", "Amsterdam", "Zurich", "Seoul", "Kuala Lumpur"
        });
        JComboBox<String> aircraftTypeComboBox = new JComboBox<>(new String[]{"Boeing 737", "Airbus A320", "Passenger 175"});
        JComboBox<String> statusComboBox = new JComboBox<>(new String[]{"Scheduled", "In Air", "Landed", "Delayed", "Cancelled"});
    
        JTextField departureDateField = new JTextField();
        JTextField departureTimeField = new JTextField();
        JTextField arrivalDateField = new JTextField();
        JTextField arrivalTimeField = new JTextField();
    
        JTextField fuelCapacityField = new JTextField();
        JTextField currentFuelField = new JTextField();
    
        formPanel.add(new JLabel("Flight Number:"));
        formPanel.add(flightNumberField);
    
        formPanel.add(new JLabel("Airline:"));
        formPanel.add(airlineComboBox);
    
        formPanel.add(new JLabel("Origin:"));
        formPanel.add(originComboBox);
    
        formPanel.add(new JLabel("Destination:"));
        formPanel.add(destinationComboBox);
    
        formPanel.add(new JLabel("Departure Date (YYYY-MM-DD):"));
        formPanel.add(departureDateField);
    
        formPanel.add(new JLabel("Departure Time (HH:MM):"));
        formPanel.add(departureTimeField);
    
        formPanel.add(new JLabel("Arrival Date (YYYY-MM-DD):"));
        formPanel.add(arrivalDateField);
    
        formPanel.add(new JLabel("Arrival Time (HH:MM):"));
        formPanel.add(arrivalTimeField);
    
        formPanel.add(new JLabel("Aircraft Type:"));
        formPanel.add(aircraftTypeComboBox);
    
        formPanel.add(new JLabel("Fuel Capacity (L):"));
        formPanel.add(fuelCapacityField);
    
        formPanel.add(new JLabel("Current Fuel Level (L):"));
        formPanel.add(currentFuelField);
    
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusComboBox);
    
        dialog.add(formPanel, BorderLayout.CENTER);
    
        // Buttons with vibrant colors
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(60, 60, 60)); // Optional: dark background
        
        // Save button with green text
        JButton saveButton = new JButton("Save");
        saveButton.setForeground(new Color(34, 139, 34)); // Green text
        saveButton.setBackground(Color.LIGHT_GRAY);       // Neutral background
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        
        // Cancel button with red text
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setForeground(new Color(220, 20, 60)); // Red text
        cancelButton.setBackground(Color.LIGHT_GRAY);       // Neutral background
        cancelButton.setOpaque(true);
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
    
        // Button styling
        saveButton.setBackground(new Color(34, 139, 34)); // Green
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setFocusPainted(false);
    
        cancelButton.setBackground(new Color(255, 69, 0)); // Red
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setFocusPainted(false);
    
        saveButton.addActionListener(e -> {
            // Validate input
            if (flightNumberField.getText().trim().isEmpty() ||
                departureDateField.getText().trim().isEmpty() ||
                departureTimeField.getText().trim().isEmpty() ||
                arrivalDateField.getText().trim().isEmpty() ||
                arrivalTimeField.getText().trim().isEmpty() ||
                fuelCapacityField.getText().trim().isEmpty() ||
                currentFuelField.getText().trim().isEmpty()) {
    
                JOptionPane.showMessageDialog(dialog, "All fields are required", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
    
            try {
                double fuelCapacity = Double.parseDouble(fuelCapacityField.getText().trim());
                double currentFuel = Double.parseDouble(currentFuelField.getText().trim());
    
                if (fuelCapacity <= 0 || currentFuel < 0) {
                    JOptionPane.showMessageDialog(dialog, "Fuel values must be positive", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
    
                if (currentFuel > fuelCapacity) {
                    JOptionPane.showMessageDialog(dialog, "Current fuel cannot exceed capacity", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
    
                // Parse dates
                String departureDateTime = departureDateField.getText().trim() + " " + departureTimeField.getText().trim() + ":00";
                String arrivalDateTime = arrivalDateField.getText().trim() + " " + arrivalTimeField.getText().trim() + ":00";
    
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date departureDate = dateFormat.parse(departureDateTime);
                Date arrivalDate = dateFormat.parse(arrivalDateTime);
    
                if (arrivalDate.before(departureDate)) {
                    JOptionPane.showMessageDialog(dialog, "Arrival time cannot be before departure time", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
    
                // Save to database
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                    String query = "INSERT INTO flights (flight_number, airline, origin, destination, departure_time, arrival_time, " +
                                   "aircraft_type, fuel_capacity, current_fuel_level, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
                    try (PreparedStatement stmt = conn.prepareStatement(query)) {
                        stmt.setString(1, flightNumberField.getText().trim());
                        stmt.setString(2, airlineComboBox.getSelectedItem().toString());
                        stmt.setString(3, originComboBox.getSelectedItem().toString());
                        stmt.setString(4, destinationComboBox.getSelectedItem().toString());
                        stmt.setTimestamp(5, new Timestamp(departureDate.getTime()));
                        stmt.setTimestamp(6, new Timestamp(arrivalDate.getTime()));
                        stmt.setString(7, aircraftTypeComboBox.getSelectedItem().toString());
                        stmt.setDouble(8, fuelCapacity);
                        stmt.setDouble(9, currentFuel);
                        stmt.setString(10, statusComboBox.getSelectedItem().toString());
    
                        stmt.executeUpdate();
    
                        // Log the action
                        logAction(0, "Info", "New flight added: " + flightNumberField.getText().trim());
    
                        JOptionPane.showMessageDialog(dialog, "Flight added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        loadFlightsData();
    
                        // Check for potential crashes with the new flight
                        detectPotentialCrashes();
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialog, "Error adding flight: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
    
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid number format for fuel values", "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD for date and HH:MM for time", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    
        cancelButton.addActionListener(e -> dialog.dispose());
    
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
    
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    
    
    private void showEditFlightDialog(int flightId) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM flights WHERE flight_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, flightId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        JDialog dialog = new JDialog(mainFrame, "Edit Flight", true);
                        dialog.setSize(500, 600);
                        dialog.setLocationRelativeTo(mainFrame);
                        dialog.setLayout(new BorderLayout());
                        
                        JPanel formPanel = new JPanel(new GridLayout(12, 2, 5, 5));
                        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
                        
                        JTextField flightNumberField = new JTextField(rs.getString("flight_number"));
                        JTextField airlineField = new JTextField(rs.getString("airline"));
                        JTextField originField = new JTextField(rs.getString("origin"));
                        JTextField destinationField = new JTextField(rs.getString("destination"));
                        
                        // Format dates
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
                        
                        Timestamp departureTimestamp = rs.getTimestamp("departure_time");
                        Timestamp arrivalTimestamp = rs.getTimestamp("arrival_time");
                        
                        JTextField departureDateField = new JTextField(dateFormat.format(departureTimestamp));
                        JTextField departureTimeField = new JTextField(timeFormat.format(departureTimestamp));
                        JTextField arrivalDateField = new JTextField(dateFormat.format(arrivalTimestamp));
                        JTextField arrivalTimeField = new JTextField(timeFormat.format(arrivalTimestamp));
                        
                        JTextField aircraftTypeField = new JTextField(rs.getString("aircraft_type"));
                        JTextField fuelCapacityField = new JTextField(String.valueOf(rs.getDouble("fuel_capacity")));
                        JTextField currentFuelField = new JTextField(String.valueOf(rs.getDouble("current_fuel_level")));
                        
                        JComboBox<String> statusComboBox = new JComboBox<>(new String[]{"Scheduled", "In Air", "Landed", "Delayed", "Cancelled"});
                        statusComboBox.setSelectedItem(rs.getString("status"));
                        
                        formPanel.add(new JLabel("Flight Number:"));
                        formPanel.add(flightNumberField);
                        formPanel.add(new JLabel("Airline:"));
                        formPanel.add(airlineField);
                        formPanel.add(new JLabel("Origin:"));
                        formPanel.add(originField);
                        formPanel.add(new JLabel("Destination:"));
                        formPanel.add(destinationField);
                        formPanel.add(new JLabel("Departure Date (YYYY-MM-DD):"));
                        formPanel.add(departureDateField);
                        formPanel.add(new JLabel("Departure Time (HH:MM):"));
                        formPanel.add(departureTimeField);
                        formPanel.add(new JLabel("Arrival Date (YYYY-MM-DD):"));
                        formPanel.add(arrivalDateField);
                        formPanel.add(new JLabel("Arrival Time (HH:MM):"));
                        formPanel.add(arrivalTimeField);
                        formPanel.add(new JLabel("Aircraft Type:"));
                        formPanel.add(aircraftTypeField);
                        formPanel.add(new JLabel("Fuel Capacity (L):"));
                        formPanel.add(fuelCapacityField);
                        formPanel.add(new JLabel("Current Fuel Level (L):"));
                        formPanel.add(currentFuelField);
                        formPanel.add(new JLabel("Status:"));
                        formPanel.add(statusComboBox);
                        
                        dialog.add(formPanel, BorderLayout.CENTER);
                        
                        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                        JButton saveButton = new JButton("Save");
                        JButton cancelButton = new JButton("Cancel");
                        
                        saveButton.addActionListener(e -> {
                            // Validate input
                            if (flightNumberField.getText().trim().isEmpty() ||
                                airlineField.getText().trim().isEmpty() ||
                                originField.getText().trim().isEmpty() ||
                                destinationField.getText().trim().isEmpty() ||
                                departureDateField.getText().trim().isEmpty() ||
                                departureTimeField.getText().trim().isEmpty() ||
                                arrivalDateField.getText().trim().isEmpty() ||
                                arrivalTimeField.getText().trim().isEmpty() ||
                                aircraftTypeField.getText().trim().isEmpty() ||
                                fuelCapacityField.getText().trim().isEmpty() ||
                                currentFuelField.getText().trim().isEmpty()) {
                                
                                JOptionPane.showMessageDialog(dialog, "All fields are required", "Validation Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            
                            try {
                                double fuelCapacity = Double.parseDouble(fuelCapacityField.getText().trim());
                                double currentFuel = Double.parseDouble(currentFuelField.getText().trim());
                                
                                if (fuelCapacity <= 0 || currentFuel < 0) {
                                    JOptionPane.showMessageDialog(dialog, "Fuel values must be positive", "Validation Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                
                                if (currentFuel > fuelCapacity) {
                                    JOptionPane.showMessageDialog(dialog, "Current fuel cannot exceed capacity", "Validation Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                
                                // Parse dates
                                String departureDateTime = departureDateField.getText().trim() + " " + departureTimeField.getText().trim() + ":00";
                                String arrivalDateTime = arrivalDateField.getText().trim() + " " + arrivalTimeField.getText().trim() + ":00";
                                
                                SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                Date departureDate = dateFormat2.parse(departureDateTime);
                                Date arrivalDate = dateFormat2.parse(arrivalDateTime);
                                
                                if (arrivalDate.before(departureDate)) {
                                    JOptionPane.showMessageDialog(dialog, "Arrival time cannot be before departure time", "Validation Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                
                                // Update database
                                try (Connection conn2 = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                                    String updateQuery = "UPDATE flights SET flight_number = ?, airline = ?, origin = ?, destination = ?, " +
                                                        "departure_time = ?, arrival_time = ?, aircraft_type = ?, fuel_capacity = ?, " +
                                                        "current_fuel_level = ?, status = ? WHERE flight_id = ?";
                                    
                                    try (PreparedStatement updateStmt = conn2.prepareStatement(updateQuery)) {
                                        updateStmt.setString(1, flightNumberField.getText().trim());
                                        updateStmt.setString(2, airlineField.getText().trim());
                                        updateStmt.setString(3, originField.getText().trim());
                                        updateStmt.setString(4, destinationField.getText().trim());
                                        updateStmt.setTimestamp(5, new Timestamp(departureDate.getTime()));
                                        updateStmt.setTimestamp(6, new Timestamp(arrivalDate.getTime()));
                                        updateStmt.setString(7, aircraftTypeField.getText().trim());
                                        updateStmt.setDouble(8, fuelCapacity);
                                        updateStmt.setDouble(9, currentFuel);
                                        updateStmt.setString(10, statusComboBox.getSelectedItem().toString());
                                        updateStmt.setInt(11, flightId);
                                        
                                        updateStmt.executeUpdate();
                                        
                                        // Log the action
                                        logAction(flightId, "Info", "Flight updated: " + flightNumberField.getText().trim());
                                        
                                        JOptionPane.showMessageDialog(dialog, "Flight updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                                        dialog.dispose();
                                        loadFlightsData();
                                        
                                        // Check for potential crashes with the updated flight
                                        detectPotentialCrashes();
                                    }
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                    JOptionPane.showMessageDialog(dialog, "Error updating flight: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                                }
                                
                            } catch (NumberFormatException ex) {
                                JOptionPane.showMessageDialog(dialog, "Invalid number format for fuel values", "Validation Error", JOptionPane.ERROR_MESSAGE);
                            } catch (ParseException ex) {
                                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD for date and HH:MM for time", "Validation Error", JOptionPane.ERROR_MESSAGE);
                            }
                        });
                        
                        cancelButton.addActionListener(e -> dialog.dispose());
                        
                        buttonPanel.add(saveButton);
                        buttonPanel.add(cancelButton);
                        
                        dialog.add(buttonPanel, BorderLayout.SOUTH);
                        dialog.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(mainFrame, "Flight not found", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error loading flight data: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedFlight() {
        int selectedRow = flightsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a flight to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int flightId = Integer.parseInt(flightsTable.getValueAt(selectedRow, 0).toString());
        String flightNumber = flightsTable.getValueAt(selectedRow, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(mainFrame, 
            "Are you sure you want to delete flight " + flightNumber + "?", 
            "Confirm Deletion", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String query = "DELETE FROM flights WHERE flight_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setInt(1, flightId);
                    int rowsAffected = stmt.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        // Log the action
                        logAction(0, "Info", "Flight deleted: " + flightNumber);
                        
                        JOptionPane.showMessageDialog(mainFrame, "Flight deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadFlightsData();
                    } else {
                        JOptionPane.showMessageDialog(mainFrame, "Failed to delete flight", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(mainFrame, "Error deleting flight: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void refreshTrafficData() {
        try {
            if (trafficTableModel == null || trafficAlertsListModel == null) {
                return; // Components not initialized yet
            }
            
            trafficTableModel.setRowCount(0);
            
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String query = "SELECT flight_number, status, origin, destination, departure_time, arrival_time FROM flights " +
                              "WHERE status IN ('Scheduled', 'In Air', 'Delayed') ORDER BY arrival_time";
                
                try (PreparedStatement stmt = conn.prepareStatement(query);
                     ResultSet rs = stmt.executeQuery()) {
                    
                    while (rs.next()) {
                        String flightNumber = rs.getString("flight_number");
                        String status = rs.getString("status");
                        String origin = rs.getString("origin");
                        String destination = rs.getString("destination");
                        Timestamp departureTime = rs.getTimestamp("departure_time");
                        Timestamp arrivalTime = rs.getTimestamp("arrival_time");
                        
                        // Determine clearance status
                        String clearanceStatus = "Pending";
                        if (status.equals("In Air")) {
                            // Check if there are other flights landing at the same destination within 15 minutes
                            boolean canLand = canFlightLand(conn, flightNumber, destination, arrivalTime);
                            clearanceStatus = canLand ? "Clear to Land" : "Wait for Clearance";
                        }
                        
                        trafficTableModel.addRow(new Object[]{
                            flightNumber,
                            status,
                            origin,
                            destination,
                            departureTime,
                            arrivalTime,
                            clearanceStatus
                        });
                    }
                }
                
                // Update alerts
                trafficAlertsListModel.clear();
                
                // Check for potential crashes
                // Set font bigger at initialization (recommended)
trafficAlertsList.setFont(new Font("Arial", Font.BOLD, 18));

// Then your existing logic remains the same
int crashes = detectPotentialCrashes();
if (crashes > 0) {
    trafficAlertsListModel.addElement("[WARNING] Detected " + crashes + " potential crash scenarios");
}

// Check for low fuel
// Your SQL logic remains unchanged
String lowFuelQuery = "SELECT flight_number, current_fuel_level FROM flights WHERE current_fuel_level < ? AND status = 'In Air'";
try (PreparedStatement stmt = conn.prepareStatement(lowFuelQuery)) {
    stmt.setDouble(1, FUEL_CRITICAL_LEVEL);
    try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
            String flightNumber = rs.getString("flight_number");
            double fuelLevel = rs.getDouble("current_fuel_level");
            trafficAlertsListModel.addElement("[CRITICAL] Low fuel alert for flight " + flightNumber + " (" + fuelLevel + " L)");
        }
    }
}
JList<String> trafficAlertsList = new JList<>(trafficAlertsListModel);

// Set a custom font (e.g., Courier New, size 20, bold)
Font customFont = new Font("Courier New", Font.BOLD, 20);
trafficAlertsList.setFont(customFont);


                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(mainFrame, "Error refreshing traffic data: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error in refreshTrafficData: " + e.getMessage());
        }
    }
    
    private boolean canFlightLand(Connection conn, String flightNumber, String destination, Timestamp arrivalTime) throws SQLException {
        // Check if there are other flights landing at the same destination within 15 minutes
        String query = "SELECT COUNT(*) FROM flights " +
                      "WHERE flight_number != ? AND destination = ? AND status IN ('Scheduled', 'In Air', 'Delayed') " +
                      "AND ABS(TIMESTAMPDIFF(MINUTE, arrival_time, ?)) < ? " +
                      "AND arrival_time < ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, flightNumber);
            stmt.setString(2, destination);
            stmt.setTimestamp(3, arrivalTime);
            stmt.setInt(4, CRASH_TIME_THRESHOLD);
            stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
            }
        }
        
        return true;
    }
    
    private void clearFlightForLanding(String flightNumber) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Check if the flight can land
            String query = "SELECT destination, arrival_time FROM flights WHERE flight_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, flightNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String destination = rs.getString("destination");
                        Timestamp arrivalTime = rs.getTimestamp("arrival_time");
                        
                        boolean canLand = canFlightLand(conn, flightNumber, destination, arrivalTime);
                        
                        if (canLand) {
                            // Log the action
                            logAction(0, "Info", "Flight " + flightNumber + " cleared for landing at " + destination);
                            
                            JOptionPane.showMessageDialog(mainFrame, 
                                "Flight " + flightNumber + " is cleared for landing at " + destination, 
                                "Landing Clearance", 
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(mainFrame, 
                                "Cannot clear flight " + flightNumber + " for landing. Another flight is scheduled to land at " + destination + " within 15 minutes.", 
                                "Landing Clearance Denied", 
                                JOptionPane.WARNING_MESSAGE);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error processing landing clearance: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void holdFlightPosition(String flightNumber) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Update flight status to delayed
            String query = "UPDATE flights SET status = 'Delayed' WHERE flight_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, flightNumber);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    // Log the action
                    logAction(0, "Warning", "Flight " + flightNumber + " instructed to hold position");
                    
                    JOptionPane.showMessageDialog(mainFrame, 
                        "Flight " + flightNumber + " has been instructed to hold position and marked as delayed", 
                        "Hold Position", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    refreshTrafficData();
                } else {
                    JOptionPane.showMessageDialog(mainFrame, "Failed to update flight status", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error processing hold position: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initiateEmergencyLanding(String flightNumber) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Get flight details
            String query = "SELECT * FROM flights WHERE flight_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, flightNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        // Get emergency landing locations
                        String locationsQuery = "SELECT * FROM emergency_landing_locations WHERE is_available = true";
                        try (PreparedStatement locStmt = conn.prepareStatement(locationsQuery);
                             ResultSet locRs = locStmt.executeQuery()) {
                            
                            StringBuilder message = new StringBuilder();
                            message.append("Emergency landing initiated for flight ").append(flightNumber).append("\n\n");
                            message.append("Available emergency landing locations:\n");
                            
                            int count = 0;
                            while (locRs.next()) {
                                count++;
                                message.append(count).append(". ").append(locRs.getString("location_name"))
                                       .append(" (Runway length: ").append(locRs.getInt("runway_length")).append("m)\n");
                            }
                            
                            if (count == 0) {
                                message.append("No emergency landing locations available!");
                            }
                            
                            // Log the action
                            logAction(0, "Error", "Emergency landing initiated for flight " + flightNumber);
                            
                            // Update flight status
                            String updateQuery = "UPDATE flights SET status = 'Delayed' WHERE flight_number = ?";
                            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                                updateStmt.setString(1, flightNumber);
                                updateStmt.executeUpdate();
                            }
                            
                            JOptionPane.showMessageDialog(mainFrame, 
                                message.toString(), 
                                "Emergency Landing", 
                                JOptionPane.WARNING_MESSAGE);
                            
                            refreshTrafficData();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error initiating emergency landing: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int detectPotentialCrashes() {
        int crashCount = 0;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Get all active flights
            String query = "SELECT f1.flight_id, f1.flight_number, f1.destination, f1.departure_time, f1.arrival_time " +
                          "FROM flights f1 " +
                          "WHERE f1.status IN ('Scheduled', 'In Air', 'Delayed')";
            
            List<Flight> flights = new ArrayList<>();
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    Flight flight = new Flight();
                    flight.id = rs.getInt("flight_id");
                    flight.flightNumber = rs.getString("flight_number");
                    flight.destination = rs.getString("destination");
                    flight.departureTime = rs.getTimestamp("departure_time");
                    flight.arrivalTime = rs.getTimestamp("arrival_time");
                    flights.add(flight);
                }
            }
            
            // Check for potential crashes
            for (int i = 0; i < flights.size(); i++) {
                for (int j = i + 1; j < flights.size(); j++) {
                    Flight flight1 = flights.get(i);
                    Flight flight2 = flights.get(j);
                    
                    // Check if flights have the same destination and arrival times are within threshold
                    if (flight1.destination.equals(flight2.destination)) {
                        long timeDiff = Math.abs(flight1.arrivalTime.getTime() - flight2.arrivalTime.getTime());
                        long minutesDiff = timeDiff / (60   - flight2.arrivalTime.getTime());
                        
                        if (minutesDiff < CRASH_TIME_THRESHOLD) {
                            crashCount++;
                            
                            // Log the potential crash
                            String message = "Potential crash detected between flights " + flight1.flightNumber + 
                                           " and " + flight2.flightNumber + " at " + flight1.destination;
                            logAction(0, "Warning", message);
                            
                            // Reschedule one of the flights by adding 5 minutes to departure and arrival times
                            String updateQuery = "UPDATE flights SET departure_time = DATE_ADD(departure_time, INTERVAL 5 MINUTE), " +
                                               "arrival_time = DATE_ADD(arrival_time, INTERVAL 5 MINUTE) " +
                                               "WHERE flight_id = ?";
                            
                            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                                // Reschedule the second flight
                                updateStmt.setInt(1, flight2.id);
                                updateStmt.executeUpdate();
                                
                                // Log the rescheduling
                                logAction(flight2.id, "Warning", "Flight " + flight2.flightNumber + " rescheduled to avoid potential crash");
                            }
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error detecting potential crashes: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        
        return crashCount;
    }
    
    private void refreshFuelData() {
        try {
            if (fuelTableModel == null || fuelAlertsListModel == null) {
                return; // Components not initialized yet
            }
            
            fuelTableModel.setRowCount(0);
            
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String query = "SELECT flight_number, aircraft_type, fuel_capacity, current_fuel_level, status FROM flights " +
                              "ORDER BY current_fuel_level / fuel_capacity ASC";
                
                try (PreparedStatement stmt = conn.prepareStatement(query);
                     ResultSet rs = stmt.executeQuery()) {
                    
                    while (rs.next()) {
                        String flightNumber = rs.getString("flight_number");
                        String aircraftType = rs.getString("aircraft_type");
                        double fuelCapacity = rs.getDouble("fuel_capacity");
                        double currentFuel = rs.getDouble("current_fuel_level");
                        String status = rs.getString("status");
                        
                        double fuelPercentage = (currentFuel / fuelCapacity) * 100;
                        
                        // Estimate range based on fuel (simplified calculation)
                        double estimatedRange = currentFuel * 0.5; // Assuming 0.5 km per liter of fuel
                        
                        fuelTableModel.addRow(new Object[]{
                            flightNumber,
                            aircraftType,
                            fuelCapacity,
                            currentFuel,
                            String.format("%.1f%%", fuelPercentage),
                            status,
                            String.format("%.1f", estimatedRange)
                        });
                    }
                }
                
                // Update alerts
                fuelAlertsListModel.clear();
                
                // Check for low fuel
                String lowFuelQuery = "SELECT flight_number, current_fuel_level, fuel_capacity FROM flights WHERE current_fuel_level < ? AND status = 'In Air'";
                try (PreparedStatement stmt = conn.prepareStatement(lowFuelQuery)) {
                    stmt.setDouble(1, FUEL_CRITICAL_LEVEL);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            String flightNumber = rs.getString("flight_number");
                            double fuelLevel = rs.getDouble("current_fuel_level");
                            double fuelCapacity = rs.getDouble("fuel_capacity");
                            double percentage = (fuelLevel / fuelCapacity) * 100;
                            
                            fuelAlertsListModel.addElement("[CRITICAL] Low fuel alert for flight " + flightNumber + 
                                                          " (" + fuelLevel + " L, " + String.format("%.1f", percentage) + "%)");
                        }
                    }
                }
                
                // Check for potential fuel leaks (simplified detection)
                String potentialLeakQuery = "SELECT flight_number, current_fuel_level, fuel_capacity FROM flights " +
                                           "WHERE current_fuel_level < fuel_capacity * 0.5 AND status = 'In Air'";
                try (PreparedStatement stmt = conn.prepareStatement(potentialLeakQuery);
                     ResultSet rs = stmt.executeQuery()) {
                    
                    while (rs.next()) {
                        String flightNumber = rs.getString("flight_number");
                        double fuelLevel = rs.getDouble("current_fuel_level");
                        double fuelCapacity = rs.getDouble("fuel_capacity");
                        double percentage = (fuelLevel / fuelCapacity) * 100;
                        
                        fuelAlertsListModel.addElement("[WARNING] Potential fuel leak for flight " + flightNumber + 
                                                      " (" + fuelLevel + " L, " + String.format("%.1f", percentage) + "%)");
                    }
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(mainFrame, "Error refreshing fuel data: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error in refreshFuelData: " + e.getMessage());
        }
    }
    
    private void updateFuelLevel(String flightNumber) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Get current fuel level
            String query = "SELECT current_fuel_level, fuel_capacity FROM flights WHERE flight_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, flightNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        double currentFuel = rs.getDouble("current_fuel_level");
                        double fuelCapacity = rs.getDouble("fuel_capacity");
                        
                        // Show dialog to update fuel level
                        String input = JOptionPane.showInputDialog(mainFrame, 
                            "Current fuel level: " + currentFuel + " L\n" +
                            "Fuel capacity: " + fuelCapacity + " L\n\n" +
                            "Enter new fuel level (in liters):", 
                            currentFuel);
                        
                        if (input != null && !input.trim().isEmpty()) {
                            try {
                                double newFuelLevel = Double.parseDouble(input.trim());
                                
                                if (newFuelLevel < 0) {
                                    JOptionPane.showMessageDialog(mainFrame, "Fuel level cannot be negative", "Validation Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                
                                if (newFuelLevel > fuelCapacity) {
                                    JOptionPane.showMessageDialog(mainFrame, "Fuel level cannot exceed capacity", "Validation Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                
                                // Update fuel level
                                String updateQuery = "UPDATE flights SET current_fuel_level = ? WHERE flight_number = ?";
                                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                                    updateStmt.setDouble(1, newFuelLevel);
                                    updateStmt.setString(2, flightNumber);
                                    updateStmt.executeUpdate();
                                    
                                    // Log the action
                                    logAction(0, "Info", "Fuel level updated for flight " + flightNumber + " to " + newFuelLevel + " L");
                                    
                                    JOptionPane.showMessageDialog(mainFrame, "Fuel level updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                                    refreshFuelData();
                                }
                                
                            } catch (NumberFormatException e) {
                                JOptionPane.showMessageDialog(mainFrame, "Invalid number format", "Validation Error", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error updating fuel level: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void detectFuelLeaks() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Simplified fuel leak detection
            // In a real system, this would involve more complex calculations based on flight time, fuel consumption rate, etc.
            String query = "SELECT flight_id, flight_number, current_fuel_level, fuel_capacity FROM flights " +
                          "WHERE current_fuel_level < fuel_capacity * 0.5 AND status = 'In Air'";
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                int leakCount = 0;
                StringBuilder message = new StringBuilder("Potential fuel leaks detected:\n\n");
                
                while (rs.next()) {
                    leakCount++;
                    int flightId = rs.getInt("flight_id");
                    String flightNumber = rs.getString("flight_number");
                    double currentFuel = rs.getDouble("current_fuel_level");
                    double fuelCapacity = rs.getDouble("fuel_capacity");
                    double percentage = (currentFuel / fuelCapacity) * 100;
                    
                    message.append(leakCount).append(". Flight ").append(flightNumber)
                           .append(" (").append(currentFuel).append(" L, ")
                           .append(String.format("%.1f", percentage)).append("%)\n");
                    
                    // Log the potential leak
                    logAction(flightId, "Warning", "Potential fuel leak detected for flight " + flightNumber);
                }
                
                if (leakCount > 0) {
                    JOptionPane.showMessageDialog(mainFrame, 
                        message.toString(), 
                        "Fuel Leak Detection", 
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(mainFrame, 
                        "No potential fuel leaks detected", 
                        "Fuel Leak Detection", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error detecting fuel leaks: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showEmergencyLandingOptions(String flightNumber) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Get flight details
            String flightQuery = "SELECT * FROM flights WHERE flight_number = ?";
            try (PreparedStatement flightStmt = conn.prepareStatement(flightQuery)) {
                flightStmt.setString(1, flightNumber);
                try (ResultSet flightRs = flightStmt.executeQuery()) {
                    if (flightRs.next()) {
                        double currentFuel = flightRs.getDouble("current_fuel_level");
                        
                        // Get emergency landing locations
                        String locationsQuery = "SELECT * FROM emergency_landing_locations WHERE is_available = true";
                        try (PreparedStatement locStmt = conn.prepareStatement(locationsQuery);
                             ResultSet locRs = locStmt.executeQuery()) {
                            
                            StringBuilder message = new StringBuilder();
                            message.append("Emergency landing options for flight ").append(flightNumber).append("\n");
                            message.append("Current fuel level: ").append(currentFuel).append(" L\n\n");
                            message.append("Available emergency landing locations:\n");
                            
                            int count = 0;
                            while (locRs.next()) {
                                count++;
                                message.append(count).append(". ").append(locRs.getString("location_name"))
                                       .append(" (Runway length: ").append(locRs.getInt("runway_length")).append("m)\n");
                            }
                            
                            if (count == 0) {
                                message.append("No emergency landing locations available!");
                            }
                            
                            // Log the action
                            logAction(0, "Info", "Emergency landing options requested for flight " + flightNumber);
                            
                            JOptionPane.showMessageDialog(mainFrame, 
                                message.toString(), 
                                "Emergency Landing Options", 
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error retrieving emergency landing options: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void logAction(int flightId, String logType, String message) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "INSERT INTO flight_logs (flight_id, log_type, message) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                if (flightId > 0) {
                    stmt.setInt(1, flightId);
                } else {
                    stmt.setNull(1, java.sql.Types.INTEGER);
                }
                stmt.setString(2, logType);
                stmt.setString(3, message);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Don't show error message for logging failures to avoid cascading dialogs
            System.err.println("Error logging action: " + e.getMessage());
        }
    }
    
    private void startRefreshTimer() {
        stopRefreshTimer(); // Stop any existing scheduler
        
        scheduler = Executors.newScheduledThreadPool(1);
        
        // Create a runnable task for refreshing data
        Runnable refreshTask = () -> {
            SwingUtilities.invokeLater(() -> {
                try {
                    refreshDashboard();
                    if (tabbedPane != null) {
                        int selectedTab = tabbedPane.getSelectedIndex();
                        if (selectedTab == 1) {
                            loadFlightsData();
                        } else if (selectedTab == 2) {
                            refreshTrafficData();
                        } else if (selectedTab == 3) {
                            refreshFuelData();
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error in refresh task: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        };
        
        // Schedule the task to run every 30 seconds with a 1-second initial delay
        this.refreshTask = scheduler.scheduleAtFixedRate(refreshTask, 1, 30, TimeUnit.SECONDS);
    }
    
    private void stopRefreshTimer() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            scheduler = null;
            refreshTask = null;
        }
    }
    
    // Helper class for flight data
    private static class Flight {
        int id;
        String flightNumber;
        String destination;
        Timestamp departureTime;
        Timestamp arrivalTime;
    }
    
    // Custom cell renderer for alerts
    // Custom ListCellRenderer for displaying alerts with bigger font
private static class AlertCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        
        if (value != null) {
            String text = value.toString();
            if (text.contains("[CRITICAL]")) {
                setForeground(Color.RED);
                setFont(getFont().deriveFont(Font.BOLD, 15));  // Increase font size for critical alerts
            } else if (text.contains("[WARNING]")) {
                setForeground(new Color(255, 140, 0));  // Orange
                setFont(getFont().deriveFont(Font.BOLD, 15));  // Increase font size for warnings
            } else {
                setForeground(list.getForeground());
                setFont(getFont().deriveFont(Font.PLAIN, 1));  // Default size for other alerts
            }
        }
        
        return c;
    }
}

    
    public static void main(String[] args) {
        // Load JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found. Please add the MySQL Connector/J to your classpath.", "Driver Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Create database and tables if they don't exist
        try (Connection conn = DriverManager.getConnection(DB_URL.replace("/air_traffic_management", ""), DB_USER, DB_PASSWORD)) {
            try (Statement stmt = conn.createStatement()) {
                // Create database
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS air_traffic_management");
                
                // Use database
                stmt.executeUpdate("USE air_traffic_management");
                
                // Create flights table
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS flights (" +
                                  "flight_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                  "flight_number VARCHAR(10) NOT NULL UNIQUE, " +
                                  "airline VARCHAR(50) NOT NULL, " +
                                  "origin VARCHAR(50) NOT NULL, " +
                                  "destination VARCHAR(50) NOT NULL, " +
                                  "departure_time DATETIME NOT NULL, " +
                                  "arrival_time DATETIME NOT NULL, " +
                                  "aircraft_type VARCHAR(50) NOT NULL, " +
                                  "fuel_capacity DOUBLE NOT NULL, " +
                                  "current_fuel_level DOUBLE NOT NULL, " +
                                  "status ENUM('Scheduled', 'In Air', 'Landed', 'Delayed', 'Cancelled') DEFAULT 'Scheduled', " +
                                  "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                  "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)");
                
                // Create emergency_landing_locations table
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS emergency_landing_locations (" +
                                  "location_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                  "location_name VARCHAR(50) NOT NULL, " +
                                  "latitude DOUBLE NOT NULL, " +
                                  "longitude DOUBLE NOT NULL, " +
                                  "runway_length INT NOT NULL, " +
                                  "is_available BOOLEAN DEFAULT TRUE)");
                
                // Create flight_logs table
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS flight_logs (" +
                                  "log_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                  "flight_id INT, " +
                                  "log_type ENUM('System', 'Warning', 'Error', 'Info') NOT NULL, " +
                                  "message TEXT NOT NULL, " +
                                  "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                  "FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE)");
                
                // Check if emergency landing locations exist
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM emergency_landing_locations")) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        // Insert sample emergency landing locations
                        stmt.executeUpdate("INSERT INTO emergency_landing_locations (location_name, latitude, longitude, runway_length, is_available) VALUES " +
                                          "('Emergency Airfield Alpha', 40.7128, -74.0060, 8000, true), " +
                                          "('Emergency Airfield Beta', 34.0522, -118.2437, 7500, true), " +
                                          "('Emergency Airfield Gamma', 41.8781, -87.6298, 9000, true), " +
                                          "('Emergency Airfield Delta', 29.7604, -95.3698, 8500, true), " +
                                          "('Emergency Airfield Epsilon', 39.9526, -75.1652, 7000, true)");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error initializing database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Start the application
        SwingUtilities.invokeLater(() -> new AirTrafficManagementSystem());
    }
}
