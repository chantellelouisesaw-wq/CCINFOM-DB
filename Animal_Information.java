import java.sql.*;
import java.time.LocalDate;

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

        try {
            PreparedStatement addAnimalStatement = connection.prepareStatement(addAnimalQuery);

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
        String updateAnimalQuery = "UPDATE animal_information" +
                "SET animal_id = ?";

        return false;

    }
}
