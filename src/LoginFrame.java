
import dao.UserDAO;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel messageLabel =
            new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame() {
        setTitle("Campus Maintenance Management System");
        setSize(460, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel(
                "CAMPUS MAINTENANCE MANAGEMENT",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 17));

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 15));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");

        JPanel bottom = new JPanel(new GridLayout(2, 1, 5, 5));
        bottom.add(loginButton);
        bottom.add(messageLabel);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);
        mainPanel.add(bottom, BorderLayout.SOUTH);

        add(mainPanel);

        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton);

        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Enter username and password.");
            return;
        }

        messageLabel.setText("Checking login...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws SQLException {
                return new UserDAO().login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();

                    if (user == null) {
                        messageLabel.setText(
                                "Invalid username or password.");
                        return;
                    }

                    new DashboardFrame(user);
dispose();

                    // Dashboard navigation will be added next.

                } catch (Exception ex) {
                    messageLabel.setText("Login failed.");

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            ex.getMessage(),
                            "Login Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
