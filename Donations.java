import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Donations {
    private  Connection connection;

    Donations(Connection connection){
        this.connection = connection;
    }

    /*
    Donation Report
    List and aggregate (total) quantity of in-kind donations (where the quantity column IS NOT NULL) for a given Year and Month.

    Total amount (aggregated sum) of cash (where the amount column IS NOT NULL) donations  received by each branch of the animal shelter for a given Year and Month.

    Selection criteria: Year and Month, chosen via drop-down prior to report generation.

    Combined tables: Supplies Inventory and Donation, where the reference number for each received in-kind donation is matched and grouped with the reference number found in Supplies Inventory.
    * */

    public ResultSet retrieveDonations() throws SQLException {
        String sql = "SELECT * FROM ";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "donations");
            return statement.executeQuery(sql);
        }
    }

    public int addToDonations(String item_name, String donor_name, String branch, String donation_type, int amount, String date_received) throws SQLException {

        String sql = "INSERT INTO donations (item_name, donor_name, branch, donation_type, amount , date_received) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date_received, formatter);

            statement.setString(1, item_name);
            statement.setString(2, donor_name);
            statement.setString(3, branch);
            statement.setString(4, donation_type);
            statement.setInt(5, amount);
            statement.setDate(6, Date.valueOf(format_date));
            return statement.executeUpdate();
        }

    }

    public int deleteToSuppliesInventory(int ID) throws SQLException {

        String sql = "DELETE FROM donations WHERE reference_number = ?" ;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ID);
            return statement.executeUpdate();
        }

    }

    public ResultSet filterByDate(String start_date, String end_date) throws SQLException {
        String sql = "SELECT * FROM donations WHERE date_received BETWEEN ? AND ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
        LocalDate format_s_date = LocalDate.parse(start_date, formatter);
        LocalDate format_e_date = LocalDate.parse(end_date, formatter);

        statement.setDate(1, Date.valueOf(format_s_date));
        statement.setDate(2, Date.valueOf(format_e_date));
        return statement.executeQuery();
    }

    public ResultSet filterByItem(int ID) throws SQLException {
        String sql = "SELECT * FROM donations WHERE reference_number = ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ID);
        return statement.executeQuery();

    }

    public ResultSet filterByItem(String name) throws SQLException {
        String sql = "SELECT * FROM donations WHERE item_name = ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, name);
        return statement.executeQuery();

    }

    public ResultSet getTotalStock(String date) throws SQLException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
        LocalDate format_date = LocalDate.parse(date, formatter);

        String sql =  "SELECT item_name, SUM(amount) AS total " +
                "FROM donations " +
                "WHERE date_received <= ? " +
                "GROUP BY item_name, donation_type ";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setDate(1, Date.valueOf(format_date));

        return statement.executeQuery();


    }

    public boolean update(int ID, String item_name, String donor_name, String branch, String donation_type, int amount, String date_received){

        String sql = "UPDATE donations  " +
                "SET  item_name = ?, donor_name = ?, branch = ?, donation_type = ?, amount = ?, date_received = ? " +
                "WHERE reference_number = ?";


        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date_received, formatter);

            statement.setString(1, item_name);
            statement.setString(2, donor_name);
            statement.setString(3, branch);
            statement.setString(4, donation_type);
            statement.setInt(5, amount);
            statement.setDate(6, Date.valueOf(format_date));
            statement.setInt(7, ID);
            int rowsAffected =  statement.executeUpdate();
            return rowsAffected == 1;
        }  catch (SQLException e) {
            e.printStackTrace();
            return false;
        }


    }
}
