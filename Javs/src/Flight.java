import java.util.Date;

public class Flight {
    private int flightId;
    private String flightNumber;
    private String airline;
    private String origin;
    private String destination;
    private Date departureTime;
    private Date arrivalTime;
    private String aircraftType;
    private double fuelCapacity;
    private double currentFuelLevel;
    private String status;
    
    // Constructors
    public Flight() {
    }
    
    public Flight(String flightNumber, String airline, String origin, String destination, 
                 Date departureTime, Date arrivalTime, String aircraftType, 
                 double fuelCapacity, double currentFuelLevel, String status) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.aircraftType = aircraftType;
        this.fuelCapacity = fuelCapacity;
        this.currentFuelLevel = currentFuelLevel;
        this.status = status;
    }
    
    // Getters and Setters
    public int getFlightId() {
        return flightId;
    }
    
    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }
    
    public String getFlightNumber() {
        return flightNumber;
    }
    
    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }
    
    public String getAirline() {
        return airline;
    }
    
    public void setAirline(String airline) {
        this.airline = airline;
    }
    
    public String getOrigin() {
        return origin;
    }
    
    public void setOrigin(String origin) {
        this.origin = origin;
    }
    
    public String getDestination() {
        return destination;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public Date getDepartureTime() {
        return departureTime;
    }
    
    public void setDepartureTime(Date departureTime) {
        this.departureTime = departureTime;
    }
    
    public Date getArrivalTime() {
        return arrivalTime;
    }
    
    public void setArrivalTime(Date arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    
    public String getAircraftType() {
        return aircraftType;
    }
    
    public void setAircraftType(String aircraftType) {
        this.aircraftType = aircraftType;
    }
    
    public double getFuelCapacity() {
        return fuelCapacity;
    }
    
    public void setFuelCapacity(double fuelCapacity) {
        this.fuelCapacity = fuelCapacity;
    }
    
    public double getCurrentFuelLevel() {
        return currentFuelLevel;
    }
    
    public void setCurrentFuelLevel(double currentFuelLevel) {
        this.currentFuelLevel = currentFuelLevel;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    // Calculate fuel percentage
    public double getFuelPercentage() {
        return (currentFuelLevel / fuelCapacity) * 100;
    }
    
    // Check if fuel is critical
    public boolean isFuelCritical() {
        return currentFuelLevel < 300.0 && "In Air".equals(status);
    }
    
    // Estimate range based on fuel (simplified calculation)
    public double getEstimatedRange() {
        return currentFuelLevel * 0.5; // Assuming 0.5 km per liter of fuel
    }
    
    @Override
    public String toString() {
        return "Flight [" + flightNumber + "] " + origin + " -> " + destination;
    }
}
