
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplicationDAO {

    // Apply for a job
    public boolean addApplication(int studentId, int jobId)
            throws SQLException {

        String sql = "INSERT INTO applications " +
                     "(student_id, job_id, status) " +
                     "VALUES (?, ?, 'APPLIED')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            return ps.executeUpdate() > 0;
        }
    }

    // Get all applications
    public List<Map<String, Object>> getAllApplications()
            throws SQLException {

        List<Map<String, Object>> applications = new ArrayList<>();

        String sql = "SELECT * FROM applications";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> application = new HashMap<>();

                application.put("application_id",
                        rs.getInt("application_id"));

                application.put("student_id",
                        rs.getInt("student_id"));

                application.put("job_id",
                        rs.getInt("job_id"));

                application.put("status",
                        rs.getString("status"));

                applications.add(application);
            }
        }

        return applications;
    }

    // Get applications of a particular student
    public List<Map<String, Object>> getApplicationsByStudentId(
            int studentId) throws SQLException {

        List<Map<String, Object>> applications = new ArrayList<>();

        String sql = "SELECT * FROM applications WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Map<String, Object> application = new HashMap<>();

                    application.put("application_id",
                            rs.getInt("application_id"));

                    application.put("student_id",
                            rs.getInt("student_id"));

                    application.put("job_id",
                            rs.getInt("job_id"));

                    application.put("status",
                            rs.getString("status"));

                    applications.add(application);
                }
            }
        }

        return applications;
    }

    // Update application status
    public boolean updateApplicationStatus(
            int applicationId, String status) throws SQLException {

        String sql = "UPDATE applications SET status = ? " +
                     "WHERE application_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            return ps.executeUpdate() > 0;
        }
    }

    // Delete an application
    public boolean deleteApplication(int applicationId)
            throws SQLException {

        String sql = "DELETE FROM applications " +
                     "WHERE application_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicationId);

            return ps.executeUpdate() > 0;
        }
    }
}
