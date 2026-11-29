import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Volunteer_Shift {
    private Connection connection;

    Volunteer_Shift(Connection connection){
        this.connection = connection;
    }

    public ResultSet retrieveVolunteerShift() throws SQLException {
        String sql = "SELECT * FROM ";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "volunteer_shift");
            return statement.executeQuery(sql);
        }
    }

    public int addToVolunteerShift(int ID, String role, String date ) throws SQLException {

        String sql = "INSERT INTO volunteer_shift (volunteer_ID, branch, date) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date, formatter);

            statement.setInt(1, ID);
            statement.setString(2, role);
            statement.setDate(3, Date.valueOf(format_date));
            return statement.executeUpdate();
        }

    }

    public int deleteToVolunteerShift(int ID) throws SQLException {

        String sql = "DELETE FROM volunteer_shift WHERE shift_ID = ?" ;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ID);
            return statement.executeUpdate();
        }

    }

    public static void main() throws SQLException {
        Connection con = null;
        String JDBC_URL = "jdbc:mysql://localhost:3306/animal_shelter";
        String USERNAME = "root";
        String PASSWORD = "iris1234!";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        Volunteer_Shift thing = new Volunteer_Shift(con);

        thing.addToVolunteerShift(123, "Caretaker", "24 06 2006");
        ResultSet thing2 = thing.retrieveVolunteerShift();
        System.out.println(thing.deleteToVolunteerShift(2));

        while (thing2.next()) {
            String name = thing2.getString("volunteer_ID");
            System.out.println("NAME: " + name);
        }




    }

}
