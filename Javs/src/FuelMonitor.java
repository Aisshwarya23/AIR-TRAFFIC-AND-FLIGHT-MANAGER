import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuelMonitor {
    private static final double FUEL_CRITICAL_LEVEL = 300.0; // Critical fuel level in liters
    
    // Get flights with low fuel
    public static List<Flight> getLowFuelFlights() {
        List<Flight> flights = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            String query = "SELECT * FROM flights WHERE current_fuel_level < ? AND status = 'In Air'";
            
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setDouble(1, FUEL_CRITICAL_LEVEL);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Flight flight = new Flight();
                        flight.setFlightId(rs.getInt("flight_id"));
                        flight.setFlightNumber(rs.getString("flight_number"));
                        flight.setAirline(rs.getString("airline"));
                        flight.setOrigin(rs.getString("origin"));
                        flight.setDestination(rs.getString("destination"));
                        flight.setDepartureTime(rs.getTimestamp("departure_time"));
                        flight.setArrivalTime(rs.getTimestamp("arrival_time"));
                        flight.setAircraftType(rs.getString("aircraft_type"));
                        flight.setFuelCapacity(rs.getDouble("fuel_capacity"));
                        flight.setCurrentFuelLevel(rs.getDouble("current_fuel_level"));
                        flight.setStatus(rs.getString("status"));
                        
                        flights.add(flight);
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return flights;
    }
    
    // Detect potential fuel leaks
    public static List<Flight> detectFuelLeaks() {
        List<Flight> flights = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            // Simplified fuel leak detection
            // In a real system, this would involve more complex calculations based on flight time, fuel consumption rate, etc.
            String query = "SELECT * FROM flights WHERE current_fuel_level < fuel_capacity * 0.5 AND status = 'In Air'";
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    Flight flight = new Flight();
                    flight.setFlightId(rs.getInt("flight_id"));
                    flight.setFlightNumber(rs.getString("flight_number"));
                    flight.setAirline(rs.getString("airline"));
                    flight.setOrigin(rs.getString("origin"));
                    flight.setDestination(rs.getString("destination"));
                    flight.setDepartureTime(rs.getTimestamp("departure_time"));
                    flight.setArrivalTime(rs.getTimestamp("arrival_time"));
                    flight.setAircraftType(rs.getString("aircraft_type"));
                    flight.setFuelCapacity(rs.getDouble("fuel_capacity"));
                    flight.setCurrentFuelLevel(rs.getDouble("current_fuel_level"));
                    flight.setStatus(rs.getString("status"));
                    
                    // Log the potential leak
                    LogManager.logAction(flight.getFlightId(), "Warning", "Potential fuel leak detected for flight " + flight.getFlightNumber());
                    
                    flights.add(flight);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return flights;
    }
    
    // Update fuel level for a flight
    public static boolean updateFuelLevel(String flightNumber, double newFuelLevel) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            String query = "UPDATE flights SET current_fuel_level = ? WHERE flight_number = ?";
            
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setDouble(1, newFuelLevel);
                stmt.setString(2, flightNumber);
                
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    // Log the action
                    LogManager.logAction(0, "Info", "Fuel level updated for flight " + flightNumber + " to " + newFuelLevel + " L");
                    return true;
                }
                
                return false;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
