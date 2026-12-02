package com.roomflow.presentation.console;

import com.roomflow.application.ports.input.*;
import com.roomflow.application.usecases.commands.MakeReservationCommand;
import com.roomflow.domain.entities.*;
import com.roomflow.domain.policies.*;
import com.roomflow.domain.valueobjects.*;

import java.util.List;
import java.util.Scanner;

public class GuestConsole {

    private final MakeReservationUseCase       makeReservation;
    private final CancelReservationUseCase     cancelReservation;
    private final SearchAvailableRoomsUseCase  searchRooms;
    private final ViewGuestReservationsUseCase viewReservations;
    private final ConsoleInputHelper           input;

    public GuestConsole(MakeReservationUseCase makeReservation,
                        CancelReservationUseCase cancelReservation,
                        SearchAvailableRoomsUseCase searchRooms,
                        ViewGuestReservationsUseCase viewReservations,
                        Scanner scanner) {
        this.makeReservation  = makeReservation;
        this.cancelReservation = cancelReservation;
        this.searchRooms      = searchRooms;
        this.viewReservations = viewReservations;
        this.input            = new ConsoleInputHelper(scanner);
    }

    public void show(Guest currentUser) {
        System.out.println("\n✅ Logged in as: " + currentUser.getFullName()
            + " (" + currentUser.getRole() + ", " + currentUser.getId() + ")"
            + " | Tier: " + currentUser.getLoyaltyTier());

        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════ GUEST MENU ══════════╗");
            System.out.println("║ 1. Search & Make Reservation    ║");
            System.out.println("║ 2. My Reservations              ║");
            System.out.println("║ 3. Cancel a Reservation         ║");
            System.out.println("║ 0. Logout                       ║");
            System.out.println("╚═════════════════════════════════╝");
            String choice = input.readMenuChoice();
            switch (choice) {
                case "1" -> searchAndMakeReservation(currentUser);
                case "2" -> viewMyReservations(currentUser);
                case "3" -> cancelReservation(currentUser);
                case "0" -> running = false;
                default  -> System.out.println("  ⚠ Invalid choice.");
            }
        }
    }

    // ── Search + Make Reservation (combined flow) ─────────────────────────────

    private void searchAndMakeReservation(Guest guest) {
        try {
            // Step 1: get dates
            DateRange range = input.readDateRange();

            // Step 2: optional room type
            System.out.print("  Room type filter (SINGLE/DOUBLE/SUITE or ENTER for all): ");
            String typeStr = input.readString("").toUpperCase();
            RoomType type = null;
            if (!typeStr.isEmpty()) {
                try { type = RoomType.valueOf(typeStr); }
                catch (IllegalArgumentException e) {
                    System.out.println("  ⚠ Unknown type — showing all rooms.");
                }
            }

            // Step 3: search
            List<Room> rooms = searchRooms.execute(range, type);
            if (rooms.isEmpty()) {
                System.out.println("  ⚠ No available rooms for " + range + ". Try different dates.");
                return;
            }

            // Step 4: display as numbered table
            printRoomTable(rooms);

            // Step 5: select by number
            int idx = input.readInt("  Select room number (1-" + rooms.size() + ", 0 to cancel): ", 0, rooms.size());
            if (idx == 0) { System.out.println("  Reservation cancelled."); return; }
            Room selected = rooms.get(idx - 1);
            System.out.println("  Selected: " + selected);

            // Step 6: remaining details
            int count = input.readPositiveInt("  Number of guests: ");
            CancellationPolicy policy = readCancellationPolicy();
            java.util.List<ServiceType> services = input.readOptionalServices("  Add services?");

            // Step 7: create
            MakeReservationCommand cmd = new MakeReservationCommand(
                guest.getId(), selected.getRoomNumber(), range, count, policy, services);
            Reservation res = makeReservation.execute(cmd);
            System.out.println("\n  ✅ Reservation created successfully!");
            System.out.println("     Reservation ID : " + res.getId());
            System.out.println("     Room           : " + res.getRoom().getRoomNumber());
            System.out.println("     Dates          : " + res.getDateRange());
            System.out.println("     Policy         : " + res.getCancellationPolicy().getPolicyName());
        } catch (Exception e) {
            System.out.println("  ⚠ Reservation failed: " + e.getMessage());
        }
    }

    private void printRoomTable(List<Room> rooms) {
        System.out.println("\n  ┌────┬──────────┬────────┬──────────┬──────────────┬───────────┐");
        System.out.println("  │ No │ Room No  │ Type   │ Capacity │ Daily Rate   │ State     │");
        System.out.println("  ├────┼──────────┼────────┼──────────┼──────────────┼───────────┤");
        for (int i = 0; i < rooms.size(); i++) {
            Room r = rooms.get(i);
            System.out.printf("  │ %-2d │ %-8s │ %-6s │ %-8d │ %-12s │ %-9s │%n",
                i + 1,
                r.getRoomNumber(),
                r.getRoomType().name(),
                r.getCapacity(),
                r.getDailyRate(),
                r.getStateName());
        }
        System.out.println("  └────┴──────────┴────────┴──────────┴──────────────┴───────────┘");
    }

    // ── My Reservations ───────────────────────────────────────────────────────

    private void viewMyReservations(Guest guest) {
        List<Reservation> list = viewReservations.getAllReservations(guest.getId());
        if (list.isEmpty()) { System.out.println("  No reservations found."); return; }
        printReservationTable(list);
    }

    private void printReservationTable(List<Reservation> list) {
        System.out.println("\n  ┌────┬─────────────────┬──────────┬──────────────────────────┬────────────┐");
        System.out.println("  │ No │ Reservation ID  │ Room No  │ Date Range               │ State      │");
        System.out.println("  ├────┼─────────────────┼──────────┼──────────────────────────┼────────────┤");
        for (int i = 0; i < list.size(); i++) {
            Reservation r = list.get(i);
            System.out.printf("  │ %-2d │ %-15s │ %-8s │ %-24s │ %-10s │%n",
                i + 1,
                r.getId(),
                r.getRoom().getRoomNumber(),
                r.getDateRange(),
                r.getStateName());
        }
        System.out.println("  └────┴─────────────────┴──────────┴──────────────────────────┴────────────┘");
    }

    // ── Cancel Reservation ────────────────────────────────────────────────────

    private void cancelReservation(Guest guest) {
        List<Reservation> active = viewReservations.getActiveReservations(guest.getId());
        if (active.isEmpty()) {
            System.out.println("  No active reservations to cancel.");
            return;
        }
        printReservationTable(active);
        try {
            int idx = input.readInt("  Select reservation to cancel (1-" + active.size() + ", 0 to go back): ",
                0, active.size());
            if (idx == 0) return;
            Reservation selected = active.get(idx - 1);
            System.out.println("  Cancelling: " + selected.getId()
                + " (" + selected.getDateRange() + ") — " + selected.getCancellationPolicy().getPolicyName());
            cancelReservation.execute(selected.getId(), guest.getId());
            System.out.println("  ✅ Reservation " + selected.getId() + " cancelled successfully.");
        } catch (Exception e) {
            System.out.println("  ⚠ Cancellation failed: " + e.getMessage());
        }
    }

    private CancellationPolicy readCancellationPolicy() {
        while (true) {
            String pol = input.readString("  Cancellation policy (FLEXIBLE / NON_REFUNDABLE, ENTER for FLEXIBLE): ")
                .trim().toUpperCase();
            if (pol.equals("NON_REFUNDABLE")) return new NonRefundablePolicy();
            if (pol.equals("FLEXIBLE") || pol.isEmpty()) return new FlexiblePolicy();
            System.out.println("  ⚠ Invalid policy. Enter FLEXIBLE or NON_REFUNDABLE.");
        }
    }

    private void showProfile(Guest guest) {
        System.out.println("\n  ╔═══════════ MY PROFILE ════════════╗");
        System.out.printf("  ║ User ID       : %-18s ║%n", guest.getId());
        System.out.printf("  ║ Name          : %-18s ║%n", guest.getFullName());
        System.out.printf("  ║ Email         : %-18s ║%n", guest.getEmail());
        System.out.printf("  ║ Total Spending: %-18s ║%n", guest.getTotalSpending());
        System.out.printf("  ║ Loyalty Tier  : %-18s ║%n", guest.getLoyaltyTier());
        System.out.println("  ╚═══════════════════════════════════╝");
    }
}
