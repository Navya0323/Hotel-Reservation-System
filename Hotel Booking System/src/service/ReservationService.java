package service;

import model.*;
import java.util.*;

public class ReservationService {
    private static ReservationService reservationService = null;

    private ReservationService() {}

    public static ReservationService getInstance() {
        if (reservationService == null) {
            reservationService = new ReservationService();
        }
        return reservationService;
    }

    private static final Map<String, IRoom> roomDatabase = new HashMap<>();
    private static final Map<String, Collection<Reservation>> reservationDatabase = new HashMap<>();

    public static Collection<IRoom> getAllRooms() {
        return roomDatabase.values();
    }

    public static void addRoom(IRoom room) {
        roomDatabase.put(room.getRoomNumber(), room);
    }

    public static IRoom getARoom(String roomId) {
        return roomDatabase.get(roomId);
    }

    public static Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        saveReservation(customer, reservation);
        return reservation;
    }

    public static Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        List<IRoom> availableRooms = new ArrayList<>(roomDatabase.values());

        for (Collection<Reservation> reservations : reservationDatabase.values()) {
            for (Reservation reservation : reservations) {
                if (checkInDate.before(reservation.getCheckOutDate()) &&
                    checkOutDate.after(reservation.getCheckInDate())) {
                    availableRooms.remove(reservation.getRoom());
                }
            }
        }
        return availableRooms;
    }

    public static Collection<Reservation> getCustomersReservation(Customer customer) {
        return reservationDatabase.get(customer.getEmail());
    }

    public static void printAllReservation() {
        if (reservationDatabase.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Collection<Reservation> reservations : reservationDatabase.values()) {
                for (Reservation reservation : reservations) {
                    System.out.println(reservation);
                }
            }
        }
    }

    private static void saveReservation(Customer customer, Reservation reservation) {
        reservationDatabase.putIfAbsent(customer.getEmail(), new ArrayList<>());
        reservationDatabase.get(customer.getEmail()).add(reservation);
    }
}
