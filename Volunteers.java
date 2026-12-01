import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Volunteers {
    private  Connection connection;

    Volunteers(Connection connection){
        this.connection = connection;
    }

    public ResultSet retrieveVolunteer() throws SQLException {
        String sql = "SELECT * FROM ";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "volunteers");
            return statement.executeQuery(sql);
        }
    }

    public int addToVolunteers(String  volunteer_name, String role) throws SQLException {

        String sql = "INSERT INTO volunteers (volunteer_name, role) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, volunteer_name);
            statement.setString(2, role);
            return statement.executeUpdate();
        }

    }

    public int deleteToVolunteerShift(int ID) throws SQLException {

        String sql = "DELETE FROM volunteers WHERE volunteer_ID = ?" ;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ID);
            return statement.executeUpdate();
        }

    }

    public ResultSet filterByID(int ID) throws SQLException {
        String sql = "SELECT * FROM volunteers WHERE volunteer_ID = ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ID);
        return statement.executeQuery();

    }

    public boolean update(int ID, String  volunteer_name, String role ){

        String sql = "UPDATE volunteers  " +
                "SET  volunteer_name = ?, role = ? " +
                "WHERE volunteer_ID = ?";


        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, volunteer_name);
            statement.setString(2, role);
            statement.setInt(3, ID);
            int rowsAffected =  statement.executeUpdate();
            return rowsAffected == 1;
        }  catch (SQLException e) {
            e.printStackTrace();
            return false;
        }


    }
}
