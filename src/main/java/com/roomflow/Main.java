package com.roomflow;

import com.roomflow.application.events.ReservationEventPublisher;
import com.roomflow.application.ports.input.*;
import com.roomflow.application.services.*;
import com.roomflow.application.usecases.UseCaseFactory;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.*;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.ports.output.UserRepository;
import com.roomflow.infrastructure.listeners.AuditLogListener;
import com.roomflow.infrastructure.listeners.NotificationListener;
import com.roomflow.infrastructure.notification.ConsoleNotificationAdapter;
import com.roomflow.infrastructure.persistence.*;
import com.roomflow.presentation.console.*;

import java.util.Scanner;

/**
 * COMPOSITION ROOT — the only place in the system where all layers meet.
 * All concrete implementations are wired here; no other class imports infrastructure.
 *
 * Clean Architecture: dependencies flow inward.
 * Domain ← Application ← Infrastructure ← (wired here)
 *                       ← Presentation  ← (wired here)
 */
public class Main {

    public static void main(String[] args) {

        // ── Infrastructure ────────────────────────────────────────────────────
        var roomRepo        = new InMemoryRoomRepository();
        var reservationRepo = new InMemoryReservationRepository();
        var userRepo        = new FileUserRepository();
        var notificationPort = new ConsoleNotificationAdapter();

        // ── Observer: event publisher + listeners ─────────────────────────────
        var eventPublisher = new ReservationEventPublisher();
        eventPublisher.register(new AuditLogListener());
        eventPublisher.register(new NotificationListener(notificationPort));

        // ── Application Services ──────────────────────────────────────────────
        var loyaltyService      = new LoyaltyService();
        var billingService      = new BillingService(loyaltyService);
        var availabilityService = new RoomAvailabilityService(roomRepo, reservationRepo);
        var queryService        = new ReservationQueryService(reservationRepo);
        var authService         = new AuthenticationService(userRepo);

        var authorizationService = new AuthorizationService();

        // ── Use Cases (via factory) ───────────────────────────────────────────
        var makeReservation   = UseCaseFactory.makeMakeReservation(userRepo, roomRepo, reservationRepo, availabilityService, eventPublisher);
        var cancelReservation = UseCaseFactory.makeCancelReservation(reservationRepo, eventPublisher);
        var checkIn           = UseCaseFactory.makeCheckIn(reservationRepo, roomRepo, eventPublisher, authorizationService);
        var checkOut          = UseCaseFactory.makeCheckOut(reservationRepo, roomRepo, userRepo, billingService, eventPublisher, authorizationService);
        var manageRoom        = UseCaseFactory.makeManageRoom(roomRepo, reservationRepo, eventPublisher, authorizationService);
        var roomState         = UseCaseFactory.makeRoomState(roomRepo, eventPublisher, authorizationService);
        var searchRooms       = UseCaseFactory.makeSearchRooms(availabilityService, roomRepo);
        var viewReservations  = UseCaseFactory.makeViewGuestReservations(queryService);
        var viewRooms         = UseCaseFactory.makeViewRoomStatus(roomRepo);
        var revenueReport     = UseCaseFactory.makeRevenueReport(queryService, authorizationService);
        var occupancyReport   = UseCaseFactory.makeOccupancyReport(queryService, roomRepo, authorizationService);
        var getRoomSummary     = UseCaseFactory.makeGetRoomSummary(roomRepo, reservationRepo, authorizationService);
        var viewAllReservations = UseCaseFactory.makeViewAllReservations(queryService, authorizationService);
        var registerUser      = UseCaseFactory.makeRegisterUser(userRepo);
        var loginUser         = UseCaseFactory.makeLogin(authService);

        // ── Seed demo data ────────────────────────────────────────────────────
        seedData(roomRepo, manageRoom, registerUser, userRepo);

        // ── Presentation ──────────────────────────────────────────────────────
        Scanner scanner = new Scanner(System.in);

        var guestConsole = new GuestConsole(makeReservation, cancelReservation,
                                             searchRooms, viewReservations, scanner);
        var receptionistConsole = new ReceptionistConsole(checkIn, checkOut,
                                                           getRoomSummary, roomState, viewAllReservations, scanner);
        var managerConsole = new ManagerConsole(manageRoom, roomState, getRoomSummary,
                                                viewAllReservations, revenueReport, occupancyReport,
                                                checkIn, checkOut, scanner);
        var mainMenu = new MainMenu(loginUser, registerUser,
                                    guestConsole, receptionistConsole,
                                    managerConsole, scanner);
        mainMenu.run();
        scanner.close();
    }

    /** Seeds initial demo rooms and staff accounts if not already in users.txt */
    private static void seedData(RoomRepository roomRepo, ManageRoomUseCase manageRoom,
                                  RegisterUserUseCase registerUser,
                                  com.roomflow.application.ports.output.UserRepository userRepo) {
        // System actor used only during startup seed — bypasses normal auth flow
        Guest systemActor = new Guest("SYSTEM", "System", "Admin",
            "system@roomflow.com", "", Role.MANAGER);

        if (!roomRepo.existsByRoomNumber("101")) {
            manageRoom.addRoom("101", RoomType.SINGLE, 1, new Money(1500), systemActor);
            manageRoom.addRoom("102", RoomType.SINGLE, 1, new Money(1500), systemActor);
            manageRoom.addRoom("201", RoomType.DOUBLE, 2, new Money(2500), systemActor);
            manageRoom.addRoom("202", RoomType.DOUBLE, 2, new Money(2500), systemActor);
            manageRoom.addRoom("301", RoomType.SUITE,  4, new Money(5000), systemActor);
        }
        if (!userRepo.existsById("R001")) {
            registerUser.execute("Ayse", "Yilmaz", "ayse@roomflow.com", "1234", Role.RECEPTIONIST);
        }
        if (!userRepo.existsById("M001")) {
            registerUser.execute("Mehmet", "Demir", "manager@roomflow.com", "1234", Role.MANAGER);
        }
    }
}
