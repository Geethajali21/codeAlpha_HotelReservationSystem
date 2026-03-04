public class Customer {
    private String customerId;
    private String name;
    private String email;
    private String phoneNumber;
    
    public Customer(String customerId, String name, String email, String phoneNumber) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public String getName() {
        return name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    @Override
    public String toString() {
        return "Customer ID: " + customerId + " | Name: " + name + 
               " | Email: " + email + " | Phone: " + phoneNumber;
    }
    
    public String toFileString() {
        return customerId + "," + name + "," + email + "," + phoneNumber;
    }
    
    public static Customer fromFileString(String line) {
        String[] parts = line.split(",");
        return new Customer(parts[0], parts[1], parts[2], parts[3]);
    }
}
