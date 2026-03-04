public class Room {
    private int roomNumber;
    private RoomType roomType;
    private boolean isAvailable;
    
    public Room(int roomNumber, RoomType roomType) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.isAvailable = true;
    }
    
    public int getRoomNumber() {
        return roomNumber;
    }
    
    public RoomType getRoomType() {
        return roomType;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    public double getPricePerNight() {
        return roomType.getPricePerNight();
    }
    
    @Override
    public String toString() {
        return "Room #" + roomNumber + " | " + roomType.name() + 
               " | $" + getPricePerNight() + "/night | " + 
               (isAvailable ? "Available" : "Occupied");
    }
}
