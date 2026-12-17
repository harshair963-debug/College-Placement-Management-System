
import java.sql.*;
import java.util.*;

public class ApplicationDAO {

    // Add a new application
    public void addApplication(int studentId, int jobId) {
        String sql = "INSERT INTO applications (student_id, job_id, status) VALUES (?, ?, 'APPLIED')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            ps.executeUpdate();
            System.out.println("Application added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding application: " + e.getMessage());
        }
    }

    // Get all applications
    public List<Map<String, Object>> getAllApplications() {
        List<Map<String, Object>> applications = new ArrayList<>();

        String sql = "SELECT id, student_id, job_id, status, applied_at FROM applications";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> application = new HashMap<>();

                application.put("id", rs.getInt("id"));
                application.put("student_id", rs.getInt("student_id"));
                application.put("job_id", rs.getInt("job_id"));
                application.put("status", rs.getString("status"));
                application.put("applied_at", rs.getTimestamp("applied_at"));

                applications.add(application);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching applications: " + e.getMessage());
        }

        return applications;
    }

    // Get applications by student ID
    public List<Map<String, Object>> getApplicationsByStudentId(int studentId) {
        List<Map<String, Object>> applications = new ArrayList<>();

        String sql = "SELECT id, student_id, job_id, status, applied_at FROM applications WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> application = new HashMap<>();

                    application.put("id", rs.getInt("id"));
                    application.put("student_id", rs.getInt("student_id"));
                    application.put("job_id", rs.getInt("job_id"));
                    application.put("status", rs.getString("status"));
                    application.put("applied_at", rs.getTimestamp("applied_at"));

                    applications.add(application);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching student applications: " + e.getMessage());
        }

        return applications;
    }

    // Update application status
    public void updateApplicationStatus(int applicationId, String status) {
        String sql = "UPDATE applications SET status = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            ps.executeUpdate();
            System.out.println("Application status updated!");

        } catch (SQLException e) {
            System.out.println("Error updating application: " + e.getMessage());
        }
    }

    // Delete an application
    public void deleteApplication(int applicationId) {
        String sql = "DELETE FROM applications WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicationId);

            ps.executeUpdate();
            System.out.println("Application deleted successfully!");

        } catch (SQLException e) {
            System.out.println("Error deleting application: " + e.getMessage());
        }
    }
}
