package com.roomflow.presentation.console;

import com.roomflow.application.dto.RoomSummaryDTO;
import com.roomflow.application.ports.input.*;
import com.roomflow.domain.entities.*;
import com.roomflow.domain.valueobjects.*;

import java.util.List;
import java.util.Scanner;

public class ManagerConsole {

    private final ManageRoomUseCase              manageRoom;
    private final RoomStateUseCase               roomState;
    private final GetRoomSummaryUseCase          getRoomSummary;
    private final ViewAllReservationsUseCase     viewAllReservations;
    private final GenerateRevenueReportUseCase   revenueReport;
    private final GenerateOccupancyReportUseCase occupancyReport;
    private final CheckInUseCase                 checkIn;
    private final CheckOutUseCase                checkOut;
    private final ConsoleInputHelper             input;

    public ManagerConsole(ManageRoomUseCase manageRoom, RoomStateUseCase roomState,
                          GetRoomSummaryUseCase getRoomSummary,
                          ViewAllReservationsUseCase viewAllReservations,
                          GenerateRevenueReportUseCase revenueReport,
                          GenerateOccupancyReportUseCase occupancyReport,
                          CheckInUseCase checkIn, CheckOutUseCase checkOut,
                          Scanner scanner) {
        this.manageRoom          = manageRoom;
        this.roomState           = roomState;
        this.getRoomSummary      = getRoomSummary;
        this.viewAllReservations = viewAllReservations;
        this.revenueReport       = revenueReport;
        this.occupancyReport     = occupancyReport;
        this.checkIn             = checkIn;
        this.checkOut            = checkOut;
        this.input               = new ConsoleInputHelper(scanner);
    }

    public void show(Guest currentUser) {
        System.out.println("\n✅ Logged in as: " + currentUser.getFullName()
            + " (" + currentUser.getRole() + ", " + currentUser.getId() + ")");

        boolean running = true;
        while (running) {
            System.out.println("\n╔═══════════ MANAGER MENU ════════════╗");
            System.out.println("║ 1.  View All Rooms + Reservations    ║");
            System.out.println("║ 2.  View Active Reservations         ║");
            System.out.println("║ 3.  Add Room                         ║");
            System.out.println("║ 4.  Remove Room                      ║");
            System.out.println("║ 5.  Mark Room Cleaning Complete       ║");
            System.out.println("║ 6.  Place Room Under Maintenance      ║");
            System.out.println("║ 7.  Complete Maintenance              ║");
            System.out.println("║ 8.  Check-In Guest                   ║");
            System.out.println("║ 9.  Check-Out Guest                  ║");
            System.out.println("║ 10. Revenue Report                   ║");
            System.out.println("║ 11. Occupancy Report                 ║");
            System.out.println("║ 0.  Logout                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            String choice = input.readMenuChoice();
            switch (choice) {
                case "1"  -> viewAllRoomsWithSummary(currentUser);
                case "2"  -> viewActiveReservations(currentUser);
                case "3"  -> addRoom(currentUser);
                case "4"  -> removeRoom(currentUser);
                case "5"  -> doRoomState("markCleaningComplete", currentUser);
                case "6"  -> doRoomState("placeUnderMaintenance", currentUser);
                case "7"  -> doRoomState("completeMaintenance", currentUser);
                case "8"  -> doCheckIn(currentUser);
                case "9"  -> doCheckOut(currentUser);
                case "10" -> revenueReport(currentUser);
                case "11" -> occupancyReport(currentUser);
                case "0"  -> running = false;
                default   -> System.out.println("  ⚠ Invalid choice.");
            }
        }
    }

    private void viewAllRoomsWithSummary(Guest actor) {
        List<RoomSummaryDTO> summaries = getRoomSummary.execute(actor);
        if (summaries.isEmpty()) { System.out.println("  No rooms in system."); return; }

        long available   = summaries.stream().filter(s -> "Available".equals(s.getRoom().getStateName())).count();
        long occupied    = summaries.stream().filter(s -> "Occupied".equals(s.getRoom().getStateName())).count();
        long cleaning    = summaries.stream().filter(s -> "Cleaning".equals(s.getRoom().getStateName())).count();
        long maintenance = summaries.stream().filter(s -> "Maintenance".equals(s.getRoom().getStateName())).count();
        long withRes     = summaries.stream().filter(s -> s.getActiveReservationCount() > 0).count();

        System.out.printf("%n  📊 Summary: Total=%d | Available=%d | Occupied=%d | Cleaning=%d | Maintenance=%d | With Reservations=%d%n",
            summaries.size(), available, occupied, cleaning, maintenance, withRes);

        printRoomSummaryTable(summaries);
        System.out.println("  ℹ 'Operational State' = physical room condition. 'Reservations' = active/future reservation count.");
    }

    private void printRoomSummaryTable(List<RoomSummaryDTO> summaries) {
        System.out.println("\n  ┌──────────┬────────┬──────────┬──────────────┬───────────────────┬──────────────────────┐");
        System.out.println("  │ Room No  │ Type   │ Capacity │ Daily Rate   │ Operational State │ Reservations         │");
        System.out.println("  ├──────────┼────────┼──────────┼──────────────┼───────────────────┼──────────────────────┤");
        for (RoomSummaryDTO s : summaries) {
            System.out.printf("  │ %-8s │ %-6s │ %-8d │ %-12s │ %-17s │ %-20s │%n",
                s.getRoom().getRoomNumber(), s.getRoom().getRoomType().name(),
                s.getRoom().getCapacity(), s.getRoom().getDailyRate(),
                s.getRoom().getStateName(), s.getReservationStatus());
        }
        System.out.println("  └──────────┴────────┴──────────┴──────────────┴───────────────────┴──────────────────────┘");
    }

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
                i + 1, r.getId(), r.getGuest().getFullName(),
                r.getRoom().getRoomNumber(), r.getDateRange().getCheckIn(),
                r.getDateRange().getCheckOut(), r.getStateName());
        }
        System.out.println("  └────┴──────────────────┴─────────────────┴──────────┴────────────┴────────────┴────────────┘");
    }

    private void doCheckIn(Guest currentUser) {
        List<Reservation> confirmed = viewAllReservations.getActive(currentUser).stream()
            .filter(r -> r.getStateName().equals("Confirmed")).toList();
        if (confirmed.isEmpty()) { System.out.println("  No Confirmed reservations."); return; }
        printReservationTable(confirmed);
        try {
            int idx = input.readInt("  Select (1-" + confirmed.size() + ", 0 cancel): ", 0, confirmed.size());
            if (idx == 0) return;
            Reservation res = checkIn.execute(confirmed.get(idx - 1).getId(), currentUser);
            System.out.println("  ✅ Checked in: " + res.getGuest().getFullName()
                + " → Room " + res.getRoom().getRoomNumber());
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }

    private void doCheckOut(Guest currentUser) {
        List<Reservation> checkedIn = viewAllReservations.getActive(currentUser).stream()
            .filter(r -> r.getStateName().equals("CheckedIn")).toList();
        if (checkedIn.isEmpty()) { System.out.println("  No CheckedIn reservations."); return; }
        printReservationTable(checkedIn);
        try {
            int idx = input.readInt("  Select (1-" + checkedIn.size() + ", 0 cancel): ", 0, checkedIn.size());
            if (idx == 0) return;
            Reservation selected = checkedIn.get(idx - 1);
            Bill bill = checkOut.execute(selected.getId(), currentUser);
            System.out.println(bill);
            Guest guest = selected.getGuest();
            System.out.println("  👤 Guest spending updated:");
            System.out.println("     Total Spending : " + guest.getTotalSpending());
            System.out.println("     Loyalty Tier   : " + guest.getLoyaltyTier());
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }

    private void addRoom(Guest currentUser) {
        try {
            String no   = input.readNonEmptyString("  Room number: ");
            RoomType type = input.readEnum("  Room type", RoomType.class);
            int cap     = input.readPositiveInt("  Capacity: ");
            Money rate  = input.readMoney("  Daily rate (TL): ");
            manageRoom.addRoom(no, type, cap, rate, currentUser);
            System.out.println("  ✅ Room added.");
            viewAllRoomsWithSummary(currentUser);
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }

    private void removeRoom(Guest currentUser) {
        viewAllRoomsWithSummary(currentUser);
        try {
            String no = input.readNonEmptyString("  Room number to remove: ");
            manageRoom.removeRoom(no, currentUser);
            System.out.println("  ✅ Room removed.");
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }

    private void doRoomState(String action, Guest currentUser) {
        viewAllRoomsWithSummary(currentUser);
        try {
            String room = input.readNonEmptyString("  Room number: ");
            switch (action) {
                case "markCleaningComplete"  -> roomState.markCleaningComplete(room, currentUser);
                case "placeUnderMaintenance" -> roomState.placeUnderMaintenance(room, currentUser);
                case "completeMaintenance"   -> roomState.completeMaintenance(room, currentUser);
            }
            System.out.println("  ✅ Done.");
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }

    private void revenueReport(Guest currentUser) {
        try {
            DateRange range = input.readReportDateRange();
            Money revenue = revenueReport.execute(range, currentUser);
            System.out.println("\n  💰 Revenue Report (" + range + ")");
            System.out.println("     Total Revenue: " + revenue);
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }

    private void occupancyReport(Guest currentUser) {
        try {
            DateRange range = input.readReportDateRange();
            double rate = occupancyReport.execute(range, currentUser);
            System.out.printf("  🏨 Occupancy Report (%s)%n", range);
            System.out.printf("     Occupancy Rate: %.1f%%%n", rate);
        } catch (Exception e) { System.out.println("  ⚠ " + e.getMessage()); }
    }
}
