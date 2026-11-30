import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Animal_Information {

    private final Connection connection;

    public Animal_Information(Connection connection){

        this.connection = connection;
    }

    // adds animal to the table
    public boolean addAnimal(String name, int age, String status, LocalDate dateOfRegistry,
                             String branch, String diet, String species, String breed,
                             String skinColor, String eyeColor){

        // just do all this shit to protect against sql injections are something idfk i just copied online
        String addAnimalQuery = "INSERT INTO animal_information " +
                "(name, age, status, date_registry, branch, diet, species, breed, skin_color, eye_color) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(PreparedStatement addAnimalStatement = connection.prepareStatement(addAnimalQuery)) {

            addAnimalStatement.setString(1, name);
            addAnimalStatement.setInt(2, age);
            addAnimalStatement.setString(3, status);
            addAnimalStatement.setDate(4, Date.valueOf(dateOfRegistry));
            addAnimalStatement.setString(5, branch);
            addAnimalStatement.setString(6, diet);
            addAnimalStatement.setString(7, species);
            addAnimalStatement.setString(8, breed);
            addAnimalStatement.setString(9, skinColor);
            addAnimalStatement.setString(10, eyeColor);

            int rowsAffected = addAnimalStatement.executeUpdate();

            return rowsAffected == 1; // operation should only be successful if exactly one row was affected

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }


    }

    // update an animal's record

    public boolean updateAnimal(int animalID,String name, int age, String status, LocalDate dateOfRegistry,
                                String branch, String diet, String species, String breed,
                                String skinColor, String eyeColor){
        String updateAnimalQuery = "UPDATE animal_information " +
                "SET name = ?, date_registry = ?, branch = ?, status = ?, age = ?, diet = ?, species = ?, breed = ?, skin_color = ?, eye_color = ? " +
                "WHERE animal_ID = ?";

        try(PreparedStatement updateAnimalStatement = connection.prepareStatement(updateAnimalQuery)) {

            updateAnimalStatement.setString(1, name);
            updateAnimalStatement.setDate(2,Date.valueOf(dateOfRegistry));
            updateAnimalStatement.setString(3, branch);
            updateAnimalStatement.setString(4, status);
            updateAnimalStatement.setInt(5, age);
            updateAnimalStatement.setString(6, diet);
            updateAnimalStatement.setString(7, species);
            updateAnimalStatement.setString(8, breed);
            updateAnimalStatement.setString(9, skinColor);
            updateAnimalStatement.setString(10, eyeColor);
            updateAnimalStatement.setInt(11, animalID);

            int rowsAffected = updateAnimalStatement.executeUpdate();

            return rowsAffected == 1; // operation should only be successful if exactly one row was affected

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }


    }

    public boolean deleteAnimal(int animalID){

        String deleteAnimalQuery = "DELETE FROM animal_information " +
                "WHERE animal_id = ?";

        try(PreparedStatement deleteAnimalStatement = connection.prepareStatement(deleteAnimalQuery)){

            deleteAnimalStatement.setInt(1, animalID);

            int rowsAffected = deleteAnimalStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;
        }

    }

    public boolean getAnimalByID(int animalID){

        String getAnimalByIDQuery = "SELECT * " +
                "FROM animal_information " +
                "WHERE animal_id = ? ";

        try(PreparedStatement getAnimalByIDStatement = connection.prepareStatement(getAnimalByIDQuery)){

            getAnimalByIDStatement.setInt(1, animalID);

            ResultSet result = getAnimalByIDStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;
        }
    }

    public boolean getAllAnimals(){

        String getAllAnimalsQuery = "SELECT * " +
                "FROM animal_information";

        try(PreparedStatement getAllAnimalStatement = connection.prepareStatement(getAllAnimalsQuery)){

            ResultSet result = getAllAnimalStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }


    }

    public boolean filterAnimals(String status, String branch, String species,
                                 Integer week, Integer month, Integer year) {

        StringBuilder filterAnimalsQuery = new StringBuilder(
                "SELECT * FROM animal_information WHERE 1 = 1");

        List<Object> parameters = new ArrayList<>();

        if (status != null) {
            filterAnimalsQuery.append(" AND status = ?");
            parameters.add(status);
        }

        if (branch != null) {
            filterAnimalsQuery.append(" AND branch = ?");
            parameters.add(branch);
        }

        if (species != null) {
            filterAnimalsQuery.append(" AND species = ?");
            parameters.add(species);
        }

        if (week != null) {
            filterAnimalsQuery.append(" AND WEEK(date_registry, 3) = ?");
            parameters.add(week);
        }

        if (month != null) {
            filterAnimalsQuery.append(" AND MONTH(date_registry) = ?");
            parameters.add(month);
        }

        if (year != null) {
            filterAnimalsQuery.append(" AND YEAR(date_registry) = ?");
            parameters.add(year);
        }

        try (PreparedStatement filterAnimalsStatement =
                     connection.prepareStatement(filterAnimalsQuery.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                filterAnimalsStatement.setObject(i + 1, parameters.get(i));
            }

            ResultSet result = filterAnimalsStatement.executeQuery();

            return result.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
