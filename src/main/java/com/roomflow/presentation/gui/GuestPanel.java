package com.roomflow.presentation.gui;

import com.roomflow.application.ports.input.*;
import com.roomflow.application.usecases.commands.MakeReservationCommand;
import com.roomflow.domain.entities.*;
import com.roomflow.domain.policies.*;
import com.roomflow.domain.valueobjects.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({"serial", "this-escape"})
public class GuestPanel extends JPanel {

    private final Guest                    currentUser;
    private final MakeReservationUseCase   makeReservationUseCase;
    private final CancelReservationUseCase cancelReservationUseCase;
    private final SearchAvailableRoomsUseCase searchRoomsUseCase;
    private final ViewGuestReservationsUseCase viewReservationsUseCase;
    private final Runnable                 onLogout;

    // Keep searched rooms for reservation
    private List<Room> lastSearchedRooms = new ArrayList<>();
    private java.time.LocalDate lastSearchCheckIn  = null;
    private java.time.LocalDate lastSearchCheckOut = null;
    private List<Reservation> lastReservations = new ArrayList<>();

    public GuestPanel(Guest currentUser,
                      MakeReservationUseCase makeReservationUseCase,
                      CancelReservationUseCase cancelReservationUseCase,
                      SearchAvailableRoomsUseCase searchRoomsUseCase,
                      ViewGuestReservationsUseCase viewReservationsUseCase,
                      Runnable onLogout) {
        this.currentUser              = currentUser;
        this.makeReservationUseCase   = makeReservationUseCase;
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.searchRoomsUseCase       = searchRoomsUseCase;
        this.viewReservationsUseCase  = viewReservationsUseCase;
        this.onLogout                 = onLogout;
        build();
    }

    private void build() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("Guest: " + currentUser.getFullName()
            + " | ID: " + currentUser.getId()
            + " | Loyalty: " + currentUser.getLoyaltyTier()), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Search Rooms",      buildSearchTab());
        tabs.addTab("Make Reservation",  buildMakeReservationTab());
        tabs.addTab("My Reservations",   buildMyReservationsTab());
        tabs.addTab("Cancel Reservation", buildCancelTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ── Search Tab with JTable ────────────────────────────────────────────────

    private JPanel buildSearchTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        JTextField checkInF  = new JTextField(12);
        JTextField checkOutF = new JTextField(12);
        String[] types = {"ALL", "SINGLE", "DOUBLE", "SUITE"};
        JComboBox<String> typeBox = new JComboBox<>(types);

        form.add(new JLabel("Check-in (yyyy-MM-dd):"),  GuiHelper.formGbc(0, 0));
        form.add(checkInF,  GuiHelper.formGbc(1, 0));
        form.add(new JLabel("Check-out (yyyy-MM-dd):"), GuiHelper.formGbc(0, 1));
        form.add(checkOutF, GuiHelper.formGbc(1, 1));
        form.add(new JLabel("Room Type:"),              GuiHelper.formGbc(0, 2));
        form.add(typeBox,   GuiHelper.formGbc(1, 2));

        String[] columns = {"Room No", "Type", "Capacity", "Daily Rate", "State"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JLabel hint = new JLabel("  Select a room and go to 'Make Reservation' tab.");
        hint.setForeground(Color.GRAY);

        JButton searchBtn = new JButton("Search Available Rooms");
        searchBtn.addActionListener(e -> {
            LocalDate ci = GuiHelper.parseDate(this, checkInF.getText(), "Check-in");
            LocalDate co = GuiHelper.parseDate(this, checkOutF.getText(), "Check-out");
            if (ci == null || co == null) return;
            if (!co.isAfter(ci)) { GuiHelper.warn(this, "Check-out must be after check-in."); return; }
            try {
                DateRange range = new DateRange(ci, co);
                String sel = (String) typeBox.getSelectedItem();
                RoomType type = (sel == null || "ALL".equals(sel)) ? null : RoomType.valueOf(sel);
                lastSearchCheckIn  = ci;
                lastSearchCheckOut = co;
                lastSearchedRooms = searchRoomsUseCase.execute(range, type);
                tableModel.setRowCount(0);
                if (lastSearchedRooms.isEmpty()) {
                    GuiHelper.info(this, "No available rooms for selected dates.");
                    return;
                }
                for (Room r : lastSearchedRooms) {
                    tableModel.addRow(new Object[]{
                        r.getRoomNumber(), r.getRoomType().name(),
                        r.getCapacity(), r.getDailyRate(), r.getStateName()
                    });
                }
                hint.setText("  " + lastSearchedRooms.size() + " room(s) found. Select a room, then go to 'Make Reservation'.");
            } catch (Exception ex) {
                GuiHelper.error(this, "Search failed: " + ex.getMessage());
            }
        });

        form.add(searchBtn, GuiHelper.formGbc(0, 3));
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);

        // Store table reference for reservation tab
        putClientProperty("roomTable", table);
        return panel;
    }

    // ── Make Reservation Tab ──────────────────────────────────────────────────

    private JPanel buildMakeReservationTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel form = new JPanel(new GridBagLayout());

        JTextField roomF     = new JTextField(10);
        JTextField checkInF  = new JTextField(12);
        JTextField checkOutF = new JTextField(12);
        JTextField countF    = new JTextField(5);
        String[] policies = {"FLEXIBLE", "NON_REFUNDABLE"};
        JComboBox<String> policyBox = new JComboBox<>(policies);
        JCheckBox breakfastCb = new JCheckBox("Breakfast (+250 TL/night)");
        JCheckBox spaCb       = new JCheckBox("Spa (+500 TL/night)");
        JCheckBox parkingCb   = new JCheckBox("Parking (+150 TL/night)");

        JButton fillBtn = new JButton("Fill from Search Selection ↑");
        fillBtn.setToolTipText("Select a room in Search tab first, then click here");
        fillBtn.addActionListener(e -> {
            // Find the search tab's table via parent
            JTabbedPane tabs = (JTabbedPane) getComponent(1);
            if (tabs == null) return;
            JPanel searchPanel = (JPanel) tabs.getComponentAt(0);
            JTable roomTable = findTable(searchPanel);
            if (roomTable == null || roomTable.getSelectedRow() < 0) {
                GuiHelper.warn(this, "Please select a room in the 'Search Rooms' tab first.");
                return;
            }
            int row = roomTable.getSelectedRow();
            if (row < lastSearchedRooms.size()) {
                Room r = lastSearchedRooms.get(row);
                roomF.setText(r.getRoomNumber());
                if (lastSearchCheckIn  != null) checkInF.setText(lastSearchCheckIn.toString());
                if (lastSearchCheckOut != null) checkOutF.setText(lastSearchCheckOut.toString());
                GuiHelper.info(this, "Room " + r.getRoomNumber() + " selected. Dates auto-filled. Set guest count and confirm.");
            }
        });

        int row = 0;
        form.add(fillBtn, GuiHelper.formGbc(0, row++));
        form.add(new JLabel("Room Number:"),             GuiHelper.formGbc(0, row));
        form.add(roomF, GuiHelper.formGbc(1, row++));
        form.add(new JLabel("Check-in (yyyy-MM-dd):"),   GuiHelper.formGbc(0, row));
        form.add(checkInF, GuiHelper.formGbc(1, row++));
        form.add(new JLabel("Check-out (yyyy-MM-dd):"),  GuiHelper.formGbc(0, row));
        form.add(checkOutF, GuiHelper.formGbc(1, row++));
        form.add(new JLabel("Guest Count:"),             GuiHelper.formGbc(0, row));
        form.add(countF, GuiHelper.formGbc(1, row++));
        form.add(new JLabel("Cancellation Policy:"),     GuiHelper.formGbc(0, row));
        form.add(policyBox, GuiHelper.formGbc(1, row++));
        form.add(new JLabel("Optional Services:"),       GuiHelper.formGbc(0, row));
        JPanel servicePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        servicePanel.add(breakfastCb); servicePanel.add(spaCb); servicePanel.add(parkingCb);
        form.add(servicePanel, GuiHelper.formGbc(1, row++));

        JButton reserveBtn = new JButton("Make Reservation");
        reserveBtn.addActionListener(e -> {
            String roomNo = roomF.getText().trim();
            if (roomNo.isEmpty()) { GuiHelper.warn(this, "Room number is required."); return; }
            LocalDate ci = GuiHelper.parseDate(this, checkInF.getText(), "Check-in");
            LocalDate co = GuiHelper.parseDate(this, checkOutF.getText(), "Check-out");
            if (ci == null || co == null) return;
            if (!co.isAfter(ci)) { GuiHelper.warn(this, "Check-out must be after check-in."); return; }
            int count = GuiHelper.parsePositiveInt(this, countF.getText(), "Guest count");
            if (count < 0) return;

            CancellationPolicy policy = "NON_REFUNDABLE".equals(policyBox.getSelectedItem())
                ? new NonRefundablePolicy() : new FlexiblePolicy();
            List<ServiceType> services = new ArrayList<>();
            if (breakfastCb.isSelected()) services.add(ServiceType.BREAKFAST);
            if (spaCb.isSelected())       services.add(ServiceType.SPA);
            if (parkingCb.isSelected())   services.add(ServiceType.PARKING);

            try {
                DateRange range = new DateRange(ci, co);
                MakeReservationCommand cmd = new MakeReservationCommand(
                    currentUser.getId(), roomNo, range, count, policy, services);
                Reservation res = makeReservationUseCase.execute(cmd);
                GuiHelper.info(this, "✅ Reservation created!\n\nReservation ID: " + res.getId()
                    + "\nRoom: " + res.getRoom().getRoomNumber()
                    + "\nDates: " + res.getDateRange()
                    + "\nPolicy: " + res.getCancellationPolicy().getPolicyName());
                roomF.setText(""); countF.setText("");
            } catch (Exception ex) {
                GuiHelper.error(this, "Reservation failed: " + ex.getMessage());
            }
        });
        form.add(reserveBtn, GuiHelper.formGbc(0, row));
        panel.add(form, BorderLayout.NORTH);
        return panel;
    }

    // ── My Reservations with JTable ───────────────────────────────────────────

    private JPanel buildMyReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] columns = {"Reservation ID", "Room", "Check-in", "Check-out", "State", "Policy"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JButton refreshBtn = new JButton("Refresh My Reservations");
        refreshBtn.addActionListener(e -> {
            try {
                lastReservations = viewReservationsUseCase.getAllReservations(currentUser.getId());
                model.setRowCount(0);
                if (lastReservations.isEmpty()) { GuiHelper.info(this, "No reservations found."); return; }
                for (Reservation r : lastReservations) {
                    model.addRow(new Object[]{
                        r.getId(), r.getRoom().getRoomNumber(),
                        r.getDateRange().getCheckIn(), r.getDateRange().getCheckOut(),
                        r.getStateName(), r.getCancellationPolicy().getPolicyName()
                    });
                }
            } catch (Exception ex) {
                GuiHelper.error(this, "Failed: " + ex.getMessage());
            }
        });
        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        putClientProperty("reservationTable", table);
        return panel;
    }

    // ── Cancel Reservation with table selection ───────────────────────────────

    private JPanel buildCancelTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] columns = {"Reservation ID", "Room", "Check-in", "Check-out", "State", "Policy"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        List<Reservation> cancelList = new ArrayList<>();

        JButton loadBtn = new JButton("Load My Active Reservations");
        loadBtn.addActionListener(e -> {
            try {
                cancelList.clear();
                cancelList.addAll(viewReservationsUseCase.getActiveReservations(currentUser.getId()));
                model.setRowCount(0);
                if (cancelList.isEmpty()) { GuiHelper.info(this, "No active reservations."); return; }
                for (Reservation r : cancelList) {
                    model.addRow(new Object[]{
                        r.getId(), r.getRoom().getRoomNumber(),
                        r.getDateRange().getCheckIn(), r.getDateRange().getCheckOut(),
                        r.getStateName(), r.getCancellationPolicy().getPolicyName()
                    });
                }
            } catch (Exception ex) {
                GuiHelper.error(this, "Failed: " + ex.getMessage());
            }
        });

        JButton cancelBtn = new JButton("Cancel Selected Reservation");
        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { GuiHelper.warn(this, "Select a reservation from the list first."); return; }
            if (row >= cancelList.size()) return;
            Reservation selected = cancelList.get(row);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel reservation " + selected.getId() + "?\n" + selected.getDateRange(),
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                cancelReservationUseCase.execute(selected.getId(), currentUser.getId());
                GuiHelper.info(this, "✅ Reservation " + selected.getId() + " cancelled.");
                cancelList.remove(row);
                model.removeRow(row);
            } catch (Exception ex) {
                GuiHelper.error(this, "Cancellation failed: " + ex.getMessage());
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(loadBtn); btnPanel.add(cancelBtn);
        panel.add(btnPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JTable findTable(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JScrollPane sp) {
                if (sp.getViewport().getView() instanceof JTable t) return t;
            }
            if (c instanceof Container ct) {
                JTable found = findTable(ct);
                if (found != null) return found;
            }
        }
        return null;
    }
}
