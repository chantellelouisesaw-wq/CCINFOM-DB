import java.sql.*;

/**
 * Holds the DB settings and hands out connections.
 * A new connection is opened per call (use try-with-resources) because the web
 * server handles several requests at once and one shared Connection is not safe for that.
 */
public class Animal_Shelter_Datebase {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/animal_shelter";
    private String username;
    private String password;

    public Animal_Shelter_Datebase(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public void set_username(String username) { this.username = username; }

    public void set_password(String password) { this.password = password; }

    public Connection get_connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, username, password);
    }
}