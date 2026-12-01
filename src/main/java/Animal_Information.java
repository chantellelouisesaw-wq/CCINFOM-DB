import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Animal_Information {

    private final Connection connection;

    public Animal_Information(Connection connection) {
        this.connection = connection;
    }

    // returns every animal; keys match the column names (animal_ID, name, ...)
    public List<Map<String, Object>> getAllAnimals() throws SQLException {
        String query = "SELECT * FROM animal_information ORDER BY animal_ID";
        List<Map<String, Object>> animals = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet rs = statement.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    Object value = rs.getObject(i);
                    // dates become "YYYY-MM-DD" text so the JSON stays simple
                    if (value instanceof java.sql.Date || value instanceof java.time.LocalDate) {
                        value = value.toString();
                    }
                    row.put(meta.getColumnLabel(i), value);
                }
                animals.add(row);
            }
        }
        return animals;
    }

    // adds animal to the table; PreparedStatement protects against SQL injection
    public boolean addAnimal(String name, Integer age, String status, LocalDate dateOfRegistry,
                             String branch, String diet, String species, String breed,
                             String skinColor, String eyeColor) throws SQLException {

        String query = "INSERT INTO animal_information " +
                "(name, age, status, date_registry, branch, diet, species, breed, skin_color, eye_color) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            bindAnimal(statement, name, age, status, dateOfRegistry, branch, diet, species, breed, skinColor, eyeColor);
            return statement.executeUpdate() == 1; // success only if exactly one row was added
        }
    }

    // update an animal's record
    public boolean updateAnimal(int animalID, String name, Integer age, String status, LocalDate dateOfRegistry,
                                String branch, String diet, String species, String breed,
                                String skinColor, String eyeColor) throws SQLException {

        String query = "UPDATE animal_information SET " +
                "name = ?, age = ?, status = ?, date_registry = ?, branch = ?, " +
                "diet = ?, species = ?, breed = ?, skin_color = ?, eye_color = ? " +
                "WHERE animal_ID = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            bindAnimal(statement, name, age, status, dateOfRegistry, branch, diet, species, breed, skinColor, eyeColor);
            statement.setInt(11, animalID);
            return statement.executeUpdate() == 1;
        }
    }

    // deletes an animal; false means no animal with that ID exists
    public boolean deleteAnimal(int animalID) throws SQLException {
        String query = "DELETE FROM animal_information WHERE animal_ID = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, animalID);
            return statement.executeUpdate() == 1;
        }
    }

    // sets parameters 1-10 shared by INSERT and UPDATE
    private void bindAnimal(PreparedStatement s, String name, Integer age, String status, LocalDate dateOfRegistry,
                            String branch, String diet, String species, String breed,
                            String skinColor, String eyeColor) throws SQLException {
        s.setString(1, name);
        if (age == null) s.setNull(2, Types.INTEGER); else s.setInt(2, age);
        s.setString(3, status);
        s.setDate(4, Date.valueOf(dateOfRegistry));
        s.setString(5, branch);
        s.setString(6, diet);
        s.setString(7, species);
        s.setString(8, breed);
        s.setString(9, skinColor);
        s.setString(10, eyeColor);
    }
}
