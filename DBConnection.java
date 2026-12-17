
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        System.getenv().getOrDefault(
            "DB_URL",
            "jdbc:mysql://localhost:3306/placement_db"
        );

    private static final String USER =
        System.getenv("DB_USER");

    private static final String PASSWORD =
        System.getenv("DB_PASSWORD");

    public static Connection getConnection()
            throws SQLException {

        if (USER == null || PASSWORD == null) {
            throw new SQLException(
                "Set DB_USER and DB_PASSWORD environment variables."
            );
        }

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }

    public static void main(String[] args) {

        try (Connection con = getConnection()) {

            System.out.println(
                "Database connected successfully!"
            );

            System.out.println(
                "Database: " +
                con.getCatalog()
            );

        } catch (SQLException e) {

            System.out.println(
                "Database connection failed!"
            );

            System.out.println(e.getMessage());
        }
    }
}
