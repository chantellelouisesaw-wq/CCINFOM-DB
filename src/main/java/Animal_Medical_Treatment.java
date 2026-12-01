import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Animal_Medical_Treatment {

    private final Connection connection;

    public Animal_Medical_Treatment(Connection connection){

        this.connection = connection;

    }

    public boolean addTreatment(int animalID, int medicalConditionID, String medicationName,
                                LocalDate dateOfTreatment, String treatmentCategory,
                                String treatmentType, String status){

        String addTreatmentQuery =
                "INSERT INTO animal_medical_treatment " +
                        "(animal_ID, medicalcondition_ID, medication_name, date_treatment, treatment_category, treatment_type, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try(PreparedStatement addTreatmentStatement = connection.prepareStatement(addTreatmentQuery)){

            addTreatmentStatement.setInt(1, animalID);
            addTreatmentStatement.setInt(2, medicalConditionID);
            addTreatmentStatement.setString(3, medicationName);
            addTreatmentStatement.setDate(4, Date.valueOf(dateOfTreatment));
            addTreatmentStatement.setString(5, treatmentCategory);
            addTreatmentStatement.setString(6, treatmentType);
            addTreatmentStatement.setString(7, status);

            int rowsAffected = addTreatmentStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean updateTreatment(int medicalRecordID, int animalID, int medicalConditionID,
                                   String medicationName, LocalDate dateOfTreatment,
                                   String treatmentCategory, String treatmentType, String status){

        String updateTreatmentQuery =
                "UPDATE animal_medical_treatment " +
                        "SET animal_ID = ?, medicalcondition_ID = ?, medication_name = ?, date_treatment = ?, treatment_category = ?, treatment_type = ?, status = ? " +
                        "WHERE medicalrecord_ID = ?";

        try(PreparedStatement updateTreatmentStatement = connection.prepareStatement(updateTreatmentQuery)){

            updateTreatmentStatement.setInt(1, animalID);
            updateTreatmentStatement.setInt(2, medicalConditionID);
            updateTreatmentStatement.setString(3, medicationName);
            updateTreatmentStatement.setDate(4, Date.valueOf(dateOfTreatment));
            updateTreatmentStatement.setString(5, treatmentCategory);
            updateTreatmentStatement.setString(6, treatmentType);
            updateTreatmentStatement.setString(7, status);
            updateTreatmentStatement.setInt(8, medicalRecordID);

            int rowsAffected = updateTreatmentStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean deleteTreatment(int medicalRecordID){

        String deleteTreatmentQuery =
                "DELETE FROM animal_medical_treatment " +
                        "WHERE medicalrecord_ID = ?";

        try(PreparedStatement deleteTreatmentStatement = connection.prepareStatement(deleteTreatmentQuery)){

            deleteTreatmentStatement.setInt(1, medicalRecordID);

            int rowsAffected = deleteTreatmentStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getTreatmentByID(int medicalRecordID){

        String getTreatmentByIDQuery =
                "SELECT * " +
                        "FROM animal_medical_treatment " +
                        "WHERE medicalrecord_ID = ?";

        try(PreparedStatement getTreatmentByIDStatement = connection.prepareStatement(getTreatmentByIDQuery)){

            getTreatmentByIDStatement.setInt(1, medicalRecordID);

            ResultSet result = getTreatmentByIDStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getAllTreatments(){

        String getAllTreatmentsQuery =
                "SELECT * " +
                        "FROM animal_medical_treatment";

        try(PreparedStatement getAllTreatmentsStatement = connection.prepareStatement(getAllTreatmentsQuery)){

            ResultSet result = getAllTreatmentsStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean filterTreatments(String status, String treatmentCategory){

        StringBuilder filterTreatmentsQuery = new StringBuilder(
                "SELECT * FROM animal_medical_treatment WHERE 1 = 1");

        List<Object> parameters = new ArrayList<>();

        if(status != null){

            filterTreatmentsQuery.append(" AND status = ?");
            parameters.add(status);

        }

        if(treatmentCategory != null){

            filterTreatmentsQuery.append(" AND treatment_category = ?");
            parameters.add(treatmentCategory);

        }

        try(PreparedStatement filterTreatmentsStatement = connection.prepareStatement(filterTreatmentsQuery.toString())){

            for(int i = 0; i < parameters.size(); i++){

                filterTreatmentsStatement.setObject(i + 1, parameters.get(i));

            }

            ResultSet result = filterTreatmentsStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    // returns every treatment as rows (keys = column names) for the web page
    public List<java.util.Map<String, Object>> listTreatments() throws SQLException {
        PreparedStatement statement = connection.prepareStatement("SELECT * FROM animal_medical_treatment ORDER BY medicalrecord_ID");
        return Rows.of(statement.executeQuery());
    }

}