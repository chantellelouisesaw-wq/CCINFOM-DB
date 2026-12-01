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
        String sql = "SELECT * FROM supplies_inventory";

        PreparedStatement statement = connection.prepareStatement(sql);
        return statement.executeQuery();
    }

    public int addToSuppliesInventory(String name, String type,String category, int quantity, String date) throws SQLException {

        String sql = "INSERT INTO supplies_inventory (item_name, item_type, category, quantity, record_date) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date, formatter);

            statement.setString(1, name);
            statement.setString(2, type);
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

    public ResultSet filterByDate(String start_date, String end_date) throws SQLException {
        String sql = "SELECT * FROM supplies_inventory WHERE record_date BETWEEN ? AND ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
        LocalDate format_s_date = LocalDate.parse(start_date, formatter);
        LocalDate format_e_date = LocalDate.parse(end_date, formatter);

        statement.setDate(1, Date.valueOf(format_s_date));
        statement.setDate(2, Date.valueOf(format_e_date));
        return statement.executeQuery();
    }

    public ResultSet filterByItem(int ID ) throws SQLException {
        String sql = "SELECT * FROM supplies_inventory WHERE item_ID = ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, ID);
        return statement.executeQuery();

    }

    public ResultSet filterByItem(String name ) throws SQLException {
        String sql = "SELECT * FROM supplies_inventory WHERE item_name = ?";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, name);
        return statement.executeQuery();

    }

    public ResultSet getTotalStock(String end_date) throws SQLException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
        LocalDate format_date = LocalDate.parse(end_date, formatter);

        String sql =    "SELECT restocks.item_name, (restocks.item_restock - COALESCE(usages.item_usage, 0)) AS total " +
                        "FROM ( SELECT item_name, SUM(quantity) AS item_restock " +
                                "FROM supplies_inventory " +
                                "WHERE record_date <= ? AND item_type = ? " +
                                "GROUP BY item_name ) AS restocks " +
                        "LEFT JOIN (SELECT item_name,  SUM(quantity) AS item_usage " +
                                "FROM supplies_inventory " +
                                "WHERE record_date <= ? AND item_type = ? " +
                                "GROUP BY item_name) AS usages " +
                        "ON restocks.item_name = usages.item_name; ";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setDate(1, Date.valueOf(format_date));
        statement.setString(2,"restock");
        statement.setDate(3, Date.valueOf(format_date));
        statement.setString(4, "usage");

        return statement.executeQuery();


    }

    public boolean update(int ID, String name, String type,String category, int quantity, String date){

        String sql = "UPDATE supplies_inventory " +
                "SET item_name = ?, item_type = ?, category = ?, quantity = ?, record_date = ? " +
                "WHERE item_ID = ?";


        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);
            LocalDate format_date = LocalDate.parse(date, formatter);

            statement.setString(1, name);
            statement.setString(2, type);
            statement.setString(3, category);
            statement.setInt(4, quantity);
            statement.setDate(5, Date.valueOf(format_date));
            statement.setInt(6, ID);
            int rowsAffected =  statement.executeUpdate();
            return rowsAffected == 1;
        }  catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }



}
