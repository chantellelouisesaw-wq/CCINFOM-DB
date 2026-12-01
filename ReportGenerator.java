
import java.sql.*;

public class ReportGenerator {

    private final Connection connection;

    public ReportGenerator(Connection connection){

        this.connection = connection;

    }

    public boolean generateVolunteersReport(String branch, int year){

        String generateVolunteersReportQuery =
                "SELECT v.role, COUNT(DISTINCT v.volunteer_ID) AS total_volunteers " +
                        "FROM volunteers v " +
                        "JOIN volunteer_shift vs " +
                        "ON v.volunteer_ID = vs.volunteer_ID " +
                        "WHERE vs.branch = ? " +
                        "AND YEAR(vs.date) = ? " +
                        "GROUP BY v.role " +
                        "ORDER BY v.role";

        try(PreparedStatement generateVolunteersReportStatement = connection.prepareStatement(generateVolunteersReportQuery)){

            generateVolunteersReportStatement.setString(1, branch);
            generateVolunteersReportStatement.setInt(2, year);

            ResultSet result = generateVolunteersReportStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getVolunteersList(String branch, int year){

        String getVolunteersListQuery =
                "SELECT DISTINCT v.volunteer_ID, v.volunteer_name, v.role " +
                        "FROM volunteers v " +
                        "JOIN volunteer_shift vs " +
                        "ON v.volunteer_ID = vs.volunteer_ID " +
                        "WHERE vs.branch = ? " +
                        "AND YEAR(vs.date) = ? " +
                        "ORDER BY v.role, v.volunteer_name";

        try(PreparedStatement getVolunteersListStatement = connection.prepareStatement(getVolunteersListQuery)){

            getVolunteersListStatement.setString(1, branch);
            getVolunteersListStatement.setInt(2, year);

            ResultSet result = getVolunteersListStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean getVolunteerByID(int volunteerID, String branch, int year){

        String getVolunteerByIDQuery =
                "SELECT DISTINCT v.volunteer_ID, v.volunteer_name, v.role " +
                        "FROM volunteers v " +
                        "JOIN volunteer_shift vs " +
                        "ON v.volunteer_ID = vs.volunteer_ID " +
                        "WHERE v.volunteer_ID = ? " +
                        "AND vs.branch = ? " +
                        "AND YEAR(vs.date) = ?";

        try(PreparedStatement getVolunteerByIDStatement = connection.prepareStatement(getVolunteerByIDQuery)){

            getVolunteerByIDStatement.setInt(1, volunteerID);
            getVolunteerByIDStatement.setString(2, branch);
            getVolunteerByIDStatement.setInt(3, year);

            ResultSet result = getVolunteerByIDStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean generateMonthlyAdoptionReport(int month, int year){

        String generateMonthlyAdoptionReportQuery =
                "SELECT ai.branch, ai.species, COUNT(DISTINCT ai.animal_ID) AS total_adopted " +
                        "FROM animal_information ai " +
                        "JOIN adoptions a " +
                        "ON ai.animal_ID = a.animal_ID " +
                        "WHERE a.status = 'Completed' " +
                        "AND MONTH(a.date_adopted) = ? " +
                        "AND YEAR(a.date_adopted) = ? " +
                        "GROUP BY ai.branch, ai.species " +
                        "ORDER BY ai.branch, ai.species";

        try(PreparedStatement generateMonthlyAdoptionReportStatement = connection.prepareStatement(generateMonthlyAdoptionReportQuery)){

            generateMonthlyAdoptionReportStatement.setInt(1, month);
            generateMonthlyAdoptionReportStatement.setInt(2, year);

            ResultSet result = generateMonthlyAdoptionReportStatement.executeQuery();

            return result.next();

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

    public boolean generateAnimalAdoptionReport(int animalID){

        String generateAnimalAdoptionReportQuery =
                "SELECT ai.animal_ID, ai.name, ai.species, ai.branch, " +
                        "CASE WHEN COUNT(a.adoption_ID) > 0 THEN TRUE " +
                        "ELSE FALSE END AS is_adopted " +
                        "FROM animal_information ai " +
                        "LEFT JOIN adoptions a " +
                        "ON ai.animal_ID = a.animal_ID " +
                        "AND a.status = 'Completed' " +
                        "WHERE ai.animal_ID = ? " +
                        "GROUP BY ai.animal_ID, ai.name, ai.species, ai.branch";

        try(PreparedStatement generateAnimalAdoptionReportStatement = connection.prepareStatement(generateAnimalAdoptionReportQuery)){

            generateAnimalAdoptionReportStatement.setInt(1, animalID);

            ResultSet result = generateAnimalAdoptionReportStatement.executeQuery();

            return result.next() && result.getBoolean("is_adopted");

        } catch (SQLException e){

            e.printStackTrace();
            return false;

        }

    }

}
