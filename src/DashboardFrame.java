
import models.User;
import dao.ComplaintDAO;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class DashboardFrame extends JFrame {

    private final User user;

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("Campus Maintenance - " + user.getRole());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel(
                user.getRole() + " DASHBOARD",
                SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel welcome = new JLabel(
                "Welcome, " + user.getName(),
                SwingConstants.CENTER);
        welcome.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.add(heading);
        header.add(welcome);

        JPanel menu = new JPanel(new GridLayout(0, 2, 15, 15));
        menu.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        String role = user.getRole().toUpperCase();

        switch (role) {
            case "ADMIN":
                addMenuButton(menu, "View All Complaints");
                addMenuButton(menu, "Assign Technician");
                addMenuButton(menu, "Update Complaint Status");
                addMenuButton(menu, "View Statistics");
                addMenuButton(menu, "Complaint History");
                addMenuButton(menu, "View Student Feedback");
                addMenuButton(menu, "View Technicians");
                addMenuButton(menu, "Add Technician");
                break;

            case "STUDENT":
            case "FACULTY":
                addMenuButton(menu, "Raise a Complaint");
                addMenuButton(menu, "View My Complaints");
                addMenuButton(menu, "Track Complaint Status");
                addMenuButton(menu, "Submit Feedback");
                break;

            case "TECHNICIAN":
                addMenuButton(menu, "View Assigned Complaints");
                addMenuButton(menu, "Update Complaint Progress");
                break;

            default:
                JOptionPane.showMessageDialog(
                        this, "Unknown user role: " + role);
                dispose();
                return;
        }

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        JPanel footer = new JPanel();
        footer.add(logoutButton);

        add(header, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    





private void addMenuButton(JPanel panel, String buttonText) {
    JButton button = new JButton(buttonText);
    button.setFont(new Font("Arial", Font.PLAIN, 14));

    button.addActionListener(e -> {
        try {
            if (buttonText.equals("View All Complaints")) {

                String text = new ComplaintDAO().getAllComplaintsText();
                showTextWindow("All Complaints", text);

            } else if (buttonText.equals("Raise a Complaint")) {

                showRaiseComplaintForm();

            } else if (buttonText.equals("View My Complaints")) {

                String text = new ComplaintDAO().getMyComplaintsText(
                        user.getUserId());
                showTextWindow("My Complaints", text);

            } else if (buttonText.equals("Track Complaint Status")) {

                String input = JOptionPane.showInputDialog(
                        this, "Enter your Complaint ID:");

                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int complaintId = Integer.parseInt(input.trim());

                        String text = new ComplaintDAO()
                                .trackComplaintStatus(
                                        complaintId, user.getUserId());

                        JOptionPane.showMessageDialog(
                                this, text, "Complaint Status",
                                JOptionPane.INFORMATION_MESSAGE);

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                                this, "Enter a valid numeric Complaint ID.");
                    }
                }

            } else if (buttonText.equals("Submit Feedback")) {

                String complaintInput = JOptionPane.showInputDialog(
                        this, "Enter your Complaint ID:");

                if (complaintInput != null
                        && !complaintInput.trim().isEmpty()) {

                    try {
                        int complaintId = Integer.parseInt(
                                complaintInput.trim());

                        String ratingInput = JOptionPane.showInputDialog(
                                this, "Give a rating from 1 to 5:");

                        if (ratingInput != null
                                && !ratingInput.trim().isEmpty()) {

                            int rating = Integer.parseInt(
                                    ratingInput.trim());

                            if (rating < 1 || rating > 5) {
                                JOptionPane.showMessageDialog(
                                        this,
                                        "Rating must be between 1 and 5.");
                            } else {
                                String comments =
                                        JOptionPane.showInputDialog(
                                                this,
                                                "Enter your comments:");

                                if (comments != null) {
                                    new ComplaintDAO().submitFeedback(
                                            complaintId,
                                            user.getUserId(),
                                            rating,
                                            comments);
                                }
                            }
                        }

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                                this, "Enter valid numeric values.");
                    }
                }
            } else if (buttonText.equals("Assign Technician")) {

    showAssignTechnicianForm();
    } else if (buttonText.equals("Update Complaint Status")) {
    showUpdateComplaintStatusForm();

    } else if (buttonText.equals("View Statistics")) {

    String text = new ComplaintDAO().getStatisticsText();
    showTextWindow("Complaint Statistics", text);
           

} else if (buttonText.equals("Complaint History")) {

    String input = JOptionPane.showInputDialog(
            this, "Enter Complaint ID:");

    if (input != null && !input.trim().isEmpty()) {
        try {
            int complaintId = Integer.parseInt(input.trim());

            String text = new ComplaintDAO()
                    .getComplaintHistoryText(complaintId);

            showTextWindow("Complaint History", text);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid numeric Complaint ID.");
        }
    }

} else if (buttonText.equals("View Student Feedback")) {

    try {
        String text = new ComplaintDAO().getAllFeedbackText();
        showTextWindow("Student Feedback", text);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            DashboardFrame.this,
            "Unable to load feedback: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

} else if (buttonText.equals("View Technicians")) {

    try {
        String text = new ComplaintDAO().getTechniciansText();
        showTextWindow("Technicians", text);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            DashboardFrame.this,
            "Unable to load technicians: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

} else if (buttonText.equals("Add Technician")) {

    showAddTechnicianForm();

} else if (buttonText.equals("View Assigned Complaints")) {

    String text = new ComplaintDAO()
            .getAssignedComplaintsText(user.getUserId());

    showTextWindow("Assigned Complaints", text);

    } else if (buttonText.equals("Update Complaint Progress")) {

    showUpdateComplaintProgressForm();

} else {
                JOptionPane.showMessageDialog(
                        this,
                        buttonText + " feature selected.",
                        "Campus Maintenance",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to complete the operation:\n"
                            + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    });

    panel.add(button);
}


private void showUpdateComplaintStatusForm() {
    JTextField complaintField = new JTextField(15);

    JComboBox<String> statusBox = new JComboBox<>(
            new String[]{
                "ASSIGNED",
                "IN_PROGRESS",
                "RESOLVED",
                "CLOSED"
            });

    JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));

    form.add(new JLabel("Complaint ID:"));
    form.add(complaintField);

    form.add(new JLabel("New Status:"));
    form.add(statusBox);

    int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Update Complaint Status",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    try {
        int complaintId = Integer.parseInt(
                complaintField.getText().trim());

        if (complaintId <= 0) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid Complaint ID.");
            return;
        }

        String newStatus = (String) statusBox.getSelectedItem();

        boolean success = new ComplaintDAO().updateComplaintStatus(
                complaintId, newStatus, user.getUserId());

        if (success) {
            JOptionPane.showMessageDialog(
                    this, "Complaint status updated successfully!");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Status update failed. Check the Complaint ID.");
        }

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
                this, "Enter a numeric Complaint ID.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                "Unable to update status:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

private void showAssignTechnicianForm() {
    JTextField complaintField = new JTextField(15);
    JTextField technicianField = new JTextField(15);

    JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));

    form.add(new JLabel("Complaint ID:"));
    form.add(complaintField);

    form.add(new JLabel("Technician ID:"));
    form.add(technicianField);

    int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Assign Technician",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    try {
        int complaintId = Integer.parseInt(
                complaintField.getText().trim());

        int technicianId = Integer.parseInt(
                technicianField.getText().trim());

        if (complaintId <= 0 || technicianId <= 0) {
            JOptionPane.showMessageDialog(
                    this, "Enter valid positive ID numbers.");
            return;
        }

        boolean success = new ComplaintDAO().assignTechnician(
                complaintId, technicianId, user.getUserId());

        if (success) {
            JOptionPane.showMessageDialog(
                    this, "Technician assigned successfully!");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Assignment failed. Check the complaint and technician IDs.");
        }

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
                this, "Enter numeric values for both IDs.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                "Unable to assign technician:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

private void showTextWindow(String title, String content) {
    JTextArea textArea = new JTextArea(content, 20, 50);
    textArea.setEditable(false);
    textArea.setCaretPosition(0);

    JOptionPane.showMessageDialog(
            this,
            new JScrollPane(textArea),
            title,
            JOptionPane.INFORMATION_MESSAGE);
}


private void showRaiseComplaintForm() {
    JComboBox<String> categoryBox = new JComboBox<>(
            new String[]{"IT", "ELECTRICAL", "PLUMBING",
                         "CLEANING", "FURNITURE", "OTHER"});

    JTextArea descriptionArea = new JTextArea(4, 20);
    JTextField locationField = new JTextField(20);

    JComboBox<String> priorityBox = new JComboBox<>(
            new String[]{"LOW", "MEDIUM", "HIGH"});

    JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));

    form.add(new JLabel("Category:"));
    form.add(categoryBox);

    form.add(new JLabel("Description:"));
    form.add(new JScrollPane(descriptionArea));

    form.add(new JLabel("Location:"));
    form.add(locationField);

    form.add(new JLabel("Priority:"));
    form.add(priorityBox);

    int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Raise a Complaint",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    String category = (String) categoryBox.getSelectedItem();
    String description = descriptionArea.getText().trim();
    String location = locationField.getText().trim();
    String priority = (String) priorityBox.getSelectedItem();

    if (description.isEmpty() || location.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Please enter both description and location.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        boolean success = new ComplaintDAO().raiseComplaint(
                user.getUserId(),
                category,
                description,
                location,
                priority);

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Complaint submitted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Complaint could not be submitted.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                "Unable to submit complaint:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
    }
}



private void showAddTechnicianForm() {

    JTextField nameField = new JTextField(20);
    JTextField emailField = new JTextField(20);
    JTextField usernameField = new JTextField(20);
    JPasswordField passwordField = new JPasswordField(20);
    JTextField phoneField = new JTextField(20);

    String[] specializations = {
        "IT", "ELECTRICAL", "PLUMBING", "CIVIL", "OTHER"
    };

    JComboBox<String> specializationBox =
            new JComboBox<>(specializations);

    JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

    form.add(new JLabel("Technician Name:"));
    form.add(nameField);

    form.add(new JLabel("Email:"));
    form.add(emailField);

    form.add(new JLabel("Username:"));
    form.add(usernameField);

    form.add(new JLabel("Password:"));
    form.add(passwordField);

    form.add(new JLabel("Phone Number:"));
    form.add(phoneField);

    form.add(new JLabel("Specialization:"));
    form.add(specializationBox);

    int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add New Technician",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    String name = nameField.getText().trim();
    String email = emailField.getText().trim();
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());
    String phone = phoneField.getText().trim();
    String specialization =
            (String) specializationBox.getSelectedItem();

    if (name.isEmpty() || email.isEmpty()
            || username.isEmpty() || password.isEmpty()
            || phone.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Please fill in all fields.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    try {
        new ComplaintDAO().addTechnician(
                name,
                email,
                username,
                password,
                phone,
                specialization,
                user.getUserId()
        );

        JOptionPane.showMessageDialog(
                this,
                "Technician submission processed.\n"
                + "Click View Technicians to verify the record.",
                "Add Technician",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                "Unable to add technician:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}


private void showUpdateComplaintProgressForm() {

    JTextField complaintIdField = new JTextField(10);

    String[] statuses = {
        "IN_PROGRESS",
        "RESOLVED"
    };

    JComboBox<String> statusBox = new JComboBox<>(statuses);

    JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

    form.add(new JLabel("Complaint ID:"));
    form.add(complaintIdField);

    form.add(new JLabel("New Status:"));
    form.add(statusBox);

    int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Update Complaint Progress",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    String input = complaintIdField.getText().trim();

    if (input.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Please enter the Complaint ID."
        );
        return;
    }

    try {
        int complaintId = Integer.parseInt(input);

        String newStatus = (String) statusBox.getSelectedItem();

        boolean success = new ComplaintDAO()
                .updateAssignedComplaintStatus(
                        complaintId,
                        newStatus,
                        user.getUserId()
                );

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Complaint progress updated to " + newStatus + ".",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update complaint.\n"
                    + "Check the complaint ID, assignment, and current status.",
                    "Update Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
                this,
                "Complaint ID must be a valid number."
        );

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
                this,
                "Database error:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
}

