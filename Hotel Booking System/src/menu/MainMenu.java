package menu;

import api.HotelResource;
import model.IRoom;
import model.Reservation;

import java.sql.Date;
import java.util.Calendar;
import java.util.Collection;
import java.util.Scanner;

public class MainMenu {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HotelResource hotelResource = HotelResource.getInstance();

    public static void start() {
        boolean running = true;

        while (running) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Find and reserve a room");
            System.out.println("2. See my reservations");
            System.out.println("3. Create an account");
            System.out.println("4. Admin");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": findAndReserveRoom(); break;
                case "2": seeMyReservations(); break;
                case "3": createAccount(); break;
                case "4": AdminMenu.start(); break;
                case "5": running = false; System.out.println("Exiting application. Goodbye!"); break;
                default: System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void findAndReserveRoom() {
        try {
            System.out.print("Check-in date (yyyy-mm-dd): ");
            Date checkIn = Date.valueOf(scanner.nextLine());

            System.out.print("Check-out date (yyyy-mm-dd): ");
            Date checkOut = Date.valueOf(scanner.nextLine());

            Date today = new Date(System.currentTimeMillis());
            if (checkIn.before(today)) {
                System.out.println("Check-in date cannot be in the past.");
                return;
            }

            if (!checkOut.after(checkIn)) {
                System.out.println("Check-out date must be after check-in date.");
                return;
            }

            Collection<IRoom> availableRooms = hotelResource.findARoom(checkIn, checkOut);
            if (availableRooms.isEmpty()) {
                System.out.println("No rooms available for the selected dates.");

                Calendar calendar = Calendar.getInstance();
                calendar.setTime(checkIn);
                calendar.add(Calendar.DATE, 7);
                Date newCheckIn = new Date(calendar.getTimeInMillis());

                calendar.setTime(checkOut);
                calendar.add(Calendar.DATE, 7);
                Date newCheckOut = new Date(calendar.getTimeInMillis());

                Collection<IRoom> fallbackRooms = hotelResource.findARoom(newCheckIn, newCheckOut);
                if (fallbackRooms.isEmpty()) {
                    System.out.println("No rooms available even after shifting dates by 7 days.");
                    System.out.println("Try different dates or check back later.");

                    System.out.print("Would you like to try different dates? (yes/no): ");
                    String retry = scanner.nextLine().trim().toLowerCase();
                    if (retry.equals("yes")) {
                        findAndReserveRoom();
                    }
                    return;
                } else {
                    System.out.println("Recommended rooms available 7 days later:");
                    for (IRoom room : fallbackRooms) {
                        System.out.println(room);
                    }
                    System.out.println("Suggested dates: " + newCheckIn + " to " + newCheckOut);

                    System.out.print("Would you like to book one of these rooms? Enter y/yes, or any other character for no: ");
                    String bookNow = scanner.nextLine().trim().toLowerCase();
                    if (bookNow.equals("y") || bookNow.equals("yes")) {
                        String email = handleAccountFlow();

                        System.out.print("Enter room number to reserve: ");
                        String roomNumber = scanner.nextLine();

                        try {
                            Reservation reservation = hotelResource.bookARoom(email, roomNumber, newCheckIn, newCheckOut);
                            System.out.println("Reservation successful:");
                            System.out.println(reservation);
                        } catch (Exception e) {
                            System.out.println("Error while booking: " + e.getMessage());
                        }
                    }
                    return;
                }
            }

            System.out.println("Available rooms:");
            for (IRoom room : availableRooms) {
                System.out.println(room);
            }

            System.out.print("Would you like to book a room? Enter y/yes, or any other character for no: ");
            String bookChoice = scanner.nextLine().trim().toLowerCase();
            if (!bookChoice.equals("y") && !bookChoice.equals("yes")) {
                return;
            }

            String email = handleAccountFlow();

            System.out.print("Enter room number to reserve: ");
            String roomNumber = scanner.nextLine();

            try {
                Reservation reservation = hotelResource.bookARoom(email, roomNumber, checkIn, checkOut);
                System.out.println("Reservation successful:");
                System.out.println(reservation);
            } catch (Exception e) {
                System.out.println("Error while booking: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static String handleAccountFlow() {
        System.out.print("Do you already have an account with us? Enter yes or no: ");
        String hasAccount = scanner.nextLine().trim().toLowerCase();
        String email;

        if (hasAccount.equals("y") || hasAccount.equals("yes")) {
            System.out.print("Please enter your Email (format: name@example.com): ");
            email = scanner.nextLine();
        } else {
            System.out.print("First name: ");
            String firstName = scanner.nextLine();

            System.out.print("Last name: ");
            String lastName = scanner.nextLine();

            System.out.print("Email (format: name@domain.com): ");
            email = scanner.nextLine();

            try {
                hotelResource.createACustomer(email, firstName, lastName);
                System.out.println("Account created successfully.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid email format: " + e.getMessage());
            }
        }

        return email;
    }

    private static void seeMyReservations() {
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        try {
            Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);
            if (reservations == null || reservations.isEmpty()) {
                System.out.println("No reservations found.");
            } else {
                for (Reservation reservation : reservations) {
                    System.out.println(reservation);
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void createAccount() {
        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        try {
            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Account created successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }
}
