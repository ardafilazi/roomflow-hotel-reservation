package com.roomflow.presentation.console;

import com.roomflow.application.ports.input.*;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.Role;

import java.util.Scanner;

public class MainMenu {

    private final LoginUseCase        login;
    private final RegisterUserUseCase register;
    private final GuestConsole        guestConsole;
    private final ReceptionistConsole receptionistConsole;
    private final ManagerConsole      managerConsole;
    private final ConsoleInputHelper  input;

    public MainMenu(LoginUseCase login, RegisterUserUseCase register,
                    GuestConsole guestConsole,
                    ReceptionistConsole receptionistConsole,
                    ManagerConsole managerConsole,
                    Scanner scanner) {
        this.login               = login;
        this.register            = register;
        this.guestConsole        = guestConsole;
        this.receptionistConsole = receptionistConsole;
        this.managerConsole      = managerConsole;
        this.input               = new ConsoleInputHelper(scanner);
    }

    public void run() {
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║   Welcome to RoomFlow v1.0       ║");
        System.out.println("╚══════════════════════════════════╝");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Login");
            System.out.println("2. Register (Guest)");
            System.out.println("0. Exit");
            String choice = input.readMenuChoice();
            switch (choice) {
                case "1" -> handleLogin();
                case "2" -> handleRegister();
                case "0" -> { running = false; System.out.println("Goodbye!"); }
                default  -> System.out.println("  ⚠ Invalid choice. Please enter 1, 2, or 0.");
            }
        }
    }

    private void handleLogin() {
        try {
            String id  = input.readNonEmptyString("User ID or Email: ");
            String pwd = input.readNonEmptyString("Password: ");
            Guest user = login.execute(id, pwd);
            System.out.println("✅ Welcome, " + user.getFullName()
                + " [" + user.getRole() + "] | Tier: " + user.getLoyaltyTier());
            routeToConsole(user);
        } catch (Exception e) {
            System.out.println("  ⚠ Login failed: " + e.getMessage());
        }
    }

    private void handleRegister() {
        try {
            String name    = input.readPersonName("Name: ");
            String surname = input.readPersonName("Surname: ");
            String email   = input.readEmail("Email: ");
            String pwd     = input.readSafePassword("Password: ");
            Guest guest = register.execute(name, surname, email, pwd, Role.GUEST);
            System.out.println("✅ Registered! Your ID: " + guest.getId());
        } catch (Exception e) {
            System.out.println("  ⚠ Registration failed: " + e.getMessage());
        }
    }

    private void routeToConsole(Guest user) {
        switch (user.getRole()) {
            case GUEST        -> guestConsole.show(user);
            case RECEPTIONIST -> receptionistConsole.show(user);
            case MANAGER      -> managerConsole.show(user);
        }
    }
}
