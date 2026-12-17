
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    // Add a new job to MySQL
    public void addJob(Job job) throws SQLException {

        String sql = "INSERT INTO jobs " +
            "(company, role, min_cgpa, required_skill, required_interest) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, job.company);
            ps.setString(2, job.role);
            ps.setDouble(3, job.minCgpa);
            ps.setString(4, job.requiredSkill);
            ps.setString(5, job.requiredInterest);

            ps.executeUpdate();

            System.out.println("Job added successfully!");
        }
    }

    // Retrieve all jobs
    public List<Job> getAllJobs() throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Job job = new Job(
                    rs.getString("company"),
                    rs.getString("role"),
                    rs.getDouble("min_cgpa"),
                    rs.getString("required_skill"),
                    rs.getString("required_interest")
                );

                jobs.add(job);
            }
        }

        return jobs;
    }

    // Search job using ID
    public Job getJobById(int id) throws SQLException {

        String sql = "SELECT * FROM jobs WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Job(
                        rs.getString("company"),
                        rs.getString("role"),
                        rs.getDouble("min_cgpa"),
                        rs.getString("required_skill"),
                        rs.getString("required_interest")
                    );
                }
            }
        }

        return null;
    }
}
