import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;

public class Adoptions {

    private final Connection connection;

    public Adoptions(Connection connection){

        this.connection = connection;

    }

    public boolean addAdoption(int adoptionID, String adopterName, int age, String city, String barangay, String phoneNumber, int animalID, String email, LocalDate dateAdopted, String status){

        String addAdoptionQuery =
                "INSERT INTO adoptions " +
                        "(adoption_ID, adopter_name, age, city, barangay, phone_number, animal_ID, email, date_adopted, status) " +
                        "VALUES(?, ?, ?, ?, ?, ? ,?, ? ,? ,? )";

        try(PreparedStatement addAdoptionStatement = connection.prepareStatement(addAdoptionQuery)){

            addAdoptionStatement.setInt(1, adoptionID);
            addAdoptionStatement.setString(2, adopterName);
            addAdoptionStatement.setInt(3, age);
            addAdoptionStatement.setString(4, city);
            addAdoptionStatement.setString(5, barangay);
            addAdoptionStatement.setString(6, phoneNumber);
            addAdoptionStatement.setInt(7, animalID);
            addAdoptionStatement.setString(8, email);
            addAdoptionStatement.setDate(9, Date.valueOf(dateAdopted));
            addAdoptionStatement.setString(10, status);

            int rowsAffected = addAdoptionStatement.executeUpdate();

            return rowsAffected == 1;



        } catch (SQLException e){

            e.printStackTrace();
            return false;


        }


    }

    public boolean updateAdoption(int adoptionID, String adopterName, int age, String city, String barangay, String phoneNumber, int animalID, String email, LocalDate dateAdopted, String status){

        String updateAdoptionQuery =
                "UPDATE adoptions " +
                        "SET adopter_name = ? , age = ?, city = ?, barangay = ?, phone_number = ? , animal_ID = ?, email = ? , date_adopted = ?, status = ? " +
                        "WHERE adoption_ID = ?";

        try(PreparedStatement updateAdoptionStatement = connection.prepareStatement(updateAdoptionQuery)){

            updateAdoptionStatement.setString(1, adopterName);
            updateAdoptionStatement.setInt(2, age);
            updateAdoptionStatement.setString(3, city);
            updateAdoptionStatement.setString(4, barangay);
            updateAdoptionStatement.setString(5, phoneNumber);
            updateAdoptionStatement.setInt(6, animalID);
            updateAdoptionStatement.setString(7, email);
            updateAdoptionStatement.setDate(8, Date.valueOf((dateAdopted)));
            updateAdoptionStatement.setString(9, status);
            updateAdoptionStatement.setInt(10, adoptionID);

            int rowsAffected = updateAdoptionStatement.executeUpdate();

            return rowsAffected == 1;


        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }
    }

    public boolean deleteAdoption(int adoptionID){

        String deleteAdoptionQuery =
                "DELETE FROM adoptions " +
                        "WHERE adoption_id = ?";

        try(PreparedStatement deleteAdoptionStatement = connection.prepareStatement(deleteAdoptionQuery)){

            deleteAdoptionStatement.setInt(1, adoptionID);

            int rowsAffected = deleteAdoptionStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getAdoptionByID(int adoptionID){

        String getAdoptionByIDQuery = "SELECT * " +
                "FROM adoptions " +
                "WHERE adoption_ID = ?";

        try(PreparedStatement getAdoptionByIDStatement = connection.prepareStatement(getAdoptionByIDQuery)){

            getAdoptionByIDStatement.setInt(1, adoptionID);

            ResultSet result = getAdoptionByIDStatement.executeQuery();

            return result.next();


        } catch (SQLException e){

            e.printStackTrace();
            return false;
        }

    }

    public boolean getAllAdoptions(){

        String getAllAdoptionsQuery = "SELECT * " +
                "FROM adoptions";

        try(PreparedStatement getAllAdoptionsStatement = connection.prepareStatement(getAllAdoptionsQuery)){

            ResultSet result = getAllAdoptionsStatement.executeQuery();

            return result.next();


        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }
    }

    public boolean filterAdoptions(String status, String city, String barangay,
                                   Integer animalID, Integer week,
                                   Integer month, Integer year) {

        StringBuilder filterAdoptionsQuery = new StringBuilder(
                "SELECT * FROM adoptions WHERE 1 = 1");

        List<Object> parameters = new ArrayList<>();

        if (status != null) {
            filterAdoptionsQuery.append(" AND status = ?");
            parameters.add(status);
        }

        if (city != null) {
            filterAdoptionsQuery.append(" AND city = ?");
            parameters.add(city);
        }

        if (barangay != null) {
            filterAdoptionsQuery.append(" AND barangay = ?");
            parameters.add(barangay);
        }

        if (animalID != null) {
            filterAdoptionsQuery.append(" AND animal_ID = ?");
            parameters.add(animalID);
        }

        if (week != null) {
            filterAdoptionsQuery.append(" AND WEEK(date_adopted, 3) = ?");
            parameters.add(week);
        }

        if (month != null) {
            filterAdoptionsQuery.append(" AND MONTH(date_adopted) = ?");
            parameters.add(month);
        }

        if (year != null) {
            filterAdoptionsQuery.append(" AND YEAR(date_adopted) = ?");
            parameters.add(year);
        }

        try (PreparedStatement filterAdoptionsStatement =
                     connection.prepareStatement(filterAdoptionsQuery.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                filterAdoptionsStatement.setObject(i + 1, parameters.get(i));
            }

            ResultSet result = filterAdoptionsStatement.executeQuery();

            return result.next();

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // returns every adoption as rows (keys = column names) for the web page
    public List<java.util.Map<String, Object>> listAdoptions() throws SQLException {
        PreparedStatement statement = connection.prepareStatement("SELECT * FROM adoptions ORDER BY adoption_ID");
        return Rows.of(statement.executeQuery());
    }

}