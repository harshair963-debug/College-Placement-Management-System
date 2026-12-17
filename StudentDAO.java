
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // Insert student into database
    public void addStudent(Student student)
            throws SQLException {

        String sql = "INSERT INTO students " +
            "(name, cgpa, branch, skill, interest) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setDouble(2, student.cgpa);
            ps.setString(3, student.branch);
            ps.setString(4, student.skill);
            ps.setString(5, student.interest);

            ps.executeUpdate();

            System.out.println("Student saved successfully!");
        }
    }

    // Retrieve all students
    public List<Student> getAllStudents()
            throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student student = new Student(
                    rs.getString("name"),
                    rs.getDouble("cgpa"),
                    rs.getString("branch"),
                    rs.getString("skill"),
                    rs.getString("interest")
                );

                students.add(student);
            }
        }

        return students;
    }

    // Search student by ID
    public Student getStudentById(int id)
            throws SQLException {

        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Student(
                        rs.getString("name"),
                        rs.getDouble("cgpa"),
                        rs.getString("branch"),
                        rs.getString("skill"),
                        rs.getString("interest")
                    );
                }
            }
        }

        return null;
    }
}
