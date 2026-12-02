package com.roomflow.presentation.gui;

import com.roomflow.application.ports.input.LoginUseCase;
import com.roomflow.application.ports.input.RegisterUserUseCase;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.Role;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Login and guest registration panel.
 * Calls LoginUseCase and RegisterUserUseCase only — no infrastructure access.
 */
@SuppressWarnings({"serial", "this-escape"})
public class LoginPanel extends JPanel {

    private final LoginUseCase       loginUseCase;
    private final RegisterUserUseCase registerUseCase;
    private final Consumer<Guest>    onSuccess;

    // Login fields
    private final JTextField     idField       = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    // Register fields
    private final JTextField nameField     = new JTextField(15);
    private final JTextField surnameField  = new JTextField(15);
    private final JTextField emailField    = new JTextField(15);
    private final JTextField regIdField    = new JTextField(15);
    private final JPasswordField regPassField = new JPasswordField(15);

    public LoginPanel(LoginUseCase loginUseCase,
                      RegisterUserUseCase registerUseCase,
                      Consumer<Guest> onSuccess) {
        this.loginUseCase   = loginUseCase;
        this.registerUseCase = registerUseCase;
        this.onSuccess      = onSuccess;
        build();
    }

    private void build() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(30, 50, 30, 50));

        // Title
        JLabel title = new JLabel("RoomFlow", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // Tab pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Login", buildLoginTab());
        tabs.addTab("Register (Guest)", buildRegisterTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildLoginTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = defaultGbc();

        gbc.gridy = 0; panel.add(new JLabel("User ID:"), gbc);
        gbc.gridx = 1; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> handleLogin());
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginBtn, gbc);

        // Default button on Enter
        getRootPane();
        return panel;
    }

    private JPanel buildRegisterTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = defaultGbc();

        String[] labels = {"Name:", "Surname:", "Email:", "Password:"};
        JComponent[] fields = {nameField, surnameField, emailField, regPassField};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1;
            panel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        JButton regBtn = new JButton("Register");
        regBtn.addActionListener(e -> handleRegister());
        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(regBtn, gbc);
        return panel;
    }

    private void handleLogin() {
        String id  = idField.getText().trim();
        String pwd = new String(passwordField.getPassword()).trim();
        if (id.isEmpty() || pwd.isEmpty()) {
            GuiHelper.warn(this, "User ID or email and password cannot be empty.");
            return;
        }
        try {
            Guest user = loginUseCase.execute(id, pwd);
            onSuccess.accept(user);
        } catch (Exception ex) {
            GuiHelper.warn(this, "Login failed: " + ex.getMessage());
        }
    }

    private void handleRegister() {
        String name    = nameField.getText().trim();
        String surname = surnameField.getText().trim();
        String email   = emailField.getText().trim();
        String pwd     = new String(regPassField.getPassword()).trim();

        String nameErr    = GuiHelper.validatePersonName(name, "Name");
        String surnameErr = GuiHelper.validatePersonName(surname, "Surname");
        String emailErr   = GuiHelper.validateEmail(email);
        String pwdErr     = GuiHelper.validateSafeText(pwd, "Password");

        if (nameErr    != null) { GuiHelper.warn(this, nameErr);    return; }
        if (surnameErr != null) { GuiHelper.warn(this, surnameErr); return; }
        if (emailErr   != null) { GuiHelper.warn(this, emailErr);   return; }
        if (pwdErr     != null) { GuiHelper.warn(this, pwdErr);     return; }
        try {
            Guest guest = registerUseCase.execute(name, surname, email, pwd, Role.GUEST);
            GuiHelper.info(this, "Registration successful! Your ID: " + guest.getId());
            nameField.setText(""); surnameField.setText("");
            emailField.setText(""); regPassField.setText("");
        } catch (Exception ex) {
            GuiHelper.warn(this, "Registration failed: " + ex.getMessage());
        }
    }

    private GridBagConstraints defaultGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        return gbc;
    }
}
