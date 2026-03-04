import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private String reservationId;
    private Customer customer;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalAmount;
    private boolean isPaid;
    
    public Reservation(String reservationId, Customer customer, Room room, 
                      LocalDate checkInDate, LocalDate checkOutDate) {
        this.reservationId = reservationId;
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.isPaid = false;
        calculateTotalAmount();
    }
    
    private void calculateTotalAmount() {
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        this.totalAmount = nights * room.getPricePerNight();
    }
    
    public String getReservationId() {
        return reservationId;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public Room getRoom() {
        return room;
    }
    
    public LocalDate getCheckInDate() {
        return checkInDate;
    }
    
    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public boolean isPaid() {
        return isPaid;
    }
    
    public void markAsPaid() {
        this.isPaid = true;
    }
    
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }
    
    @Override
    public String toString() {
        return "\n========== RESERVATION DETAILS ==========\n" +
               "Reservation ID: " + reservationId + "\n" +
               "Customer: " + customer.getName() + " (ID: " + customer.getCustomerId() + ")\n" +
               "Room: #" + room.getRoomNumber() + " (" + room.getRoomType().name() + ")\n" +
               "Check-in: " + checkInDate + "\n" +
               "Check-out: " + checkOutDate + "\n" +
               "Nights: " + getNumberOfNights() + "\n" +
               "Total Amount: $" + String.format("%.2f", totalAmount) + "\n" +
               "Payment Status: " + (isPaid ? "PAID" : "PENDING") + "\n" +
               "========================================";
    }
    
    public String toFileString() {
        return reservationId + "," + customer.getCustomerId() + "," + 
               room.getRoomNumber() + "," + checkInDate + "," + 
               checkOutDate + "," + totalAmount + "," + isPaid;
    }
}
