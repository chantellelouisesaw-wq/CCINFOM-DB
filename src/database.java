import java.sql.*;

public class database {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/animal_shelter";
    private static String USERNAME = "root";
    private static String PASSWORD = "iris1234!";

    public static void main(String[] args) {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
            retriveEmployees(con);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // Step 2: Showing above Connection class i.e
        // loading and registering drivers

        // Initially assigning NULL parameters
        // to object of Connection class
        PreparedStatement ps = null;

        // Step 3: Establish the connection

        // Try block to check if exception/s occurs
        try {

            // Step 4: Create a statement
            String sql = "insert into employees values('666', 'iris', 'Salvador', 'IRIS', '515.123.4567', '1987-06-17', 'AD_PRES', '24000.00', NULL, NULL, '90')";

            // Step 5: Execute the query
            ps = con.prepareStatement(sql);

            // Step 6: Process the results
            ps.execute();
        }

        // Optional but recommended
        // Step 7: Close the connection

        // Catch block to handle the exception/s
        catch (Exception e) {

            // Print the exception
            System.out.println("YEAH NO");
            System.out.println(e);
        }
    }

    private static void retriveEmployees(Connection connection) throws SQLException {
        String sql = "SELECT * FROM animal_information";
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                int ID = resultSet.getInt("animal_ID");
                String name = resultSet.getString("name");

                System.out.println("NAME Id:" + name + ", " + ID);
            }
    }

}