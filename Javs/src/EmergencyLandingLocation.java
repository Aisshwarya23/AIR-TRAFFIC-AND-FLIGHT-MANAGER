public class EmergencyLandingLocation {
    private int locationId;
    private String locationName;
    private double latitude;
    private double longitude;
    private int runwayLength;
    private boolean isAvailable;
    
    // Constructors
    public EmergencyLandingLocation() {
    }
    
    public EmergencyLandingLocation(String locationName, double latitude, double longitude, int runwayLength, boolean isAvailable) {
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.runwayLength = runwayLength;
        this.isAvailable = isAvailable;
    }
    
    // Getters and Setters
    public int getLocationId() {
        return locationId;
    }
    
    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }
    
    public String getLocationName() {
        return locationName;
    }
    
    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }
    
    public double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public int getRunwayLength() {
        return runwayLength;
    }
    
    public void setRunwayLength(int runwayLength) {
        this.runwayLength = runwayLength;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    @Override
    public String toString() {
        return locationName + " (Runway: " + runwayLength + "m)";
    }
}
