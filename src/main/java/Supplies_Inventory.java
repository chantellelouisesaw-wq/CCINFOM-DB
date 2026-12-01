import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Supplies_Inventory {
    private  Connection connection;

    Supplies_Inventory(Connection connection){
        this.connection = connection;
    }
    /*
    *
    * List of the total stock (aggregated sum) available for a given item in a given category, for a given Year and Month.

    Selection criteria: Year and Month chosen via drop-down prior to report generation.

    Selected item: Chosen and grouped via category drop-down or specified with supply name prior to report generation.

    Table: Supply Inventory Management Report


* */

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

        Supplies_Inventory thing = new Supplies_Inventory(con);

        thing.addToSuppliesInventory("Guys","restock", "Food",10, "30 11 2026");
        thing.addToSuppliesInventory("Dice", "restock", "Food",10,"30 11 2026");
        thing.addToSuppliesInventory("Guys","usage", "Food",4, "30 11 2026");
        thing.addToSuppliesInventory("Dice", "usage", "Food",6,"30 11 2026");

        ResultSet thing2 = thing.retrieveSuppliesInventory();
        System.out.println(thing.deleteToSuppliesInventory(2));
        ResultSet thing3 = thing.filterByDate( "30 12 2025", "30 12 2026");
        ResultSet thing4 = thing.filterByItem(1);
        ResultSet thing5 = thing.getTotalStock("30 12 2026");


        while (thing2.next()) {
            String name = thing2.getString("item_name");
            System.out.println("NAME: " + name);
        }
        System.out.println("AYOKO NA");

        while (thing3.next()) {
            String name = thing3.getString("item_name");
            System.out.println("NAME: " + name);
        }

        System.out.println("PUMARA");
        while (thing4.next()) {
            String name = thing4.getString("item_name");
            System.out.println("NAME: " + name );
        }


        while (thing5.next()) {
            String name = thing5.getString("item_name");
            int total = thing5.getInt("total");
            System.out.println("NAME: " + name + "total" + total);
        }

    } //added this
    public ResultSet getTotalStock(String end_date, String category, String itemName) throws SQLException {
        LocalDate d = LocalDate.parse(end_date, DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH));

        String extra = (category != null ? " AND category = ?" : "") +
                (itemName != null ? " AND item_name = ?" : "");

        String part = "SELECT item_name, category, SUM(quantity) AS %s FROM supplies_inventory " +
                "WHERE record_date <= ? AND item_type = ?" + extra + " GROUP BY item_name, category";

        String sql = "SELECT r.item_name, r.category, (r.restock - COALESCE(u.usage_total, 0)) AS total " +
                "FROM (" + String.format(part, "restock") + ") r " +
                "LEFT JOIN (" + String.format(part, "usage_total") + ") u " +
                "ON r.item_name = u.item_name AND r.category = u.category";

        PreparedStatement st = connection.prepareStatement(sql);
        int i = 1;
        for (String type : new String[]{"restock", "usage"}) {
            st.setDate(i++, Date.valueOf(d));
            st.setString(i++, type);
            if (category != null) st.setString(i++, category);
            if (itemName != null) st.setString(i++, itemName);
        }
        return st.executeQuery();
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