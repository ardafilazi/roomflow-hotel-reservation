package com.roomflow.presentation.gui;

import com.roomflow.application.dto.RoomSummaryDTO;
import com.roomflow.application.ports.input.*;
import com.roomflow.domain.entities.*;
import com.roomflow.domain.valueobjects.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Manager operations panel. All calls go through use case interfaces.
 */
@SuppressWarnings({"serial", "this-escape"})
public class ManagerPanel extends JPanel {

    private final Guest                      currentUser;
    private final ManageRoomUseCase          manageRoomUseCase;
    private final RoomStateUseCase           roomStateUseCase;
    private final GetRoomSummaryUseCase          getRoomSummaryUseCase;
    private final ViewAllReservationsUseCase     viewAllReservationsUseCase;
    private final GenerateRevenueReportUseCase   revenueReportUseCase;
    private final GenerateOccupancyReportUseCase occupancyReportUseCase;
    private final CheckInUseCase             checkInUseCase;
    private final CheckOutUseCase            checkOutUseCase;
    private final Runnable                   onLogout;

    public ManagerPanel(Guest currentUser,
                        ManageRoomUseCase manageRoomUseCase,
                        RoomStateUseCase roomStateUseCase,
                        GetRoomSummaryUseCase getRoomSummaryUseCase,
                        ViewAllReservationsUseCase viewAllReservationsUseCase,
                        GenerateRevenueReportUseCase revenueReportUseCase,
                        GenerateOccupancyReportUseCase occupancyReportUseCase,
                        CheckInUseCase checkInUseCase,
                        CheckOutUseCase checkOutUseCase,
                        Runnable onLogout) {
        this.currentUser                = currentUser;
        this.manageRoomUseCase          = manageRoomUseCase;
        this.roomStateUseCase           = roomStateUseCase;
        this.getRoomSummaryUseCase      = getRoomSummaryUseCase;
        this.viewAllReservationsUseCase = viewAllReservationsUseCase;
        this.revenueReportUseCase       = revenueReportUseCase;
        this.occupancyReportUseCase     = occupancyReportUseCase;
        this.checkInUseCase             = checkInUseCase;
        this.checkOutUseCase            = checkOutUseCase;
        this.onLogout                   = onLogout;
        build();
    }

    private void build() {
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("Manager: " + currentUser.getFullName()), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Active Reservations", buildActiveReservationsTab());
        tabs.addTab("Room Management",   buildRoomManagementTab());
        tabs.addTab("Room Status",       buildRoomStatusTab());
        tabs.addTab("Check-In/Out",      buildCheckInOutTab());
        tabs.addTab("Reports",           buildReportsTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildActiveReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new javax.swing.border.EmptyBorder(12, 12, 12, 12));
        String[] cols = {"Reservation ID", "Room", "Check-in", "Check-out", "State", "Guest"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        JButton btn = new JButton("Refresh Active Reservations");
        btn.addActionListener(e -> {
            try {
                java.util.List<com.roomflow.domain.entities.Reservation> list =
                    viewAllReservationsUseCase.getActive(currentUser);
                model.setRowCount(0);
                if (list.isEmpty()) { GuiHelper.info(this, "No active reservations."); return; }
                for (com.roomflow.domain.entities.Reservation r : list) {
                    model.addRow(new Object[]{r.getId(), r.getRoom().getRoomNumber(),
                        r.getDateRange().getCheckIn(), r.getDateRange().getCheckOut(),
                        r.getStateName(), r.getGuest().getFullName()});
                }
            } catch (Exception ex) {
                GuiHelper.error(this, "Failed: " + ex.getMessage());
            }
        });
        panel.add(btn, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

        private JPanel buildRoomManagementTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Add room
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder("Add Room"));
        JTextField addNoF   = new JTextField(8);
        String[] typeOpts   = {"SINGLE", "DOUBLE", "SUITE"};
        JComboBox<String> typeBox = new JComboBox<>(typeOpts);
        JTextField capF     = new JTextField(5);
        JTextField rateF    = new JTextField(8);

        addPanel.add(new JLabel("Room No:"),   GuiHelper.formGbc(0, 0));
        addPanel.add(addNoF, GuiHelper.formGbc(1, 0));
        addPanel.add(new JLabel("Type:"),      GuiHelper.formGbc(2, 0));
        addPanel.add(typeBox, GuiHelper.formGbc(3, 0));
        addPanel.add(new JLabel("Capacity:"),  GuiHelper.formGbc(0, 1));
        addPanel.add(capF, GuiHelper.formGbc(1, 1));
        addPanel.add(new JLabel("Daily Rate (TL):"), GuiHelper.formGbc(2, 1));
        addPanel.add(rateF, GuiHelper.formGbc(3, 1));

        JButton addBtn = new JButton("Add Room");
        addBtn.addActionListener(e -> {
            String no = addNoF.getText().trim();
            if (no.isEmpty()) { GuiHelper.warn(this, "Room number is required."); return; }
            int cap = GuiHelper.parsePositiveInt(this, capF.getText(), "Capacity");
            if (cap < 0) return;
            double rate = GuiHelper.parsePositiveDouble(this, rateF.getText(), "Daily rate");
            if (rate < 0) return;
            try {
                RoomType type = RoomType.valueOf((String) typeBox.getSelectedItem());
                Room room = manageRoomUseCase.addRoom(no, type, cap, new Money(rate), currentUser);
                GuiHelper.info(this, "✅ Room added: " + room);
                addNoF.setText(""); capF.setText(""); rateF.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Add room failed: " + ex.getMessage());
            }
        });
        GridBagConstraints gc = GuiHelper.formGbc(0, 2);
        gc.gridwidth = 4; gc.anchor = GridBagConstraints.CENTER;
        addPanel.add(addBtn, gc);

        // Remove room
        JPanel removePanel = new JPanel(new GridBagLayout());
        removePanel.setBorder(BorderFactory.createTitledBorder("Remove Room"));
        JTextField removeNoF = new JTextField(10);
        removePanel.add(new JLabel("Room No:"), GuiHelper.formGbc(0, 0));
        removePanel.add(removeNoF, GuiHelper.formGbc(1, 0));
        JButton removeBtn = new JButton("Remove Room");
        removeBtn.addActionListener(e -> {
            String no = removeNoF.getText().trim();
            if (no.isEmpty()) { GuiHelper.warn(this, "Room number is required."); return; }
            int confirm = JOptionPane.showConfirmDialog(this,
                "Remove room " + no + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                manageRoomUseCase.removeRoom(no, currentUser);
                GuiHelper.info(this, "✅ Room " + no + " removed.");
                removeNoF.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Remove room failed: " + ex.getMessage());
            }
        });
        removePanel.add(removeBtn, GuiHelper.formGbc(2, 0));

        JPanel container = new JPanel(new GridLayout(2, 1, 8, 8));
        container.add(addPanel);
        container.add(removePanel);
        panel.add(container, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildRoomStatusTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] columns = {"Room No", "Type", "Capacity", "Daily Rate", "Op. State", "Reservations"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);

        JLabel summaryLabel = new JLabel("  Click Refresh to load rooms.");
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.ITALIC));

        // Room state controls
        JPanel statePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField roomField = new JTextField(8);
        statePanel.add(new JLabel("Room No:"));
        statePanel.add(roomField);
        JButton cleanBtn = new JButton("Cleaning Done");
        JButton maintBtn = new JButton("→ Maintenance");
        JButton doneBtn  = new JButton("Maintenance Done");
        cleanBtn.addActionListener(e -> { doRoomState(roomField, "markCleaningComplete"); refreshTable(model, summaryLabel); });
        maintBtn.addActionListener(e -> { doRoomState(roomField, "placeUnderMaintenance"); refreshTable(model, summaryLabel); });
        doneBtn.addActionListener(e  -> { doRoomState(roomField, "completeMaintenance"); refreshTable(model, summaryLabel); });
        statePanel.add(cleanBtn); statePanel.add(maintBtn); statePanel.add(doneBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable(model, summaryLabel));

        JPanel top = new JPanel(new BorderLayout());
        top.add(summaryLabel, BorderLayout.NORTH);
        top.add(statePanel, BorderLayout.CENTER);
        top.add(refreshBtn, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshTable(javax.swing.table.DefaultTableModel model, JLabel summaryLabel) {
        java.util.List<RoomSummaryDTO> summaries = getRoomSummaryUseCase.execute(currentUser);
        model.setRowCount(0);
        if (summaries.isEmpty()) { summaryLabel.setText("  No rooms in system."); return; }
        long avail = summaries.stream().filter(s -> "Available".equals(s.getRoom().getStateName())).count();
        long occ   = summaries.stream().filter(s -> "Occupied".equals(s.getRoom().getStateName())).count();
        long clean = summaries.stream().filter(s -> "Cleaning".equals(s.getRoom().getStateName())).count();
        long maint = summaries.stream().filter(s -> "Maintenance".equals(s.getRoom().getStateName())).count();
        summaryLabel.setText("  Total: " + summaries.size() + " | Available: " + avail
            + " | Occupied: " + occ + " | Cleaning: " + clean + " | Maintenance: " + maint);
        for (RoomSummaryDTO s : summaries) {
            model.addRow(new Object[]{s.getRoom().getRoomNumber(), s.getRoom().getRoomType().name(),
                s.getRoom().getCapacity(), s.getRoom().getDailyRate(),
                s.getRoom().getStateName(), s.getReservationStatus()});
        }
    }

    private void doRoomState(JTextField roomField, String action) {
        String room = roomField.getText().trim();
        if (room.isEmpty()) { GuiHelper.warn(this, "Room number is required."); return; }
        try {
            switch (action) {
                case "markCleaningComplete"  -> roomStateUseCase.markCleaningComplete(room, currentUser);
                case "placeUnderMaintenance" -> roomStateUseCase.placeUnderMaintenance(room, currentUser);
                case "completeMaintenance"   -> roomStateUseCase.completeMaintenance(room, currentUser);
            }
            GuiHelper.info(this, "✅ Room " + room + " state updated.");
            roomField.setText("");
        } catch (Exception ex) {
            GuiHelper.error(this, "Operation failed: " + ex.getMessage());
        }
    }

    private JPanel buildCheckInOutTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        JTextField ciField = new JTextField(15);
        JTextField coField = new JTextField(15);

        panel.add(new JLabel("Reservation ID (Check-In):"), GuiHelper.formGbc(0, 0));
        panel.add(ciField, GuiHelper.formGbc(1, 0));
        JButton ciBtn = new JButton("Check In");
        ciBtn.addActionListener(e -> {
            String id = ciField.getText().trim();
            if (id.isEmpty()) { GuiHelper.warn(this, "Reservation ID is required."); return; }
            try {
                checkInUseCase.execute(id, currentUser);
                GuiHelper.info(this, "✅ Check-in complete for reservation " + id);
                ciField.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Check-in failed: " + ex.getMessage());
            }
        });
        panel.add(ciBtn, GuiHelper.formGbc(2, 0));

        panel.add(new JLabel("Reservation ID (Check-Out):"), GuiHelper.formGbc(0, 1));
        panel.add(coField, GuiHelper.formGbc(1, 1));
        JButton coBtn = new JButton("Check Out");
        coBtn.addActionListener(e -> {
            String id = coField.getText().trim();
            if (id.isEmpty()) { GuiHelper.warn(this, "Reservation ID is required."); return; }
            try {
                Bill bill = checkOutUseCase.execute(id, currentUser);
                GuiHelper.info(this, "✅ Check-out complete!\nTotal: " + bill.getTotalAmount());
                coField.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Check-out failed: " + ex.getMessage());
            }
        });
        panel.add(coBtn, GuiHelper.formGbc(2, 1));
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JTextField startF = new JTextField(12);
        JTextField endF   = new JTextField(12);
        JTextArea  result = new JTextArea(6, 40);
        result.setEditable(false);
        result.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        panel.add(new JLabel("Start date (yyyy-MM-dd):"), GuiHelper.formGbc(0, 0));
        panel.add(startF, GuiHelper.formGbc(1, 0));
        panel.add(new JLabel("End date (yyyy-MM-dd):"),   GuiHelper.formGbc(0, 1));
        panel.add(endF, GuiHelper.formGbc(1, 1));

        JButton revenueBtn = new JButton("Revenue Report");
        revenueBtn.addActionListener(e -> {
            LocalDate s = GuiHelper.parseDate(this, startF.getText(), "Start date");
            LocalDate en = GuiHelper.parseDate(this, endF.getText(), "End date");
            if (s == null || en == null) return;
            if (!en.isAfter(s)) { GuiHelper.warn(this, "End date must be after start date."); return; }
            try {
                Money revenue = revenueReportUseCase.execute(new DateRange(s, en), currentUser);
                result.setText("Revenue Report (" + s + " → " + en + ")\n\nTotal Revenue: " + revenue);
            } catch (Exception ex) {
                GuiHelper.error(this, "Report failed: " + ex.getMessage());
            }
        });

        JButton occupancyBtn = new JButton("Occupancy Report");
        occupancyBtn.addActionListener(e -> {
            LocalDate s = GuiHelper.parseDate(this, startF.getText(), "Start date");
            LocalDate en = GuiHelper.parseDate(this, endF.getText(), "End date");
            if (s == null || en == null) return;
            if (!en.isAfter(s)) { GuiHelper.warn(this, "End date must be after start date."); return; }
            try {
                double rate = occupancyReportUseCase.execute(new DateRange(s, en), currentUser);
                result.setText(String.format("Occupancy Report (%s → %s)%n%nOccupancy Rate: %.1f%%", s, en, rate));
            } catch (Exception ex) {
                GuiHelper.error(this, "Report failed: " + ex.getMessage());
            }
        });

        GridBagConstraints btnGbc = GuiHelper.formGbc(0, 2);
        panel.add(revenueBtn,   btnGbc);
        btnGbc = GuiHelper.formGbc(1, 2);
        panel.add(occupancyBtn, btnGbc);

        GridBagConstraints areaGbc = GuiHelper.formGbc(0, 3);
        areaGbc.gridwidth = 2;
        areaGbc.fill = GridBagConstraints.BOTH;
        areaGbc.weightx = 1; areaGbc.weighty = 1;
        panel.add(new JScrollPane(result), areaGbc);
        return panel;
    }
}
