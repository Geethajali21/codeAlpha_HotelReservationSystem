import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.io.*;

public class Hotel {
    private String hotelName;
    private List<Room> rooms;
    private List<Customer> customers;
    private List<Reservation> reservations;
    private int nextReservationId;
    
    private static final String RESERVATIONS_FILE = "reservations.txt";
    private static final String CUSTOMERS_FILE = "customers.txt";
    
    public Hotel(String hotelName) {
        this.hotelName = hotelName;
        this.rooms = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.nextReservationId = 1;
        initializeRooms();
        loadData();
    }
    
    private void initializeRooms() {
        for (int i = 101; i <= 107; i++) {
            rooms.add(new Room(i, RoomType.STANDARD));
        }
        for (int i = 201; i <= 205; i++) {
            rooms.add(new Room(i, RoomType.DELUXE));
        }
        for (int i = 301; i <= 303; i++) {
            rooms.add(new Room(i, RoomType.SUITE));
        }
    }
    
    public List<Room> searchAvailableRooms(RoomType roomType) {
        return rooms.stream()
                .filter(room -> room.isAvailable() && 
                       (roomType == null || room.getRoomType() == roomType))
                .collect(Collectors.toList());
    }
    
    public List<Room> getAllAvailableRooms() {
        return searchAvailableRooms(null);
    }
    
    public Customer addCustomer(String name, String email, String phoneNumber) {
        String customerId = "CUST" + String.format("%04d", customers.size() + 1);
        Customer customer = new Customer(customerId, name, email, phoneNumber);
        customers.add(customer);
        saveCustomers();
        return customer;
    }
    
    public Customer findCustomerById(String customerId) {
        return customers.stream()
                .filter(c -> c.getCustomerId().equals(customerId))
                .findFirst()
                .orElse(null);
    }
    
    public Reservation bookRoom(Customer customer, int roomNumber, 
                               LocalDate checkIn, LocalDate checkOut) {
        Room room = findRoomByNumber(roomNumber);
        
        if (room == null) {
            System.out.println("Error: Room not found!");
            return null;
        }
        
        if (!room.isAvailable()) {
            System.out.println("Error: Room is not available!");
            return null;
        }
        
        if (checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now())) {
            System.out.println("Error: Invalid dates!");
            return null;
        }
        
        String reservationId = "RES" + String.format("%04d", nextReservationId++);
        Reservation reservation = new Reservation(reservationId, customer, room, 
                                                  checkIn, checkOut);
        
        room.setAvailable(false);
        reservations.add(reservation);
        saveReservations();
        
        System.out.println("\n[SUCCESS] Reservation successful!");
        return reservation;
    }
    
    public boolean cancelReservation(String reservationId) {
        Reservation reservation = findReservationById(reservationId);
        
        if (reservation == null) {
            System.out.println("Error: Reservation not found!");
            return false;
        }
        
        reservation.getRoom().setAvailable(true);
        reservations.remove(reservation);
        saveReservations();
        
        System.out.println("\n[SUCCESS] Reservation cancelled successfully!");
        return true;
    }
    
    public boolean processPayment(String reservationId) {
        Reservation reservation = findReservationById(reservationId);
        
        if (reservation == null) {
            System.out.println("Error: Reservation not found!");
            return false;
        }
        
        if (reservation.isPaid()) {
            System.out.println("Error: Payment already processed!");
            return false;
        }
        
        reservation.markAsPaid();
        saveReservations();
        
        System.out.println("\n[SUCCESS] Payment of $" + 
                         String.format("%.2f", reservation.getTotalAmount()) + 
                         " processed successfully!");
        return true;
    }
    
    public Reservation findReservationById(String reservationId) {
        return reservations.stream()
                .filter(r -> r.getReservationId().equals(reservationId))
                .findFirst()
                .orElse(null);
    }
    
    public Room findRoomByNumber(int roomNumber) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst()
                .orElse(null);
    }
    
    public List<Reservation> getCustomerReservations(String customerId) {
        return reservations.stream()
                .filter(r -> r.getCustomer().getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }
    
    public void displayAllRooms() {
        System.out.println("\n========== ALL ROOMS ==========");
        for (RoomType type : RoomType.values()) {
            System.out.println("\n" + type.name() + " - " + type.getDescription());
            rooms.stream()
                    .filter(r -> r.getRoomType() == type)
                    .forEach(System.out::println);
        }
        System.out.println("===============================");
    }
    
    public void displayAvailableRooms() {
        System.out.println("\n========== AVAILABLE ROOMS ==========");
        List<Room> availableRooms = getAllAvailableRooms();
        
        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available at the moment.");
        } else {
            for (RoomType type : RoomType.values()) {
                List<Room> typeRooms = availableRooms.stream()
                        .filter(r -> r.getRoomType() == type)
                        .collect(Collectors.toList());
                
                if (!typeRooms.isEmpty()) {
                    System.out.println("\n" + type.name() + " ($" + 
                                     type.getPricePerNight() + "/night):");
                    typeRooms.forEach(System.out::println);
                }
            }
        }
        System.out.println("=====================================");
    }
    
    public void displayAllReservations() {
        System.out.println("\n========== ALL RESERVATIONS ==========");
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            reservations.forEach(System.out::println);
        }
        System.out.println("======================================");
    }
    
    private void saveReservations() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation reservation : reservations) {
                writer.println(reservation.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }
    
    private void saveCustomers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CUSTOMERS_FILE))) {
            for (Customer customer : customers) {
                writer.println(customer.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }
    
    private void loadData() {
        loadCustomers();
        loadReservations();
    }
    
    private void loadCustomers() {
        File file = new File(CUSTOMERS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                customers.add(Customer.fromFileString(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }
    
    private void loadReservations() {
        File file = new File(RESERVATIONS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                String resId = parts[0];
                Customer customer = findCustomerById(parts[1]);
                Room room = findRoomByNumber(Integer.parseInt(parts[2]));
                LocalDate checkIn = LocalDate.parse(parts[3]);
                LocalDate checkOut = LocalDate.parse(parts[4]);
                boolean isPaid = Boolean.parseBoolean(parts[6]);
                
                if (customer != null && room != null) {
                    Reservation res = new Reservation(resId, customer, room, 
                                                     checkIn, checkOut);
                    if (isPaid) res.markAsPaid();
                    reservations.add(res);
                    room.setAvailable(false);
                    
                    int resNum = Integer.parseInt(resId.substring(3));
                    if (resNum >= nextReservationId) {
                        nextReservationId = resNum + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }
    
    public String getHotelName() {
        return hotelName;
    }
}
