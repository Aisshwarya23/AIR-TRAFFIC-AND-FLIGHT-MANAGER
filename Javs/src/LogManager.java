import java.sql.*;

public class LogManager {
    // Log an action
    public static void logAction(int flightId, String logType, String message) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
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
    
    // Get recent logs
    public static ResultSet getRecentLogs(int limit) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String query = "SELECT created_at, log_type, message FROM flight_logs ORDER BY created_at DESC LIMIT ?";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, limit);
            
            return stmt.executeQuery();
            
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
