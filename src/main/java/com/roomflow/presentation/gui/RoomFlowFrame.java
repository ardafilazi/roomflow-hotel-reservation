package com.roomflow.presentation.gui;

import com.roomflow.application.ports.input.*;
import com.roomflow.domain.entities.Guest;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window. Uses CardLayout to switch between panels.
 * Receives all use case interfaces — never touches infrastructure directly.
 *
 * Clean Architecture: GUI → Application Input Ports → Use Case Impls → Domain
 */
@SuppressWarnings({"serial", "this-escape"})
public class RoomFlowFrame extends JFrame {

    // ── Use case references (injected at construction) ──────────────────────
    private final LoginUseCase                   loginUseCase;
    private final RegisterUserUseCase            registerUseCase;
    private final MakeReservationUseCase         makeReservationUseCase;
    private final CancelReservationUseCase       cancelReservationUseCase;
    private final SearchAvailableRoomsUseCase    searchRoomsUseCase;
    private final ViewGuestReservationsUseCase   viewReservationsUseCase;
    private final CheckInUseCase                 checkInUseCase;
    private final CheckOutUseCase                checkOutUseCase;
    private final ViewRoomStatusUseCase          viewRoomStatusUseCase;
    private final RoomStateUseCase               roomStateUseCase;
    private final ManageRoomUseCase              manageRoomUseCase;
    private final GenerateRevenueReportUseCase   revenueReportUseCase;
    private final GenerateOccupancyReportUseCase occupancyReportUseCase;
    private final GetRoomSummaryUseCase             getRoomSummaryUseCase;
    private final ViewAllReservationsUseCase        viewAllReservationsUseCase;

    // ── Layout ───────────────────────────────────────────────────────────────
    private final CardLayout   cardLayout = new CardLayout();
    private final JPanel       cardPanel  = new JPanel(cardLayout);

    private static final String CARD_LOGIN       = "LOGIN";
    private static final String CARD_GUEST       = "GUEST";
    private static final String CARD_RECEPTIONIST = "RECEPTIONIST";
    private static final String CARD_MANAGER     = "MANAGER";

    public RoomFlowFrame(
            LoginUseCase loginUseCase,
            RegisterUserUseCase registerUseCase,
            MakeReservationUseCase makeReservationUseCase,
            CancelReservationUseCase cancelReservationUseCase,
            SearchAvailableRoomsUseCase searchRoomsUseCase,
            ViewGuestReservationsUseCase viewReservationsUseCase,
            CheckInUseCase checkInUseCase,
            CheckOutUseCase checkOutUseCase,
            ViewRoomStatusUseCase viewRoomStatusUseCase,
            RoomStateUseCase roomStateUseCase,
            ManageRoomUseCase manageRoomUseCase,
            GetRoomSummaryUseCase          getRoomSummaryUseCase,
            ViewAllReservationsUseCase     viewAllReservationsUseCase,
            GenerateRevenueReportUseCase   revenueReportUseCase,
            GenerateOccupancyReportUseCase occupancyReportUseCase) {

        this.loginUseCase            = loginUseCase;
        this.registerUseCase         = registerUseCase;
        this.makeReservationUseCase  = makeReservationUseCase;
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.searchRoomsUseCase      = searchRoomsUseCase;
        this.viewReservationsUseCase = viewReservationsUseCase;
        this.checkInUseCase          = checkInUseCase;
        this.checkOutUseCase         = checkOutUseCase;
        this.viewRoomStatusUseCase   = viewRoomStatusUseCase;
        this.roomStateUseCase        = roomStateUseCase;
        this.manageRoomUseCase       = manageRoomUseCase;
        this.revenueReportUseCase    = revenueReportUseCase;
        this.occupancyReportUseCase      = occupancyReportUseCase;
        this.getRoomSummaryUseCase       = getRoomSummaryUseCase;
        this.viewAllReservationsUseCase  = viewAllReservationsUseCase;

        initFrame();
    }

    private void initFrame() {
        setTitle("RoomFlow — Hotel Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(700, 500));

        // Login panel is the first card
        LoginPanel loginPanel = new LoginPanel(loginUseCase, registerUseCase, this::onLoginSuccess);
        cardPanel.add(loginPanel, CARD_LOGIN);

        add(cardPanel, BorderLayout.CENTER);
        cardLayout.show(cardPanel, CARD_LOGIN);
    }

    /** Called by LoginPanel when authentication succeeds. Routes to role-specific panel. */
    void onLoginSuccess(Guest user) {
        // Remove old role panels and rebuild for this user (fresh state)
        cardPanel.remove(getComponentByName(CARD_GUEST));
        cardPanel.remove(getComponentByName(CARD_RECEPTIONIST));
        cardPanel.remove(getComponentByName(CARD_MANAGER));

        switch (user.getRole()) {
            case GUEST -> {
                GuestPanel guestPanel = new GuestPanel(user,
                    makeReservationUseCase, cancelReservationUseCase,
                    searchRoomsUseCase, viewReservationsUseCase,
                    this::logout);
                guestPanel.setName(CARD_GUEST);
                cardPanel.add(guestPanel, CARD_GUEST);
                cardLayout.show(cardPanel, CARD_GUEST);
            }
            case RECEPTIONIST -> {
                ReceptionistPanel receptionistPanel = new ReceptionistPanel(user,
                    checkInUseCase, checkOutUseCase,
                    getRoomSummaryUseCase, roomStateUseCase,
                    viewAllReservationsUseCase,
                    this::logout);
                receptionistPanel.setName(CARD_RECEPTIONIST);
                cardPanel.add(receptionistPanel, CARD_RECEPTIONIST);
                cardLayout.show(cardPanel, CARD_RECEPTIONIST);
            }
            case MANAGER -> {
                ManagerPanel managerPanel = new ManagerPanel(user,
                    manageRoomUseCase, roomStateUseCase,
                    getRoomSummaryUseCase, viewAllReservationsUseCase,
                    revenueReportUseCase, occupancyReportUseCase,
                    checkInUseCase, checkOutUseCase,
                    this::logout);
                managerPanel.setName(CARD_MANAGER);
                cardPanel.add(managerPanel, CARD_MANAGER);
                cardLayout.show(cardPanel, CARD_MANAGER);
            }
        }

        revalidate();
        repaint();
    }

    void logout() {
        cardLayout.show(cardPanel, CARD_LOGIN);
    }

    private Component getComponentByName(String name) {
        for (Component c : cardPanel.getComponents()) {
            if (name.equals(c.getName())) return c;
        }
        return new JPanel(); // dummy — safe to remove
    }
}
