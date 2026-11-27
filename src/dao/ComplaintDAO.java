

package dao;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class ComplaintDAO {

    public void viewAllComplaints() throws SQLException {

        String sql = """
            SELECT c.complaint_id,
                   u.name AS reported_by,
                   c.category,
                   c.description,
                   c.location,
                   c.priority,
                   c.status,
                   c.created_at
            FROM complaints c
            JOIN users u ON c.user_id = u.user_id
            ORDER BY c.created_at DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n========== ALL COMPLAINTS ==========");

            while (rs.next()) {
                found = true;

                System.out.println("------------------------------------");
                System.out.println("Complaint ID : "
                        + rs.getInt("complaint_id"));
                System.out.println("Reported By  : "
                        + rs.getString("reported_by"));
                System.out.println("Category     : "
                        + rs.getString("category"));
                System.out.println("Description  : "
                        + rs.getString("description"));
                System.out.println("Location     : "
                        + rs.getString("location"));
                System.out.println("Priority     : "
                        + rs.getString("priority"));
                System.out.println("Status       : "
                        + rs.getString("status"));
                System.out.println("Created At   : "
                        + rs.getTimestamp("created_at"));
            }

            if (!found) {
                System.out.println("No complaints found.");
            }

            System.out.println("====================================");
        }
    }
    public boolean raiseComplaint(
        int userId,
        String category,
        String description,
        String location,
        String priority) throws SQLException {

    String sql = """
        INSERT INTO complaints
        (user_id, category, description, location, priority)
        VALUES (?, ?, ?, ?, ?)
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
                 sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

        ps.setInt(1, userId);
        ps.setString(2, category);
        ps.setString(3, description);
        ps.setString(4, location);
        ps.setString(5, priority);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    System.out.println(
                        "\nComplaint submitted successfully!");
                    System.out.println(
                        "Your Complaint ID: " + keys.getInt(1));
                }
            }
            return true;
        }
    }

    return false;
}

public void viewMyComplaints(int userId) throws SQLException {

    String sql = """
        SELECT complaint_id, category, description, location,
               priority, status, created_at
        FROM complaints
        WHERE user_id = ?
        ORDER BY created_at DESC
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            boolean found = false;

            System.out.println("\n========== MY COMPLAINTS ==========");

            while (rs.next()) {
                found = true;

                System.out.println("\nComplaint ID: "
                        + rs.getInt("complaint_id"));
                System.out.println("Category: "
                        + rs.getString("category"));
                System.out.println("Description: "
                        + rs.getString("description"));
                System.out.println("Location: "
                        + rs.getString("location"));
                System.out.println("Priority: "
                        + rs.getString("priority"));
                System.out.println("Status: "
                        + rs.getString("status"));
                System.out.println("Created: "
                        + rs.getTimestamp("created_at"));
                System.out.println("------------------------------------");
            }

            if (!found) {
                System.out.println("You have not raised any complaints yet.");
            }
        }
    }
}

public void viewTechnicians() throws SQLException {

    String sql = """
        SELECT technician_id, name, specialization, availability
        FROM technicians
        ORDER BY technician_id
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        System.out.println("\n========== TECHNICIANS ==========");

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.println(
                "ID: " + rs.getInt("technician_id")
                + " | Name: " + rs.getString("name")
                + " | Specialization: " + rs.getString("specialization")
                + " | Availability: " + rs.getString("availability")
            );
        }

        if (!found) {
            System.out.println("No technicians found.");
        }
    }
}


public boolean assignTechnician(
        int complaintId,
        int technicianId,
        int adminId) throws SQLException {

    String getSql = """
        SELECT status
        FROM complaints
        WHERE complaint_id = ?
        """;

    String technicianSql = """
        SELECT technician_id
        FROM technicians
        WHERE technician_id = ?
        """;

    String updateSql = """
        UPDATE complaints
        SET technician_id = ?, status = 'ASSIGNED'
        WHERE complaint_id = ?
        """;

    String historySql = """
        INSERT INTO complaint_history
        (complaint_id, old_status, new_status, updated_by, remarks)
        VALUES (?, ?, 'ASSIGNED', ?, ?)
        """;

    try (Connection con = DatabaseConnection.getConnection()) {
        con.setAutoCommit(false);

        try {
            String oldStatus;

            try (PreparedStatement ps = con.prepareStatement(getSql)) {
                ps.setInt(1, complaintId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        System.out.println("Complaint not found.");
                        return false;
                    }
                    oldStatus = rs.getString("status");
                }
            }

            try (PreparedStatement ps =
                     con.prepareStatement(technicianSql)) {
                ps.setInt(1, technicianId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        System.out.println("Technician not found.");
                        return false;
                    }
                }
            }

            try (PreparedStatement ps =
                     con.prepareStatement(updateSql)) {
                ps.setInt(1, technicianId);
                ps.setInt(2, complaintId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps =
                     con.prepareStatement(historySql)) {
                ps.setInt(1, complaintId);
                ps.setString(2, oldStatus);
                ps.setInt(3, adminId);
                ps.setString(4, "Technician assigned by admin");
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Technician assigned successfully.");
            return true;

        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}


public boolean updateComplaintStatus(
        int complaintId,
        String newStatus,
        int adminId) throws SQLException {

    String getSql = """
        SELECT status
        FROM complaints
        WHERE complaint_id = ?
        """;

    String updateSql = """
        UPDATE complaints
        SET status = ?,
            resolved_at = CASE
                WHEN ? = 'RESOLVED' THEN CURRENT_TIMESTAMP
                ELSE NULL
            END
        WHERE complaint_id = ?
        """;

    String historySql = """
        INSERT INTO complaint_history
        (complaint_id, old_status, new_status, updated_by, remarks)
        VALUES (?, ?, ?, ?, ?)
        """;

    String[] validStatuses = {
        "REPORTED", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED"
    };

    if (!java.util.Arrays.asList(validStatuses).contains(newStatus)) {
        System.out.println("Invalid status.");
        return false;
    }

    try (Connection con = DatabaseConnection.getConnection()) {
        con.setAutoCommit(false);

        try {
            String oldStatus;

            try (PreparedStatement ps = con.prepareStatement(getSql)) {
                ps.setInt(1, complaintId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        System.out.println("Complaint not found.");
                        return false;
                    }
                    oldStatus = rs.getString("status");
                }
            }

            try (PreparedStatement ps =
                     con.prepareStatement(updateSql)) {
                ps.setString(1, newStatus);
                ps.setString(2, newStatus);
                ps.setInt(3, complaintId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps =
                     con.prepareStatement(historySql)) {
                ps.setInt(1, complaintId);
                ps.setString(2, oldStatus);
                ps.setString(3, newStatus);
                ps.setInt(4, adminId);
                ps.setString(5, "Status updated by admin");
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Complaint status updated successfully.");
            return true;

        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}
public void viewStatistics() throws SQLException {

    String sql = """
        SELECT
            COUNT(*) AS total_complaints,
            COALESCE(SUM(CASE
                WHEN status = 'REPORTED' THEN 1
                ELSE 0
            END), 0) AS pending_complaints,
            COALESCE(SUM(CASE
                WHEN status = 'ASSIGNED' THEN 1
                ELSE 0
            END), 0) AS assigned_complaints,
            COALESCE(SUM(CASE
                WHEN status = 'IN_PROGRESS' THEN 1
                ELSE 0
            END), 0) AS in_progress_complaints,
            COALESCE(SUM(CASE
                WHEN status = 'RESOLVED' THEN 1
                ELSE 0
            END), 0) AS resolved_complaints,
            COALESCE(SUM(CASE
                WHEN status = 'CLOSED' THEN 1
                ELSE 0
            END), 0) AS closed_complaints
        FROM complaints
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            System.out.println("\n======================================");
            System.out.println("       COMPLAINT STATISTICS");
            System.out.println("======================================");

            System.out.println("Total Complaints      : "
                    + rs.getInt("total_complaints"));

            System.out.println("Pending (REPORTED)    : "
                    + rs.getInt("pending_complaints"));

            System.out.println("Assigned Complaints   : "
                    + rs.getInt("assigned_complaints"));

            System.out.println("In-Progress Complaints: "
                    + rs.getInt("in_progress_complaints"));

            System.out.println("Resolved Complaints   : "
                    + rs.getInt("resolved_complaints"));

            System.out.println("Closed Complaints     : "
                    + rs.getInt("closed_complaints"));

            System.out.println("======================================");
        }
    }
}

public void viewComplaintHistory(int complaintId)
        throws SQLException {

    String sql = """
        SELECT
            h.history_id,
            h.old_status,
            h.new_status,
            u.name AS updated_by_name,
            h.remarks,
            h.updated_at
        FROM complaint_history h
        LEFT JOIN users u ON h.updated_by = u.user_id
        WHERE h.complaint_id = ?
        ORDER BY h.updated_at ASC, h.history_id ASC
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, complaintId);

        try (ResultSet rs = ps.executeQuery()) {

            System.out.println("\n======================================");
            System.out.println("       COMPLAINT HISTORY");
            System.out.println("======================================");
            System.out.println("Complaint ID: " + complaintId);

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("--------------------------------------");
                System.out.println("History ID : "
                        + rs.getInt("history_id"));

                String oldStatus = rs.getString("old_status");

                System.out.println("Previous Status: "
                        + (oldStatus == null ? "N/A" : oldStatus));

                System.out.println("New Status     : "
                        + rs.getString("new_status"));

                String updatedBy = rs.getString("updated_by_name");

                System.out.println("Updated By     : "
                        + (updatedBy == null
                            ? "Unknown"
                            : updatedBy));

                System.out.println("Remarks        : "
                        + rs.getString("remarks"));

                System.out.println("Updated At     : "
                        + rs.getTimestamp("updated_at"));
            }

            if (!found) {
                System.out.println(
                    "No history records found for this complaint.");
            }

            System.out.println("======================================");
        }
    }
}

public void viewAssignedComplaints(int userId)
        throws SQLException {

    String sql = """
        SELECT c.complaint_id, c.category, c.description,
               c.location, c.priority, c.status,
               c.created_at, t.name AS technician_name
        FROM complaints c
        JOIN technicians t
          ON c.technician_id = t.technician_id
        WHERE t.user_id = ?
        ORDER BY c.created_at DESC
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            System.out.println("\n===== MY ASSIGNED COMPLAINTS =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("----------------------------------");
                System.out.println("Complaint ID : "
                        + rs.getInt("complaint_id"));
                System.out.println("Category     : "
                        + rs.getString("category"));
                System.out.println("Description  : "
                        + rs.getString("description"));
                System.out.println("Location     : "
                        + rs.getString("location"));
                System.out.println("Priority     : "
                        + rs.getString("priority"));
                System.out.println("Status       : "
                        + rs.getString("status"));
                System.out.println("Created At   : "
                        + rs.getTimestamp("created_at"));
            }

            if (!found) {
                System.out.println(
                    "No complaints are assigned to you.");
            }

            System.out.println("----------------------------------");
        }
    }
}


public boolean updateAssignedComplaintStatus(
        int complaintId,
        String newStatus,
        int userId) throws SQLException {

    if (!newStatus.equals("IN_PROGRESS")
            && !newStatus.equals("RESOLVED")) {
        System.out.println(
            "Technicians can select IN_PROGRESS or RESOLVED.");
        return false;
    }

    String findSql = """
        SELECT c.status
        FROM complaints c
        JOIN technicians t
          ON c.technician_id = t.technician_id
        WHERE c.complaint_id = ?
          AND t.user_id = ?
        FOR UPDATE
        """;

    String updateSql = """
        UPDATE complaints
        SET status = ?,
            resolved_at = CASE
                WHEN ? = 'RESOLVED' THEN CURRENT_TIMESTAMP
                ELSE NULL
            END
        WHERE complaint_id = ?
        """;

    String historySql = """
        INSERT INTO complaint_history
        (complaint_id, old_status, new_status, updated_by, remarks)
        VALUES (?, ?, ?, ?, ?)
        """;

    try (Connection con = DatabaseConnection.getConnection()) {
        con.setAutoCommit(false);

        try {
            String oldStatus;

            try (PreparedStatement ps =
                     con.prepareStatement(findSql)) {

                ps.setInt(1, complaintId);
                ps.setInt(2, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        System.out.println(
                            "Complaint not found or not assigned to you.");
                        return false;
                    }

                    oldStatus = rs.getString("status");
                }
            }

            if (newStatus.equals("IN_PROGRESS")
                    && !oldStatus.equals("ASSIGNED")) {
                con.rollback();
                System.out.println(
                    "Only ASSIGNED complaints can move to IN_PROGRESS.");
                return false;
            }

            if (newStatus.equals("RESOLVED")
                    && !oldStatus.equals("IN_PROGRESS")) {
                con.rollback();
                System.out.println(
                    "Only IN_PROGRESS complaints can be resolved.");
                return false;
            }

            try (PreparedStatement ps =
                     con.prepareStatement(updateSql)) {
                ps.setString(1, newStatus);
                ps.setString(2, newStatus);
                ps.setInt(3, complaintId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps =
                     con.prepareStatement(historySql)) {
                ps.setInt(1, complaintId);
                ps.setString(2, oldStatus);
                ps.setString(3, newStatus);
                ps.setInt(4, userId);
                ps.setString(5, "Progress updated by technician");
                ps.executeUpdate();
            }

            con.commit();
            System.out.println(
                "Complaint progress updated successfully.");
            return true;

        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}


public void submitFeedback(
        int complaintId,
        int userId,
        int rating,
        String comments) throws SQLException {

    String checkSql =
        "SELECT status FROM complaints " +
        "WHERE complaint_id = ? AND user_id = ?";

    String insertSql =
        "INSERT INTO feedback " +
        "(complaint_id, user_id, rating, comments) " +
        "VALUES (?, ?, ?, ?)";

    try (Connection con =
             database.DatabaseConnection.getConnection();
         PreparedStatement checkStmt =
             con.prepareStatement(checkSql)) {

        checkStmt.setInt(1, complaintId);
        checkStmt.setInt(2, userId);

        try (ResultSet rs = checkStmt.executeQuery()) {

            if (!rs.next()) {
                System.out.println(
                    "Complaint not found or does not belong to you.");
                return;
            }

            if (!"RESOLVED".equalsIgnoreCase(
                    rs.getString("status")) &&
                !"CLOSED".equalsIgnoreCase(
                    rs.getString("status"))) {

                System.out.println(
                    "Feedback can be submitted only for resolved complaints.");
                return;
            }
        }

        try (PreparedStatement insertStmt =
                 con.prepareStatement(insertSql)) {

            insertStmt.setInt(1, complaintId);
            insertStmt.setInt(2, userId);
            insertStmt.setInt(3, rating);
            insertStmt.setString(4, comments);

            insertStmt.executeUpdate();

            System.out.println(
                "Feedback submitted successfully!");
        }
    }
}


public void viewAllFeedback() throws SQLException {

    String sql =
        "SELECT f.feedback_id, f.complaint_id, " +
        "u.name AS student_name, f.rating, " +
        "f.comments " +
        "FROM feedback f " +
        "JOIN users u ON f.user_id = u.user_id " +
        "ORDER BY f.feedback_id DESC";

    try (Connection con =
             database.DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        System.out.println("\n===== STUDENT FEEDBACK =====");

        boolean found = false;

        while (rs.next()) {
            found = true;

            System.out.println("------------------------------");
            System.out.println(
                "Feedback ID : " + rs.getInt("feedback_id"));
            System.out.println(
                "Complaint ID: " + rs.getInt("complaint_id"));
            System.out.println(
                "Student     : " + rs.getString("student_name"));
            System.out.println(
                "Rating      : " + rs.getInt("rating") + "/5");
            System.out.println(
                "Comments    : " + rs.getString("comments"));
        }

        if (!found) {
            System.out.println("No feedback submitted yet.");
        }

        System.out.println("------------------------------");
    }
}


public void addTechnician(
        String name,
        String email,
        String username,
        String password,
        String phone,
        String specialization,
        int adminId) {

    String userSql = """
        INSERT INTO users
        (name, email, username, password, role)
        VALUES (?, ?, ?, ?, 'TECHNICIAN')
        """;

    String technicianSql = """
        INSERT INTO technicians
        (name, phone, specialization, availability, user_id)
        VALUES (?, ?, ?, 'AVAILABLE', ?)
        """;

    Connection con = null;

    try {
        con = DatabaseConnection.getConnection();
        con.setAutoCommit(false);

        int userId;

        try (PreparedStatement ps = con.prepareStatement(
                userSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, username);
            ps.setString(4, password);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Could not create technician login account.");
                }
                userId = rs.getInt(1);
            }
        }

        try (PreparedStatement ps =
                     con.prepareStatement(technicianSql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, specialization);
            ps.setInt(4, userId);

            ps.executeUpdate();
        }

        con.commit();
        System.out.println("Technician added successfully!");
        System.out.println("Login username: " + username);

    } catch (SQLException e) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException rollbackError) {
                System.out.println("Transaction rollback failed.");
            }
        }

        System.out.println(
                "Could not add technician: " + e.getMessage());

    } finally {
        if (con != null) {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException e) {
                System.out.println("Database cleanup failed.");
            }
        }
    }
}


public String getMyComplaintsText(int userId) throws SQLException {

    String sql = """
        SELECT complaint_id, category, description, location,
               priority, status, created_at
        FROM complaints
        WHERE user_id = ?
        ORDER BY created_at DESC
        """;

    StringBuilder result = new StringBuilder();

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.append("Complaint ID: ")
                      .append(rs.getInt("complaint_id")).append("\n");
                result.append("Category: ")
                      .append(rs.getString("category")).append("\n");
                result.append("Description: ")
                      .append(rs.getString("description")).append("\n");
                result.append("Location: ")
                      .append(rs.getString("location")).append("\n");
                result.append("Priority: ")
                      .append(rs.getString("priority")).append("\n");
                result.append("Status: ")
                      .append(rs.getString("status")).append("\n");
                result.append("Created: ")
                      .append(rs.getTimestamp("created_at")).append("\n");
                result.append("------------------------------------\n");
            }
        }
    }

    if (result.length() == 0) {
        return "You have not raised any complaints yet.";
    }

    return result.toString();
}



public String getAllComplaintsText() throws SQLException {
    String sql = """
        SELECT c.complaint_id,
               u.name AS reported_by,
               c.category,
               c.description,
               c.location,
               c.priority,
               c.status,
               c.created_at
        FROM complaints c
        JOIN users u ON c.user_id = u.user_id
        ORDER BY c.created_at DESC
        """;

    StringBuilder result = new StringBuilder();

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            result.append("Complaint ID: ")
                  .append(rs.getInt("complaint_id")).append("\n");
            result.append("Reported By: ")
                  .append(rs.getString("reported_by")).append("\n");
            result.append("Category: ")
                  .append(rs.getString("category")).append("\n");
            result.append("Description: ")
                  .append(rs.getString("description")).append("\n");
            result.append("Location: ")
                  .append(rs.getString("location")).append("\n");
            result.append("Priority: ")
                  .append(rs.getString("priority")).append("\n");
            result.append("Status: ")
                  .append(rs.getString("status")).append("\n");
            result.append("Created: ")
                  .append(rs.getTimestamp("created_at")).append("\n");
            result.append("------------------------------------\n");
        }
    }

    if (result.length() == 0) {
        return "No complaints found.";
    }

    return result.toString();
}


public String trackComplaintStatus(int complaintId, int userId)
        throws SQLException {

    String sql = """
        SELECT complaint_id, category, description,
               location, priority, status, created_at
        FROM complaints
        WHERE complaint_id = ? AND user_id = ?
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, complaintId);
        ps.setInt(2, userId);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return "COMPLAINT STATUS\n"
                        + "------------------------------\n"
                        + "Complaint ID: " + rs.getInt("complaint_id") + "\n"
                        + "Category: " + rs.getString("category") + "\n"
                        + "Description: " + rs.getString("description") + "\n"
                        + "Location: " + rs.getString("location") + "\n"
                        + "Priority: " + rs.getString("priority") + "\n"
                        + "Current Status: " + rs.getString("status") + "\n"
                        + "Created At: " + rs.getTimestamp("created_at");
            }
        }
    }

    return "Complaint not found for your account.";
}


public String getStatisticsText() throws SQLException {
    String sql = """
        SELECT status, COUNT(*) AS total
        FROM complaints
        GROUP BY status
        """;

    int total = 0;
    StringBuilder result = new StringBuilder();

    result.append("CAMPUS MAINTENANCE STATISTICS\n");
    result.append("=============================\n\n");

    try (java.sql.Connection con =
                 database.DatabaseConnection.getConnection();
         java.sql.PreparedStatement ps =
                 con.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            String status = rs.getString("status");
            int count = rs.getInt("total");

            result.append(status)
                  .append(": ")
                  .append(count)
                  .append("\n");

            total += count;
        }
    }

    result.append("\nTotal Complaints: ").append(total);

    return result.toString();
}




public String getComplaintHistoryText(int complaintId)
        throws SQLException {

    String sql = """
        SELECT complaint_id, old_status, new_status,
               remarks, updated_at
        FROM complaint_history
        WHERE complaint_id = ?
        ORDER BY updated_at ASC
        """;

    StringBuilder result = new StringBuilder();
    result.append("COMPLAINT HISTORY\n");
    result.append("=================\n\n");

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, complaintId);

        try (ResultSet rs = ps.executeQuery()) {
            boolean found = false;

            while (rs.next()) {
                found = true;

                result.append("Complaint ID: ")
                      .append(rs.getInt("complaint_id"))
                      .append("\nPrevious Status: ")
                      .append(rs.getString("old_status"))
                      .append("\nNew Status: ")
                      .append(rs.getString("new_status"))
                      .append("\nRemarks: ")
                      .append(rs.getString("remarks"))
                      .append("\nUpdated At: ")
                      .append(rs.getTimestamp("updated_at"))
                      .append("\n\n");
            }

            if (!found) {
                result.append("No history found for this complaint.");
            }
        }
    }

    return result.toString();
}


public String getAllFeedbackText() throws SQLException {

    String sql =
        "SELECT f.feedback_id, f.complaint_id, " +
        "u.name AS student_name, f.rating, " +
        "f.comments " +
        "FROM feedback f " +
        "JOIN users u ON f.user_id = u.user_id " +
        "ORDER BY f.feedback_id DESC";

    StringBuilder result = new StringBuilder();
    result.append("===== STUDENT FEEDBACK =====\n\n");

    try (Connection con =
             database.DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        boolean found = false;

        while (rs.next()) {
            found = true;

            result.append("------------------------------\n");
            result.append("Feedback ID : ")
                  .append(rs.getInt("feedback_id"))
                  .append("\n");

            result.append("Complaint ID: ")
                  .append(rs.getInt("complaint_id"))
                  .append("\n");

            result.append("Student     : ")
                  .append(rs.getString("student_name"))
                  .append("\n");

            result.append("Rating      : ")
                  .append(rs.getInt("rating"))
                  .append("/5\n");

            result.append("Comments    : ")
                  .append(rs.getString("comments"))
                  .append("\n\n");
        }

        if (!found) {
            result.append("No feedback submitted yet.");
        }
    }

    return result.toString();
}



public String getTechniciansText() throws SQLException {

    String sql = """
        SELECT technician_id, name, specialization, availability
        FROM technicians
        ORDER BY technician_id
        """;

    StringBuilder result = new StringBuilder();
    result.append("========== TECHNICIANS ==========\n\n");

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        boolean found = false;

        while (rs.next()) {
            found = true;

            result.append("Technician ID : ")
                  .append(rs.getInt("technician_id"))
                  .append("\n");

            result.append("Name          : ")
                  .append(rs.getString("name"))
                  .append("\n");

            result.append("Specialization: ")
                  .append(rs.getString("specialization"))
                  .append("\n");

            result.append("Availability  : ")
                  .append(rs.getString("availability"))
                  .append("\n");

            result.append("---------------------------------\n");
        }

        if (!found) {
            result.append("No technicians found.");
        }
    }

    return result.toString();
}



public String getAssignedComplaintsText(int userId)
        throws SQLException {

    StringBuilder result = new StringBuilder();
    result.append("========== ASSIGNED COMPLAINTS ==========\n\n");

    String sql = """
        SELECT c.complaint_id, c.category, c.description,
               c.location, c.priority, c.status
        FROM complaints c
        JOIN technicians t
          ON c.technician_id = t.technician_id
        WHERE t.user_id = ?
        ORDER BY c.complaint_id DESC
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            boolean found = false;

            while (rs.next()) {
                found = true;

                result.append("Complaint ID: ")
                      .append(rs.getInt("complaint_id"))
                      .append("\nCategory: ")
                      .append(rs.getString("category"))
                      .append("\nDescription: ")
                      .append(rs.getString("description"))
                      .append("\nLocation: ")
                      .append(rs.getString("location"))
                      .append("\nPriority: ")
                      .append(rs.getString("priority"))
                      .append("\nStatus: ")
                      .append(rs.getString("status"))
                      .append("\n--------------------------------------\n\n");
            }

            if (!found) {
                result.append("No complaints are assigned to you.");
            }
        }
    }

    return result.toString();
}

}
