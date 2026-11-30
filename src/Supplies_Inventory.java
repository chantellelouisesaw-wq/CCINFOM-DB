import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Supplies_Inventory {
    private  Connection connection;

    Supplies_Inventory(Connection connection){
        this.connection = connection;
    }

    public ResultSet retrieveSuppliesInventory() throws SQLException {
        String sql = "SELECT * FROM ";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "supplies_inventory");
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

}
