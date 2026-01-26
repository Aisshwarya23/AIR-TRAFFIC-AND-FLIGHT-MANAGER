import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightManager {
    private static final double FUEL_CRITICAL_LEVEL = 300.0; // Critical fuel level in liters
    
    // Add a new flight
    public static boolean addFlight(Flight flight) {
        String query = "INSERT INTO flights (flight_number, airline, origin, destination, departure_time, arrival_time, " +
                      "aircraft_type, fuel_capacity, current_fuel_level, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getAirline());
            stmt.setString(3, flight.getOrigin());
            stmt.setString(4, flight.getDestination());
            stmt.setTimestamp(5, new Timestamp(flight.getDepartureTime().getTime()));
            stmt.setTimestamp(6, new Timestamp(flight.getArrivalTime().getTime()));
            stmt.setString(7, flight.getAircraftType());
            stmt.setDouble(8, flight.getFuelCapacity());
            stmt.setDouble(9, flight.getCurrentFuelLevel());
            stmt.setString(10, flight.getStatus());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Log the action
                LogManager.logAction(0, "Info", "New flight added: " + flight.getFlightNumber());
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Update an existing flight
    public static boolean updateFlight(Flight flight) {
        String query = "UPDATE flights SET flight_number = ?, airline = ?, origin = ?, destination = ?, " +
                      "departure_time = ?, arrival_time = ?, aircraft_type = ?, fuel_capacity = ?, " +
                      "current_fuel_level = ?, status = ? WHERE flight_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getAirline());
            stmt.setString(3, flight.getOrigin());
            stmt.setString(4, flight.getDestination());
            stmt.setTimestamp(5, new Timestamp(flight.getDepartureTime().getTime()));
            stmt.setTimestamp(6, new Timestamp(flight.getArrivalTime().getTime()));
            stmt.setString(7, flight.getAircraftType());
            stmt.setDouble(8, flight.getFuelCapacity());
            stmt.setDouble(9, flight.getCurrentFuelLevel());
            stmt.setString(10, flight.getStatus());
            stmt.setInt(11, flight.getFlightId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Log the action
                LogManager.logAction(flight.getFlightId(), "Info", "Flight updated: " + flight.getFlightNumber());
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete a flight
    public static boolean deleteFlight(int flightId, String flightNumber) {
        String query = "DELETE FROM flights WHERE flight_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, flightId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Log the action
                LogManager.logAction(0, "Info", "Flight deleted: " + flightNumber);
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all flights
    public static List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String query = "SELECT * FROM flights ORDER BY departure_time";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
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
                
                flights.add(flight);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return flights;
    }
    
    // Search flights by various criteria
    public static List<Flight> searchFlights(String column, String value) {
        List<Flight> flights = new ArrayList<>();
        String query = "SELECT * FROM flights WHERE " + column + " LIKE ? ORDER BY departure_time";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, "%" + value + "%");
            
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
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return flights;
    }
    
    // Get a specific flight by ID
    public static Flight getFlightById(int flightId) {
        String query = "SELECT * FROM flights WHERE flight_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, flightId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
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
                    
                    return flight;
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // Get flights with low fuel
    public static List<Flight> getLowFuelFlights() {
        List<Flight> flights = new ArrayList<>();
        String query = "SELECT * FROM flights WHERE current_fuel_level < ? AND status = 'In Air'";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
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
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return flights;
    }
    
    // Update fuel level for a flight
    public static boolean updateFuelLevel(String flightNumber, double newFuelLevel) {
        String query = "UPDATE flights SET current_fuel_level = ? WHERE flight_number = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setDouble(1, newFuelLevel);
            stmt.setString(2, flightNumber);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Log the action
                LogManager.logAction(0, "Info", "Fuel level updated for flight " + flightNumber + " to " + newFuelLevel + " L");
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
