package com.roomflow.presentation.gui;

import com.roomflow.application.dto.RoomSummaryDTO;
import com.roomflow.application.ports.input.*;
import com.roomflow.domain.entities.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Receptionist operations panel. All calls go through use case interfaces.
 */
@SuppressWarnings({"serial", "this-escape"})
public class ReceptionistPanel extends JPanel {

    private final Guest               currentUser;
    private final CheckInUseCase      checkInUseCase;
    private final CheckOutUseCase     checkOutUseCase;
    private final GetRoomSummaryUseCase getRoomSummaryUseCase;
    private final RoomStateUseCase           roomStateUseCase;
    private final ViewAllReservationsUseCase viewAllReservationsUseCase;
    private final Runnable            onLogout;

    public ReceptionistPanel(Guest currentUser,
                              CheckInUseCase checkInUseCase,
                              CheckOutUseCase checkOutUseCase,
                              GetRoomSummaryUseCase getRoomSummaryUseCase,
                              RoomStateUseCase roomStateUseCase,
                              ViewAllReservationsUseCase viewAllReservationsUseCase,
                              Runnable onLogout) {
        this.currentUser                 = currentUser;
        this.checkInUseCase              = checkInUseCase;
        this.checkOutUseCase             = checkOutUseCase;
        this.getRoomSummaryUseCase           = getRoomSummaryUseCase;
        this.roomStateUseCase            = roomStateUseCase;
        this.viewAllReservationsUseCase  = viewAllReservationsUseCase;
        this.onLogout                    = onLogout;
        build();
    }

    private void build() {
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("Receptionist: " + currentUser.getFullName()), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Active Reservations",   buildActiveReservationsTab());
        tabs.addTab("Check-In / Check-Out", buildCheckInOutTab());
        tabs.addTab("Room Status",           buildRoomStatusTab());
        tabs.addTab("Room State Transitions", buildRoomStateTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildActiveReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new javax.swing.border.EmptyBorder(12, 12, 12, 12));
        String[] columns = {"Reservation ID", "Room No", "Check-in", "Check-out", "State", "Guest"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        JButton refreshBtn = new JButton("Refresh Active Reservations");
        refreshBtn.addActionListener(e -> {
            try {
                java.util.List<com.roomflow.domain.entities.Reservation> list =
                    viewAllReservationsUseCase.getActive(currentUser);
                model.setRowCount(0);
                if (list.isEmpty()) { GuiHelper.info(this, "No active reservations."); return; }
                for (com.roomflow.domain.entities.Reservation r : list) {
                    model.addRow(new Object[]{
                        r.getId(), r.getRoom().getRoomNumber(),
                        r.getDateRange().getCheckIn(), r.getDateRange().getCheckOut(),
                        r.getStateName(), r.getGuest().getFullName()
                    });
                }
            } catch (Exception ex) {
                GuiHelper.error(this, "Failed: " + ex.getMessage());
            }
        });
        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

        private JPanel buildCheckInOutTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JTextField checkInIdField  = new JTextField(15);
        JTextField checkOutIdField = new JTextField(15);

        panel.add(new JLabel("Reservation ID:"), GuiHelper.formGbc(0, 0));
        panel.add(checkInIdField, GuiHelper.formGbc(1, 0));

        JButton checkInBtn = new JButton("Check In");
        checkInBtn.addActionListener(e -> {
            String id = checkInIdField.getText().trim();
            if (id.isEmpty()) { GuiHelper.warn(this, "Reservation ID is required."); return; }
            try {
                Reservation res = checkInUseCase.execute(id, currentUser);
                GuiHelper.info(this, "✅ Checked in: " + res.getGuest().getFullName()
                    + "\nRoom: " + res.getRoom().getRoomNumber());
                checkInIdField.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Check-in failed: " + ex.getMessage());
            }
        });
        panel.add(checkInBtn, GuiHelper.formGbc(2, 0));

        // Separator
        GridBagConstraints sep = GuiHelper.formGbc(0, 1);
        sep.gridwidth = 3; sep.insets = new Insets(12, 6, 4, 6);
        panel.add(new JSeparator(), sep);

        panel.add(new JLabel("Reservation ID:"), GuiHelper.formGbc(0, 2));
        panel.add(checkOutIdField, GuiHelper.formGbc(1, 2));

        JButton checkOutBtn = new JButton("Check Out");
        checkOutBtn.addActionListener(e -> {
            String id = checkOutIdField.getText().trim();
            if (id.isEmpty()) { GuiHelper.warn(this, "Reservation ID is required."); return; }
            try {
                Bill bill = checkOutUseCase.execute(id, currentUser);
                GuiHelper.info(this, "✅ Check-out complete!\n" + bill.toString());
                checkOutIdField.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Check-out failed: " + ex.getMessage());
            }
        });
        panel.add(checkOutBtn, GuiHelper.formGbc(2, 2));

        return panel;
    }

    private JPanel buildRoomStatusTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        String[] columns = {"Room No", "Type", "Capacity", "Daily Rate", "Operational State", "Reservations"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        JButton refreshBtn = new JButton("Refresh Room Status");
        refreshBtn.addActionListener(e -> {
            java.util.List<RoomSummaryDTO> summaries = getRoomSummaryUseCase.execute(currentUser);
            model.setRowCount(0);
            if (summaries.isEmpty()) { GuiHelper.info(this, "No rooms in system."); return; }
            for (RoomSummaryDTO s : summaries) {
                model.addRow(new Object[]{
                    s.getRoom().getRoomNumber(), s.getRoom().getRoomType().name(),
                    s.getRoom().getCapacity(), s.getRoom().getDailyRate(),
                    s.getRoom().getStateName(), s.getReservationStatus()});
            }
        });
        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRoomStateTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        JTextField roomField = new JTextField(12);

        panel.add(new JLabel("Room Number:"), GuiHelper.formGbc(0, 0));
        panel.add(roomField, GuiHelper.formGbc(1, 0));

        String[] actions = {"Mark Cleaning Complete", "Place Under Maintenance", "Complete Maintenance"};
        for (int i = 0; i < actions.length; i++) {
            final int idx = i;
            JButton btn = new JButton(actions[i]);
            btn.addActionListener(e -> {
                String room = roomField.getText().trim();
                if (room.isEmpty()) { GuiHelper.warn(this, "Room number is required."); return; }
                try {
                    switch (idx) {
                        case 0 -> roomStateUseCase.markCleaningComplete(room, currentUser);
                        case 1 -> roomStateUseCase.placeUnderMaintenance(room, currentUser);
                        case 2 -> roomStateUseCase.completeMaintenance(room, currentUser);
                    }
                    GuiHelper.info(this, "✅ " + actions[idx] + " — Room " + room + " updated.");
                    roomField.setText("");
                } catch (Exception ex) {
                    GuiHelper.error(this, "Operation failed: " + ex.getMessage());
                }
            });
            panel.add(btn, GuiHelper.formGbc(0, i + 1));
        }
        return panel;
    }
}
