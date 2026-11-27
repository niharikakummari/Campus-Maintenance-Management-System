
import dao.UserDAO;
import models.User;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();

        System.out.println("==================================");
        System.out.println(" CAMPUS MAINTENANCE MANAGEMENT");
        System.out.println("==================================");

        System.out.print("Username: ");
        String username = sc.nextLine().trim();

        System.out.print("Password: ");
        String password = sc.nextLine();

        try {
            User user = userDAO.login(username, password);

            if (user == null) {
                System.out.println("Invalid username or password.");
            } else {
                System.out.println("\nLogin successful!");
                System.out.println("Welcome, " + user.getName());
                System.out.println("Role: " + user.getRole());
                System.out.println("User ID: " + user.getUserId());

                switch (user.getRole()) {
                    
case "ADMIN": {

    dao.ComplaintDAO adminDAO = new dao.ComplaintDAO();
    boolean adminLoggedIn = true;

    while (adminLoggedIn) {

        
System.out.println("\n--- ADMIN DASHBOARD ---");
System.out.println("1. View all complaints");
System.out.println("2. Assign technician");
System.out.println("3. Update complaint status");
System.out.println("4. View statistics");
System.out.println("5. Logout");
System.out.println("6. View complaint history");
System.out.println("7. View student feedback");
System.out.println("8. View Technicians");
System.out.println("9. Add Technician");

        System.out.print("\nSelect an option: ");
        String choice = sc.nextLine().trim();

        try {
            switch (choice) {

                case "1":
                    adminDAO.viewAllComplaints();
                    break;

                case "2":
                    adminDAO.viewTechnicians();

                    System.out.print("Enter complaint ID: ");
                    int complaintId =
                        Integer.parseInt(sc.nextLine().trim());

                    System.out.print("Enter technician ID: ");
                    int technicianId =
                        Integer.parseInt(sc.nextLine().trim());

                    adminDAO.assignTechnician(
                        complaintId,
                        technicianId,
                        user.getUserId()
                    );
                    break;

                case "3":
                    System.out.print("Enter complaint ID: ");
                    int statusComplaintId =
                        Integer.parseInt(sc.nextLine().trim());

                    System.out.println(
                        "Valid statuses: REPORTED, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED"
                    );

                    System.out.print("Enter new status: ");
                    String newStatus = sc.nextLine()
                        .trim().toUpperCase();

                    adminDAO.updateComplaintStatus(
                        statusComplaintId,
                        newStatus,
                        user.getUserId()
                    );
                    break;

                case "4":
    adminDAO.viewStatistics();
    break;

                case "5":
                    adminLoggedIn = false;
                    System.out.println(
                        "Admin logged out successfully.");
                    break;

                
case "6":
    System.out.print("Enter complaint ID: ");

    int historyComplaintId =
        Integer.parseInt(sc.nextLine().trim());

    adminDAO.viewComplaintHistory(historyComplaintId);
    break;


case "7":
    adminDAO.viewAllFeedback();
    break;


case "8":
    adminDAO.viewTechnicians();
    break;

case "9":
    System.out.println("\n--- Add New Technician ---");

    System.out.print("Enter technician name: ");
    String techName = sc.nextLine().trim();

    System.out.print("Enter email: ");
    String techEmail = sc.nextLine().trim();

    System.out.print("Enter username: ");
    String techUsername = sc.nextLine().trim();

    System.out.print("Enter password: ");
    String techPassword = sc.nextLine();

    System.out.print("Enter phone number: ");
    String techPhone = sc.nextLine().trim();

    System.out.print(
        "Enter specialization (IT/ELECTRICAL/PLUMBING): ");
    String techSpecialization =
        sc.nextLine().trim().toUpperCase();

    adminDAO.addTechnician(
        techName,
        techEmail,
        techUsername,
        techPassword,
        techPhone,
        techSpecialization,
        user.getUserId()
    );
    break;
                default:
                    System.out.println(
                        "Invalid option. Please select 1 to 5.");
            }

        } catch (NumberFormatException e) {
            System.out.println(
                "Please enter a valid numeric ID.");
        } catch (SQLException e) {
            System.out.println(
                "Database error: " + e.getMessage());
        }
    }

    break;
}


                   
case "STUDENT":
case "FACULTY": {

    boolean loggedIn = true;
    dao.ComplaintDAO complaintDAO = new dao.ComplaintDAO();

    while (loggedIn) {

        System.out.println("\n--- " + user.getRole() + " DASHBOARD ---");
System.out.println("1. Raise a complaint");
System.out.println("2. View my complaints");
System.out.println("3. Track complaint status");
System.out.println("4. Submit feedback");
System.out.println("5. Logout");

        System.out.print("\nSelect an option: ");
        String userChoice = sc.nextLine().trim();

        try {
            switch (userChoice) {

                case "1": {
                    System.out.println("\n--- RAISE A COMPLAINT ---");

                    System.out.println(
                        "Categories: ELECTRICAL, PLUMBING, IT, FURNITURE,");
                    System.out.println(
                        "CLEANING, CIVIL, SECURITY, OTHER");

                    System.out.print("Enter category: ");
                    String category = sc.nextLine()
                            .trim().toUpperCase();

                    System.out.print("Enter description: ");
                    String description = sc.nextLine().trim();

                    System.out.print("Enter location: ");
                    String location = sc.nextLine().trim();

                    System.out.println(
                        "Priority: LOW, MEDIUM, HIGH, URGENT");
                    System.out.print("Enter priority: ");
                    String priority = sc.nextLine()
                            .trim().toUpperCase();

                    String[] categories = {
                        "ELECTRICAL", "PLUMBING", "IT", "FURNITURE",
                        "CLEANING", "CIVIL", "SECURITY", "OTHER"
                    };

                    String[] priorities = {
                        "LOW", "MEDIUM", "HIGH", "URGENT"
                    };

                    if (!java.util.Arrays.asList(categories)
                            .contains(category)) {
                        System.out.println("Invalid category.");
                        break;
                    }

                    if (!java.util.Arrays.asList(priorities)
                            .contains(priority)) {
                        System.out.println("Invalid priority.");
                        break;
                    }

                    if (description.isEmpty() || location.isEmpty()) {
                        System.out.println(
                            "Description and location are required.");
                        break;
                    }

                    boolean submitted = complaintDAO.raiseComplaint(
                        user.getUserId(),
                        category,
                        description,
                        location,
                        priority
                    );

                    if (!submitted) {
                        System.out.println(
                            "Complaint could not be submitted.");
                    }

                    break;
                }

                case "2":
                    complaintDAO.viewMyComplaints(user.getUserId());
                    break;

                case "3":
                    complaintDAO.viewMyComplaints(user.getUserId());
                    break;

                
case "4": {
    System.out.print("Enter resolved complaint ID: ");
    int complaintId =
        Integer.parseInt(sc.nextLine().trim());

    System.out.print("Enter rating (1-5): ");
    int rating =
        Integer.parseInt(sc.nextLine().trim());

    if (rating < 1 || rating > 5) {
        System.out.println("Rating must be between 1 and 5.");
        break;
    }

    System.out.print("Enter your comments: ");
    String comments = sc.nextLine().trim();

    if (comments.isEmpty()) {
        comments = "No comments provided";
    }

    dao.ComplaintDAO feedbackDAO =
        new dao.ComplaintDAO();

    feedbackDAO.submitFeedback(
        complaintId,
        user.getUserId(),
        rating,
        comments
    );

    break;
}

case "5":
    loggedIn = false;
    System.out.println("Logged out successfully.");
    break;


                default:
                    System.out.println(
                        "Invalid option. Please select 1, 2, 3, or 4.");
            }

        } catch (SQLException e) {
            System.out.println(
                "Database error: " + e.getMessage());
        }
    }

    break;
}

                    
case "TECHNICIAN": {

    dao.ComplaintDAO technicianDAO =
        new dao.ComplaintDAO();

    boolean technicianLoggedIn = true;

    while (technicianLoggedIn) {

        System.out.println("\n--- TECHNICIAN DASHBOARD ---");
        System.out.println("1. View assigned complaints");
        System.out.println("2. Update complaint progress");
        System.out.println("3. Logout");

        System.out.print("\nSelect an option: ");
        String technicianChoice = sc.nextLine().trim();

        try {
            switch (technicianChoice) {

                case "1":
                    technicianDAO.viewAssignedComplaints(
                        user.getUserId());
                    break;

                case "2": {
                    System.out.print("Enter complaint ID: ");
                    int complaintId =
                        Integer.parseInt(sc.nextLine().trim());

                    System.out.println("1. IN_PROGRESS");
                    System.out.println("2. RESOLVED");

                    System.out.print("Choose new status: ");
                    String statusChoice =
                        sc.nextLine().trim();

                    String newStatus;

                    if (statusChoice.equals("1")) {
                        newStatus = "IN_PROGRESS";
                    } else if (statusChoice.equals("2")) {
                        newStatus = "RESOLVED";
                    } else {
                        System.out.println("Invalid status option.");
                        break;
                    }

                    technicianDAO.updateAssignedComplaintStatus(
                        complaintId,
                        newStatus,
                        user.getUserId());
                    break;
                }

                case "3":
                    technicianLoggedIn = false;
                    System.out.println(
                        "Technician logged out successfully.");
                    break;

                default:
                    System.out.println(
                        "Invalid option. Select 1, 2, or 3.");
            }

        } catch (NumberFormatException e) {
            System.out.println(
                "Please enter a valid numeric complaint ID.");
        } catch (SQLException e) {
            System.out.println(
                "Database error: " + e.getMessage());
        }
    }

             break;
        }
        default:
             System.out.println("Unknown user role.");
    }
 }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}

