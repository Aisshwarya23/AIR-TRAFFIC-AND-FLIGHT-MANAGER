import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrafficController {
    private static final int CRASH_TIME_THRESHOLD = 15; // Time threshold in minutes for potential crashes
    
    // Check if a flight can land
    public static boolean canFlightLand(String flightNumber, String destination, Timestamp arrivalTime) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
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
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Clear a flight for landing
    public static boolean clearFlightForLanding(String flightNumber) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            // Get flight details
            String query = "SELECT destination, arrival_time FROM flights WHERE flight_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, flightNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String destination = rs.getString("destination");
                        Timestamp arrivalTime = rs.getTimestamp("arrival_time");
                        
                        boolean canLand = canFlightLand(flightNumber, destination, arrivalTime);
                        
                        if (canLand) {
                            // Log the action
                            LogManager.logAction(0, "Info", "Flight " + flightNumber + " cleared for landing at " + destination);
                            return true;
                        }
                    }
                }
            }
            
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Hold a flight's position
    public static boolean holdFlightPosition(String flightNumber) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            // Update flight status to delayed
            String query = "UPDATE flights SET status = 'Delayed' WHERE flight_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, flightNumber);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    // Log the action
                    LogManager.logAction(0, "Warning", "Flight " + flightNumber + " instructed to hold position");
                    return true;
                }
                
                return false;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Detect potential crashes
    public static int detectPotentialCrashes() {
        int crashCount = 0;
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            // Get all active flights
            String query = "SELECT f1.flight_id, f1.flight_number, f1.destination, f1.departure_time, f1.arrival_time " +
                          "FROM flights f1 " +
                          "WHERE f1.status IN ('Scheduled', 'In Air', 'Delayed')";
            
            List<Flight> flights = new ArrayList<>();
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    Flight flight = new Flight();
                    flight.setFlightId(rs.getInt("flight_id"));
                    flight.setFlightNumber(rs.getString("flight_number"));
                    flight.setDestination(rs.getString("destination"));
                    flight.setDepartureTime(rs.getTimestamp("departure_time"));
                    flight.setArrivalTime(rs.getTimestamp("arrival_time"));
                    flights.add(flight);
                }
            }
            
            // Check for potential crashes
            for (int i = 0; i < flights.size(); i++) {
                for (int j = i + 1; j < flights.size(); j++) {
                    Flight flight1 = flights.get(i);
                    Flight flight2 = flights.get(j);
                    
                    // Check if flights have the same destination and arrival times are within threshold
                    if (flight1.getDestination().equals(flight2.getDestination())) {
                        long timeDiff = Math.abs(flight1.getArrivalTime().getTime() - flight2.getArrivalTime().getTime());
                        long minutesDiff = timeDiff / (60 * 1000);
                        
                        if (minutesDiff < CRASH_TIME_THRESHOLD) {
                            crashCount++;
                            
                            // Log the potential crash
                            String message = "Potential crash detected between flights " + flight1.getFlightNumber() + 
                                           " and " + flight2.getFlightNumber() + " at " + flight1.getDestination();
                            LogManager.logAction(0, "Warning", message);
                            
                            // Reschedule one of the flights by adding 5 minutes to departure and arrival times
                            String updateQuery = "UPDATE flights SET departure_time = DATE_ADD(departure_time, INTERVAL 5 MINUTE), " +
                                               "arrival_time = DATE_ADD(arrival_time, INTERVAL 5 MINUTE) " +
                                               "WHERE flight_id = ?";
                            
                            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                                // Reschedule the second flight
                                updateStmt.setInt(1, flight2.getFlightId());
                                updateStmt.executeUpdate();
                                
                                // Log the rescheduling
                                LogManager.logAction(flight2.getFlightId(), "Warning", "Flight " + flight2.getFlightNumber() + " rescheduled to avoid potential crash");
                            }
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return crashCount;
    }
    
    // Get emergency landing locations
    public static List<EmergencyLandingLocation> getEmergencyLandingLocations() {
        List<EmergencyLandingLocation> locations = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            String query = "SELECT * FROM emergency_landing_locations WHERE is_available = true";
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    EmergencyLandingLocation location = new EmergencyLandingLocation();
                    location.setLocationId(rs.getInt("location_id"));
                    location.setLocationName(rs.getString("location_name"));
                    location.setLatitude(rs.getDouble("latitude"));
                    location.setLongitude(rs.getDouble("longitude"));
                    location.setRunwayLength(rs.getInt("runway_length"));
                    location.setAvailable(rs.getBoolean("is_available"));
                    
                    locations.add(location);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return locations;
    }
}
