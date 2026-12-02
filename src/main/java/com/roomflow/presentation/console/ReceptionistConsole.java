package com.roomflow.presentation.console;

import com.roomflow.application.dto.RoomSummaryDTO;
import com.roomflow.application.ports.input.*;
import com.roomflow.domain.entities.*;

import java.util.List;
import java.util.Scanner;

public class ReceptionistConsole {

    private final CheckInUseCase             checkIn;
    private final CheckOutUseCase            checkOut;
    private final GetRoomSummaryUseCase      getRoomSummary;
    private final RoomStateUseCase           roomState;
    private final ViewAllReservationsUseCase viewAllReservations;
    private final ConsoleInputHelper         input;

    public ReceptionistConsole(CheckInUseCase checkIn, CheckOutUseCase checkOut,
                                GetRoomSummaryUseCase getRoomSummary,
                                RoomStateUseCase roomState,
                                ViewAllReservationsUseCase viewAllReservations,
                                Scanner scanner) {
        this.checkIn             = checkIn;
        this.checkOut            = checkOut;
        this.getRoomSummary      = getRoomSummary;
        this.roomState           = roomState;
        this.viewAllReservations = viewAllReservations;
        this.input               = new ConsoleInputHelper(scanner);
    }

    public void show(Guest currentUser) {
        System.out.println("\n✅ Logged in as: " + currentUser.getFullName()
            + " (" + currentUser.getRole() + ", " + currentUser.getId() + ")");

        boolean running = true;
        while (running) {
            System.out.println("\n╔══════ RECEPTIONIST MENU ═══════╗");
            System.out.println("║ 1. View All Rooms               ║");
            System.out.println("║ 2. View Active Reservations     ║");
            System.out.println("║ 3. Check-In Guest               ║");
            System.out.println("║ 4. Check-Out Guest              ║");
            System.out.println("║ 5. Mark Room Cleaning Complete  ║");
            System.out.println("║ 6. Place Room Under Maintenance ║");
            System.out.println("║ 7. Complete Maintenance         ║");
            System.out.println("║ 0. Logout                       ║");
            System.out.println("╚═════════════════════════════════╝");
            String choice = input.readMenuChoice();
            switch (choice) {
                case "1" -> viewAllRooms(currentUser);
                case "2" -> viewActiveReservations(currentUser);
                case "3" -> doCheckIn(currentUser);
                case "4" -> doCheckOut(currentUser);
                case "5" -> doRoomState("markCleaningComplete", currentUser);
                case "6" -> doRoomState("placeUnderMaintenance", currentUser);
                case "7" -> doRoomState("completeMaintenance", currentUser);
                case "0" -> running = false;
                default  -> System.out.println("  ⚠ Invalid choice.");
            }
        }
    }

    // ── Room table with Operational State + reservation info ──────────────────

    private void viewAllRooms(Guest actor) {
        List<RoomSummaryDTO> summaries = getRoomSummary.execute(actor);
        if (summaries.isEmpty()) { System.out.println("  No rooms in system."); return; }
        printRoomSummaryTable(summaries);
        System.out.println("  ℹ 'Operational State' = physical room condition. Use option 2 to see reservation IDs.");
    }

    private void printRoomSummaryTable(List<RoomSummaryDTO> summaries) {
        System.out.println("\n  ┌──────────┬────────┬──────────┬──────────────┬───────────────────┬──────────────────────┐");
        System.out.println("  │ Room No  │ Type   │ Capacity │ Daily Rate   │ Operational State │ Reservations         │");
        System.out.println("  ├──────────┼────────┼──────────┼──────────────┼───────────────────┼──────────────────────┤");
        for (RoomSummaryDTO s : summaries) {
            System.out.printf("  │ %-8s │ %-6s │ %-8d │ %-12s │ %-17s │ %-20s │%n",
                s.getRoom().getRoomNumber(),
                s.getRoom().getRoomType().name(),
                s.getRoom().getCapacity(),
                s.getRoom().getDailyRate(),
                s.getRoom().getStateName(),
                s.getReservationStatus());
        }
        System.out.println("  └──────────┴────────┴──────────┴──────────────┴───────────────────┴──────────────────────┘");
    }

    // ── Active reservations with numbered selection ───────────────────────────

    private List<Reservation> viewActiveReservations(Guest actor) {
        List<Reservation> list = viewAllReservations.getActive(actor);
        if (list.isEmpty()) { System.out.println("  No active reservations."); return list; }
        printReservationTable(list);
        return list;
    }

    private void printReservationTable(List<Reservation> list) {
        System.out.println("\n  ┌────┬──────────────────┬─────────────────┬──────────┬────────────┬────────────┬────────────┐");
        System.out.println("  │ No │ Reservation ID   │ Guest           │ Room     │ Check-in   │ Check-out  │ State      │");
        System.out.println("  ├────┼──────────────────┼─────────────────┼──────────┼────────────┼────────────┼────────────┤");
        for (int i = 0; i < list.size(); i++) {
            Reservation r = list.get(i);
            System.out.printf("  │ %-2d │ %-16s │ %-15s │ %-8s │ %-10s │ %-10s │ %-10s │%n",
                i + 1,
                r.getId(),
                r.getGuest().getFullName(),
                r.getRoom().getRoomNumber(),
                r.getDateRange().getCheckIn(),
                r.getDateRange().getCheckOut(),
                r.getStateName());
        }
        System.out.println("  └────┴──────────────────┴─────────────────┴──────────┴────────────┴────────────┴────────────┘");
    }

    // ── Check-In: show Confirmed reservations, pick by number ────────────────

    private void doCheckIn(Guest currentUser) {
        List<Reservation> active = viewAllReservations.getActive(currentUser);
        List<Reservation> confirmed = active.stream()
            .filter(r -> r.getStateName().equals("Confirmed"))
            .toList();
        if (confirmed.isEmpty()) {
            System.out.println("  No Confirmed reservations available for check-in.");
            return;
        }
        printReservationTable(confirmed);
        try {
            int idx = input.readInt("  Select reservation to check in (1-" + confirmed.size() + ", 0 to cancel): ",
                0, confirmed.size());
            if (idx == 0) return;
            Reservation res = checkIn.execute(confirmed.get(idx - 1).getId(), currentUser);
            System.out.println("  ✅ Checked in: " + res.getGuest().getFullName()
                + " → Room " + res.getRoom().getRoomNumber());
        } catch (Exception e) {
            System.out.println("  ⚠ Check-in failed: " + e.getMessage());
        }
    }

    // ── Check-Out: show CheckedIn reservations, pick by number ───────────────

    private void doCheckOut(Guest currentUser) {
        List<Reservation> active = viewAllReservations.getActive(currentUser);
        List<Reservation> checkedIn = active.stream()
            .filter(r -> r.getStateName().equals("CheckedIn"))
            .toList();
        if (checkedIn.isEmpty()) {
            System.out.println("  No CheckedIn reservations available for check-out.");
            return;
        }
        printReservationTable(checkedIn);
        try {
            int idx = input.readInt("  Select reservation to check out (1-" + checkedIn.size() + ", 0 to cancel): ",
                0, checkedIn.size());
            if (idx == 0) return;
            Bill bill = checkOut.execute(checkedIn.get(idx - 1).getId(), currentUser);
            System.out.println(bill);
            // Show spending update
            Reservation res = checkedIn.get(idx - 1);
            Guest guest = res.getGuest();
            System.out.println("  👤 Guest spending updated:");
            System.out.println("     Total Spending : " + guest.getTotalSpending());
            System.out.println("     Loyalty Tier   : " + guest.getLoyaltyTier());
        } catch (Exception e) {
            System.out.println("  ⚠ Check-out failed: " + e.getMessage());
        }
    }

    private void doRoomState(String action, Guest currentUser) {
        List<RoomSummaryDTO> summaries = getRoomSummary.execute(currentUser);
        printRoomSummaryTable(summaries);
        try {
            String room = input.readNonEmptyString("  Room number: ");
            switch (action) {
                case "markCleaningComplete"  -> roomState.markCleaningComplete(room, currentUser);
                case "placeUnderMaintenance" -> roomState.placeUnderMaintenance(room, currentUser);
                case "completeMaintenance"   -> roomState.completeMaintenance(room, currentUser);
            }
            System.out.println("  ✅ Done.");
        } catch (Exception e) {
            System.out.println("  ⚠ Operation failed: " + e.getMessage());
        }
    }
}
