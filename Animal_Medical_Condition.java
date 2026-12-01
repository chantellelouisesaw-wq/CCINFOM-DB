
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Animal_Medical_Condition {

    private final Connection connection;

    public Animal_Medical_Condition(Connection connection){

        this.connection = connection;

    }

    public boolean addCondition(int animalID, String conditionName, String conditionClassification,
                                String conditionState, LocalDate startDate, LocalDate endDate){

        String addConditionQuery =
                "INSERT INTO animal_medical_condition " +
                        "(animal_ID, condition_name, condition_classification, condition_state, start_date, end_date) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try(PreparedStatement addConditionStatement = connection.prepareStatement(addConditionQuery)){

            addConditionStatement.setInt(1, animalID);
            addConditionStatement.setString(2, conditionName);
            addConditionStatement.setString(3, conditionClassification);
            addConditionStatement.setString(4, conditionState);
            addConditionStatement.setDate(5, Date.valueOf(startDate));

            if(endDate != null){
                addConditionStatement.setDate(6, Date.valueOf(endDate));
            } else {
                addConditionStatement.setNull(6, Types.DATE);
            }

            int rowsAffected = addConditionStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean updateCondition(int medicalConditionID, int animalID, String conditionName,
                                   String conditionClassification, String conditionState,
                                   LocalDate startDate, LocalDate endDate){

        String updateConditionQuery =
                "UPDATE animal_medical_condition " +
                        "SET animal_ID = ?, condition_name = ?, condition_classification = ?, condition_state = ?, start_date = ?, end_date = ? " +
                        "WHERE medicalcondtion_ID = ?";

        try(PreparedStatement updateConditionStatement = connection.prepareStatement(updateConditionQuery)){

            updateConditionStatement.setInt(1, animalID);
            updateConditionStatement.setString(2, conditionName);
            updateConditionStatement.setString(3, conditionClassification);
            updateConditionStatement.setString(4, conditionState);
            updateConditionStatement.setDate(5, Date.valueOf(startDate));

            if(endDate != null){
                updateConditionStatement.setDate(6, Date.valueOf(endDate));
            } else {
                updateConditionStatement.setNull(6, Types.DATE);
            }

            updateConditionStatement.setInt(7, medicalConditionID);

            int rowsAffected = updateConditionStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean deleteCondition(int medicalConditionID){

        String deleteConditionQuery =
                "DELETE FROM animal_medical_condition " +
                        "WHERE medicalcondtion_ID = ?";

        try(PreparedStatement deleteConditionStatement = connection.prepareStatement(deleteConditionQuery)){

            deleteConditionStatement.setInt(1, medicalConditionID);

            int rowsAffected = deleteConditionStatement.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getConditionByID(int medicalConditionID){

        String getConditionByIDQuery =
                "SELECT * " +
                        "FROM animal_medical_condition " +
                        "WHERE medicalcondtion_ID = ?";

        try(PreparedStatement getConditionByIDStatement = connection.prepareStatement(getConditionByIDQuery)){

            getConditionByIDStatement.setInt(1, medicalConditionID);

            ResultSet result = getConditionByIDStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getConditionsByAnimalID(int animalID){

        String getConditionsByAnimalIDQuery =
                "SELECT * " +
                        "FROM animal_medical_condition " +
                        "WHERE animal_ID = ?";

        try(PreparedStatement getConditionsByAnimalIDStatement = connection.prepareStatement(getConditionsByAnimalIDQuery)){

            getConditionsByAnimalIDStatement.setInt(1, animalID);

            ResultSet result = getConditionsByAnimalIDStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getAllConditions(){

        String getAllConditionsQuery =
                "SELECT * " +
                        "FROM animal_medical_condition";

        try(PreparedStatement getAllConditionsStatement = connection.prepareStatement(getAllConditionsQuery)){

            ResultSet result = getAllConditionsStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean filterConditions(String conditionName, Integer animalID){

        StringBuilder filterConditionsQuery = new StringBuilder(
                "SELECT * FROM animal_medical_condition WHERE 1 = 1");

        List<Object> parameters = new ArrayList<>();

        if(conditionName != null){

            filterConditionsQuery.append(" AND condition_name = ?");
            parameters.add(conditionName);

        }

        if(animalID != null){

            filterConditionsQuery.append(" AND animal_ID = ?");
            parameters.add(animalID);

        }

        try(PreparedStatement filterConditionsStatement = connection.prepareStatement(filterConditionsQuery.toString())){

            for(int i = 0; i < parameters.size(); i++){

                filterConditionsStatement.setObject(i + 1, parameters.get(i));

            }

            ResultSet result = filterConditionsStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

}
