import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class HotelReservationSystem {
    private static Hotel hotel;
    private static Scanner scanner;
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public static void main(String[] args) {
        hotel = new Hotel("Grand Plaza Hotel");
        scanner = new Scanner(System.in);
        
        System.out.println("==========================================");
        System.out.println("   WELCOME TO " + hotel.getHotelName().toUpperCase());
        System.out.println("     Hotel Reservation System");
        System.out.println("==========================================");
        
        boolean running = true;
        
        while (running) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    viewAvailableRooms();
                    break;
                case 2:
                    viewAllRooms();
                    break;
                case 3:
                    makeReservation();
                    break;
                case 4:
                    cancelReservation();
                    break;
                case 5:
                    viewReservation();
                    break;
                case 6:
                    processPayment();
                    break;
                case 7:
                    viewAllReservations();
                    break;
                case 8:
                    viewCustomerReservations();
                    break;
                case 0:
                    System.out.println("\n[SUCCESS] Thank you for using our system. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n[ERROR] Invalid choice! Please try again.");
            }
        }
        
        scanner.close();
    }
    
    private static void displayMainMenu() {
        System.out.println("\n========================================");
        System.out.println("           MAIN MENU");
        System.out.println("========================================");
        System.out.println(" 1. View Available Rooms");
        System.out.println(" 2. View All Rooms");
        System.out.println(" 3. Make a Reservation");
        System.out.println(" 4. Cancel Reservation");
        System.out.println(" 5. View Reservation Details");
        System.out.println(" 6. Process Payment");
        System.out.println(" 7. View All Reservations");
        System.out.println(" 8. View Customer Reservations");
        System.out.println(" 0. Exit");
        System.out.println("========================================");
    }
    
    private static void viewAvailableRooms() {
        System.out.println("\n--- SEARCH AVAILABLE ROOMS ---");
        System.out.println("1. All Available Rooms");
        System.out.println("2. Standard Rooms");
        System.out.println("3. Deluxe Rooms");
        System.out.println("4. Suites");
        
        int choice = getIntInput("Enter your choice: ");
        
        RoomType roomType = null;
        switch (choice) {
            case 2:
                roomType = RoomType.STANDARD;
                break;
            case 3:
                roomType = RoomType.DELUXE;
                break;
            case 4:
                roomType = RoomType.SUITE;
                break;
        }
        
        List<Room> availableRooms = hotel.searchAvailableRooms(roomType);
        
        if (availableRooms.isEmpty()) {
            System.out.println("\nNo available rooms found for the selected category.");
        } else {
            System.out.println("\n========== AVAILABLE ROOMS ==========");
            for (Room room : availableRooms) {
                System.out.println(room);
            }
            System.out.println("=====================================");
        }
    }
    
    private static void viewAllRooms() {
        hotel.displayAllRooms();
    }
    
    private static void makeReservation() {
        System.out.println("\n--- MAKE A RESERVATION ---");
        
        System.out.print("Enter Customer ID (or 'new' for new customer): ");
        String customerId = scanner.nextLine().trim();
        
        Customer customer;
        if (customerId.equalsIgnoreCase("new")) {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter your email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Enter your phone number: ");
            String phone = scanner.nextLine().trim();
            
            customer = hotel.addCustomer(name, email, phone);
            System.out.println("\n[SUCCESS] Customer registered! Your ID: " + customer.getCustomerId());
        } else {
            customer = hotel.findCustomerById(customerId);
            if (customer == null) {
                System.out.println("\n[ERROR] Customer not found!");
                return;
            }
            System.out.println("Customer found: " + customer.getName());
        }
        
        hotel.displayAvailableRooms();
        
        int roomNumber = getIntInput("\nEnter room number to book: ");
        
        LocalDate checkIn = getDateInput("Enter check-in date (yyyy-MM-dd): ");
        if (checkIn == null) return;
        
        LocalDate checkOut = getDateInput("Enter check-out date (yyyy-MM-dd): ");
        if (checkOut == null) return;
        
        Reservation reservation = hotel.bookRoom(customer, roomNumber, checkIn, checkOut);
        
        if (reservation != null) {
            System.out.println(reservation);
            System.out.println("\nWould you like to process payment now? (yes/no)");
            String payNow = scanner.nextLine().trim();
            
            if (payNow.equalsIgnoreCase("yes") || payNow.equalsIgnoreCase("y")) {
                hotel.processPayment(reservation.getReservationId());
            }
        }
    }
    
    private static void cancelReservation() {
        System.out.println("\n--- CANCEL RESERVATION ---");
        System.out.print("Enter Reservation ID: ");
        String reservationId = scanner.nextLine().trim();
        
        Reservation reservation = hotel.findReservationById(reservationId);
        if (reservation != null) {
            System.out.println(reservation);
            System.out.print("\nAre you sure you want to cancel? (yes/no): ");
            String confirm = scanner.nextLine().trim();
            
            if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                hotel.cancelReservation(reservationId);
            } else {
                System.out.println("\n[INFO] Cancellation aborted.");
            }
        }
    }
    
    private static void viewReservation() {
        System.out.println("\n--- VIEW RESERVATION ---");
        System.out.print("Enter Reservation ID: ");
        String reservationId = scanner.nextLine().trim();
        
        Reservation reservation = hotel.findReservationById(reservationId);
        if (reservation != null) {
            System.out.println(reservation);
        } else {
            System.out.println("\n[ERROR] Reservation not found!");
        }
    }
    
    private static void processPayment() {
        System.out.println("\n--- PROCESS PAYMENT ---");
        System.out.print("Enter Reservation ID: ");
        String reservationId = scanner.nextLine().trim();
        
        Reservation reservation = hotel.findReservationById(reservationId);
        if (reservation != null) {
            System.out.println("\n--- Payment Details ---");
            System.out.println("Customer: " + reservation.getCustomer().getName());
            System.out.println("Room: #" + reservation.getRoom().getRoomNumber());
            System.out.println("Amount: $" + String.format("%.2f", reservation.getTotalAmount()));
            System.out.println("Status: " + (reservation.isPaid() ? "PAID" : "PENDING"));
            
            if (reservation.isPaid()) {
                System.out.println("\n[INFO] This reservation is already paid.");
                return;
            }
            
            System.out.print("\nConfirm payment? (yes/no): ");
            String confirm = scanner.nextLine().trim();
            
            if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                hotel.processPayment(reservationId);
            } else {
                System.out.println("\n[INFO] Payment cancelled.");
            }
        } else {
            System.out.println("\n[ERROR] Reservation not found!");
        }
    }
    
    private static void viewAllReservations() {
        hotel.displayAllReservations();
    }
    
    private static void viewCustomerReservations() {
        System.out.println("\n--- VIEW CUSTOMER RESERVATIONS ---");
        System.out.print("Enter Customer ID: ");
        String customerId = scanner.nextLine().trim();
        
        List<Reservation> reservations = hotel.getCustomerReservations(customerId);
        
        if (reservations.isEmpty()) {
            System.out.println("\n[INFO] No reservations found for this customer.");
        } else {
            System.out.println("\n========== CUSTOMER RESERVATIONS ==========");
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
            }
            System.out.println("===========================================");
        }
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Invalid input! Please enter a number.");
            }
        }
    }
    
    private static LocalDate getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("[ERROR] Invalid date format! Use yyyy-MM-dd (e.g., 2026-03-15)");
                System.out.print("Try again or type 'cancel' to go back: ");
                String retry = scanner.nextLine().trim();
                if (retry.equalsIgnoreCase("cancel")) {
                    return null;
                }
            }
        }
    }
}
