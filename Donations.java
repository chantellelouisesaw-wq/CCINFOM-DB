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

    public int addToSuppliesInventory(String name, String description,String category, int quantity, String date) throws SQLException {

        String sql = "INSERT INTO supplies_inventory (item_name, description, category, quantity, record_date) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date, formatter);

            statement.setString(1, name);
            statement.setString(2, description);
            statement.setString(3, category);
            statement.setInt(4, quantity);
            statement.setDate(5, Date.valueOf(format_date));
            return statement.executeUpdate();
        }

    }

    public int deleteToSuppliesInventory(int ID) throws SQLException {

        String sql = "DELETE FROM supplies_inventory WHERE item_ID = ?" ;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ID);
            return statement.executeUpdate();
        }

    }

    public ResultSet filterByDate(String start_date, String end_date ) throws SQLException {

        String sql = "SELECT * FROM ? WHERE date BETWEEN ? AND ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_s_date = LocalDate.parse(start_date, formatter);
            LocalDate format_e_date = LocalDate.parse(end_date, formatter);

            statement.setString(1, "donations");
            statement.setDate(2, Date.valueOf(format_s_date));
            statement.setDate(3, Date.valueOf(format_e_date));
            return statement.executeQuery(sql);
        }
    }

    public ResultSet filterByItem(int ID ) throws SQLException {
        String sql = "SELECT * FROM ? WHERE item_ID = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "donations");
            statement.setInt(2, ID);
            return statement.executeQuery(sql);
        }
    }

}
