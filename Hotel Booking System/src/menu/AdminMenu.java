package menu;

import api.AdminResource;
import model.*;

import java.util.*;

public class AdminMenu {
    private static final Scanner scanner = new Scanner(System.in);
    private static final AdminResource adminResource = AdminResource.getInstance();

    public static void start() {
        boolean running = true;

        while (running) {
            System.out.println("\nAdmin Menu:");
            System.out.println("1. See all Customers");
            System.out.println("2. See all Rooms");
            System.out.println("3. See all Reservations");
            System.out.println("4. Add a Room");
            System.out.println("5. Back to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": seeAllCustomers(); break;
                case "2": seeAllRooms(); break;
                case "3": adminResource.displayAllReservations(); break;
                case "4": addRoom(); break;
                case "5": running = false; break;
                default: System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void seeAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            for (Customer customer : customers) {
                System.out.println(customer);
            }
        }
    }

    private static void seeAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
        } else {
            for (IRoom room : rooms) {
                System.out.println(room);
            }
        }
    }

    private static void addRoom() {
        List<IRoom> roomsToAdd = new ArrayList<>();

        try {
            System.out.print("Enter room number: ");
            String roomNumber = scanner.nextLine().trim();

            if (roomNumber == null || roomNumber.isEmpty()) {
                System.out.println("Room number cannot be empty.");
                return;
            }

            for (IRoom room : adminResource.getAllRooms()) {
                if (room.getRoomNumber().equalsIgnoreCase(roomNumber)) {
                    System.out.println("Room number already exists.");
                    return;
                }
            }

            System.out.print("Is this a free room? (yes/no): ");
            String isFree = scanner.nextLine().trim().toLowerCase();

            if (isFree.equals("yes")) {
                roomsToAdd.add(new FreeRoom(roomNumber, RoomType.SINGLE));
            } else {
                System.out.print("Enter room price: ");
                String priceInput = scanner.nextLine().trim();
                double price;

                try {
                    price = Double.parseDouble(priceInput);
                    if (price < 0) {
                        System.out.println(" Price cannot be negative.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price format. Please enter a numeric value.");
                    return;
                }

                System.out.print("Enter room type (SINGLE/DOUBLE): ");
                String typeInput = scanner.nextLine().trim().toUpperCase();

                RoomType roomType;
                try {
                    roomType = RoomType.valueOf(typeInput);
                } catch (IllegalArgumentException e) {
                    System.out.println(" Invalid room type. Please enter SINGLE or DOUBLE.");
                    return;
                }

                roomsToAdd.add(new Room(roomNumber, price, roomType));
            }

            adminResource.addRoom(roomsToAdd);
            System.out.println("Room added successfully.");
        } catch (Exception e) {
            System.out.println(" Unexpected error while adding room: " + e.getMessage());
        }
    }
}
