import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Vehicle {
    private String vehicleCode;
    private String manufacturer;
    private String modelName;
    private double dailyRate;
    private boolean available;

    public Vehicle(String vehicleCode, String manufacturer, String modelName, double dailyRate) {
        this.vehicleCode = vehicleCode;
        this.manufacturer = manufacturer;
        this.modelName = modelName;
        this.dailyRate = dailyRate;
        this.available = true;
    }

    public String getVehicleCode() {
        return vehicleCode;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModelName() {
        return modelName;
    }

    public double calculateRentalCost(int days) {
        return dailyRate * days;
    }

    public boolean isAvailable() {
        return available;
    }

    public void markRented() {
        available = false;
    }

    public void markReturned() {
        available = true;
    }
}

class Client {
    private String clientId;
    private String fullName;

    public Client(String clientId, String fullName) {
        this.clientId = clientId;
        this.fullName = fullName;
    }

    public String getClientId() {
        return clientId;
    }

    public String getFullName() {
        return fullName;
    }
}

class Booking {
    private Vehicle vehicle;
    private Client client;
    private int rentalDays;

    public Booking(Vehicle vehicle, Client client, int rentalDays) {
        this.vehicle = vehicle;
        this.client = client;
        this.rentalDays = rentalDays;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Client getClient() {
        return client;
    }

    public int getRentalDays() {
        return rentalDays;
    }
}

class VehicleHireService {
    private List<Vehicle> fleet;
    private List<Client> registeredClients;
    private List<Booking> activeBookings;

    public VehicleHireService() {
        fleet = new ArrayList<>();
        registeredClients = new ArrayList<>();
        activeBookings = new ArrayList<>();
    }

    public void addVehicle(Vehicle vehicle) {
        fleet.add(vehicle);
    }

    public void addClient(Client client) {
        registeredClients.add(client);
    }

    public void processRental(Vehicle vehicle, Client client, int days) {
        if (vehicle.isAvailable()) {
            vehicle.markRented();
            activeBookings.add(new Booking(vehicle, client, days));
        } else {
            System.out.println("Vehicle is not available for rent.");
        }
    }

    public void processReturn(Vehicle vehicle) {
        vehicle.markReturned();
        Booking bookingToRemove = null;
        for (Booking booking : activeBookings) {
            if (booking.getVehicle() == vehicle) {
                bookingToRemove = booking;
                break;
            }
        }
        if (bookingToRemove != null) {
            activeBookings.remove(bookingToRemove);
        } else {
            System.out.println("Vehicle was not rented.");
        }
    }

    public void menu() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("===== Vehicle Hire Service =====");
            System.out.println("1. Rent a Vehicle");
            System.out.println("2. Return a Vehicle");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                System.out.println("\n== Rent a Vehicle ==\n");
                System.out.print("Enter your name: ");
                String clientName = scanner.nextLine();

                System.out.println("\nAvailable Vehicles:");
                for (Vehicle v : fleet) {
                    if (v.isAvailable()) {
                        System.out.println(v.getVehicleCode() + " - " + v.getManufacturer() + " " + v.getModelName());
                    }
                }

                System.out.print("\nEnter the vehicle code you want to rent: ");
                String vehicleCode = scanner.nextLine();

                System.out.print("Enter the number of rental days: ");
                int rentalDays = scanner.nextInt();
                scanner.nextLine();

                Client newClient = new Client("CLT" + (registeredClients.size() + 1), clientName);
                addClient(newClient);

                Vehicle chosenVehicle = null;
                for (Vehicle v : fleet) {
                    if (v.getVehicleCode().equals(vehicleCode) && v.isAvailable()) {
                        chosenVehicle = v;
                        break;
                    }
                }

                if (chosenVehicle != null) {
                    double totalCost = chosenVehicle.calculateRentalCost(rentalDays);
                    System.out.println("\n== Rental Summary ==\n");
                    System.out.println("Client ID: " + newClient.getClientId());
                    System.out.println("Client Name: " + newClient.getFullName());
                    System.out.println("Vehicle: " + chosenVehicle.getManufacturer() + " " + chosenVehicle.getModelName());
                    System.out.println("Days: " + rentalDays);
                    System.out.printf("Total Cost: $%.2f%n", totalCost);

                    System.out.print("\nConfirm rental (Y/N): ");
                    String confirm = scanner.nextLine();

                    if (confirm.equalsIgnoreCase("Y")) {
                        processRental(chosenVehicle, newClient, rentalDays);
                        System.out.println("\nVehicle rented successfully.");
                    } else {
                        System.out.println("\nRental cancelled.");
                    }
                } else {
                    System.out.println("\nInvalid vehicle selection or not available.");
                }
            } else if (choice == 2) {
                System.out.println("\n== Return a Vehicle ==\n");
                System.out.print("Enter the vehicle code: ");
                String vehicleCode = scanner.nextLine();

                Vehicle vehicleToReturn = null;
                for (Vehicle v : fleet) {
                    if (v.getVehicleCode().equals(vehicleCode) && !v.isAvailable()) {
                        vehicleToReturn = v;
                        break;
                    }
                }

                if (vehicleToReturn != null) {
                    Client client = null;
                    for (Booking booking : activeBookings) {
                        if (booking.getVehicle() == vehicleToReturn) {
                            client = booking.getClient();
                            break;
                        }
                    }

                    if (client != null) {
                        processReturn(vehicleToReturn);
                        System.out.println("Vehicle returned successfully by " + client.getFullName());
                    } else {
                        System.out.println("No matching booking found.");
                    }
                } else {
                    System.out.println("Invalid vehicle code or vehicle not rented.");
                }
            } else if (choice == 3) {
                break;
            } else {
                System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("\nThank you for using Vehicle Hire Service!");
    }
}

public class Main {
    public static void main(String[] args) {
        VehicleHireService service = new VehicleHireService();

        Vehicle v1 = new Vehicle("VH01", "Toyota", "Camry", 600.0);
        Vehicle v2 = new Vehicle("VH02", "Honda", "Accord", 1170.0);
        Vehicle v3 = new Vehicle("VH03", "Mahindra", "Thar", 1050.0);

        service.addVehicle(v1);
        service.addVehicle(v2);
        service.addVehicle(v3);

        service.menu();
    }
}
