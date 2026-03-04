public enum RoomType {
    STANDARD(100.0, "Standard Room with basic amenities"),
    DELUXE(200.0, "Deluxe Room with premium amenities"),
    SUITE(350.0, "Luxury Suite with living area and premium services");
    
    private final double pricePerNight;
    private final String description;
    
    RoomType(double pricePerNight, String description) {
        this.pricePerNight = pricePerNight;
        this.description = description;
    }
    
    public double getPricePerNight() {
        return pricePerNight;
    }
    
    public String getDescription() {
        return description;
    }
}
