import java.sql.*;

public class Animal_Shelter_Datebase {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/animal_shelter";
    private static String USERNAME;
    private static String PASSWORD;
    private static Connection connection;
    //private static final Animal_Information info = new Animal_Information(connection);
    //private static final Adoptions adoptions = new Adoptions(connection);
    //private static final Animal_Medical_Treatment animal_medical_treatment = new Animal_Medical_Treatment(connection);
    //private static final Animal_Medical_Condition animal_medical_condition = new Animal_Medical_Condition(connection);
    private static final Donations donations = new Donations(connection);
    private static final Supplies_Inventory supplies_inventory = new Supplies_Inventory(connection);
    private static final Volunteers volunteers = new Volunteers(connection);
    private static final Volunteer_Shift volunteer_shift = new Volunteer_Shift(connection);

    public Animal_Shelter_Datebase(String USERNAME, String PASSWORD){
        Animal_Shelter_Datebase.USERNAME = USERNAME;
        Animal_Shelter_Datebase.PASSWORD = PASSWORD;
    }

    public void set_username (String USERNAME){
        Animal_Shelter_Datebase.USERNAME = USERNAME;
    }

    public void set_password (String PASSWORD){
        Animal_Shelter_Datebase.PASSWORD = PASSWORD;
    }

    public boolean set_connection(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Animal_Shelter_Datebase.connection = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
            return true;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Connection get_connection() {
        return Animal_Shelter_Datebase.connection;
    }

}
