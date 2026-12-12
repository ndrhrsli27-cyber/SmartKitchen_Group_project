package com.smartkitchen.view;

import com.smartkitchen.controller.LoginController;
import com.smartkitchen.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Screen 1: Log In. */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final LoginController controller = new LoginController();
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JButton loginButton = new JButton("Log In");

    public LoginFrame() {
        super("SmartKitchen - Log In");
        buildScreen();
        loginButton.addActionListener(e -> UiUtil.safely(this, this::logIn));
        getRootPane().setDefaultButton(loginButton);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void buildScreen() {
        JLabel title = new JLabel("SmartKitchen", SwingConstants.CENTER);
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(UiTheme.GREEN);
        JLabel tagline = new JLabel("Track what you have. Waste less.", SwingConstants.CENTER);
        tagline.setForeground(Color.GRAY);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(title, BorderLayout.CENTER);
        header.add(tagline, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Username:"), c);
        c.gridx = 1;
        form.add(usernameField, c);
        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Password:"), c);
        c.gridx = 1;
        form.add(passwordField, c);

        JPanel buttonRow = new JPanel();
        buttonRow.add(loginButton);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttonRow, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void logIn() {
        char[] password = passwordField.getPassword();
        Optional<User> user = controller.authenticate(usernameField.getText(), new String(password));
        Arrays.fill(password, '\0');
        if (user.isPresent()) {
            new DashboardFrame(user.get()).setVisible(true);
            dispose();
        } else {
            UiUtil.showError(this, "Invalid username or password.");
            passwordField.setText("");
        }
    }
}
