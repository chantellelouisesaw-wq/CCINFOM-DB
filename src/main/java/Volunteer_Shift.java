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
        String sql = "SELECT volunteer_shift.shift_ID, volunteer_shift.volunteer_ID, volunteers.volunteer_name, volunteers.role, volunteer_shift.branch, volunteer_shift.date " +
                "FROM volunteer_shift " +
                "JOIN volunteers ON volunteer_shift.volunteer_ID = volunteers.volunteer_ID " +
                "ORDER BY volunteer_shift.shift_ID";

        PreparedStatement statement = connection.prepareStatement(sql);
        return statement.executeQuery();
    }

    public int addToVolunteerShift(int ID, String branch, String date ) throws SQLException {

        String sql = "INSERT INTO volunteer_shift (volunteer_ID, branch, date) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date, formatter);

            statement.setInt(1, ID);
            statement.setString(2, branch);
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

    public ResultSet filterByDate(String start_date, String end_date) throws SQLException {
        String sql = "SELECT volunteer_shift.shift_ID, volunteer_shift.volunteer_ID,  volunteers.volunteer_name, volunteers.role, volunteer_shift.branch, volunteer_shift.date " +
                "FROM volunteer_shift " +
                "JOIN volunteers ON volunteer_shift.volunteer_ID = volunteers.volunteer_ID " +
                "WHERE volunteer_shift.date BETWEEN ? AND ? " +
                "ORDER BY volunteer_shift.volunteer_ID ";

        PreparedStatement statement = connection.prepareStatement(sql);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
        LocalDate format_s_date = LocalDate.parse(start_date, formatter);
        LocalDate format_e_date = LocalDate.parse(end_date, formatter);

        statement.setDate(1, Date.valueOf(format_s_date));
        statement.setDate(2, Date.valueOf(format_e_date));
        return statement.executeQuery();
    }

    public ResultSet filterByID(int ID) throws SQLException {
        String sql = "SELECT * FROM volunteer_shift WHERE shift_ID = ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ID);
        return statement.executeQuery();

    }

    public ResultSet filterByDate(String date) throws SQLException {
        String sql = "SELECT volunteer_shift.shift_ID, volunteer_shift.volunteer_ID,  volunteers.volunteer_name, volunteers.role, volunteer_shift.branch, volunteer_shift.date " +
                "FROM volunteer_shift " +
                "JOIN volunteers ON volunteer_shift.volunteer_ID = volunteers.volunteer_ID " +
                "WHERE volunteer_shift.date = ? " +
                "ORDER BY volunteer_shift.volunteer_ID ";

        PreparedStatement statement = connection.prepareStatement(sql);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
        LocalDate format_date = LocalDate.parse(date, formatter);

        statement.setDate(1, Date.valueOf(format_date));
        return statement.executeQuery();
    }

    public boolean update(int S_ID, int V_ID, String branch, String date ){

        String sql = "UPDATE volunteer_shift " +
                "SET volunteer_ID = ?, branch = ?, date = ? " +
                "WHERE shift_ID = ?";


        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date, formatter);

            statement.setInt(1, V_ID);
            statement.setString(2, branch);
            statement.setDate(3, Date.valueOf(format_date));
            statement.setInt(4, S_ID);
            int rowsAffected =  statement.executeUpdate();
            return rowsAffected == 1;
        }  catch (SQLException e) {
            e.printStackTrace();
            return false;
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
        thing.addToVolunteerShift(122, "Manila", "30 12 2026");
        thing.addToVolunteerShift(124, "Manila", "30 12 2026");
        thing.addToVolunteerShift(125, "Manila", "30 12 2026");
        thing.deleteToVolunteerShift(2);
        ResultSet thing2 = thing.retrieveVolunteerShift();
        ResultSet thing3 = thing.filterByDate( "30 12 2025", "30 12 2026");
        ResultSet thing4 = thing.filterByID(1);
        System.out.println(thing.deleteToVolunteerShift(2));

        while (thing2.next()) {
            String name = thing2.getString("volunteer_ID");
            System.out.println("NAME: " + name);
        }

        while (thing3.next()) {
            String name = thing3.getString("volunteer_ID");
            System.out.println("NAME: " + name);
        }

        System.out.println("PUMARA");
        while (thing4.next()) {
            String name = thing4.getString("volunteer_ID");
            System.out.println("NAME: " + name );
        }

    }
}