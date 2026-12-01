
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReportGenerator {

    private final Connection connection;

    public ReportGenerator(Connection connection){

        this.connection = connection;

    }

    // =====================================================================
    // EXISTING REPORTS (unchanged)
    // =====================================================================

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

    // =====================================================================
    // NEW REPORTS
    // These return the report rows (List of column-name -> value maps, same
    // shape as Animal_Information.getAllAnimals) so they can go straight to
    // ctx.json(...) in Main.
    // =====================================================================

    private static final DateTimeFormatter SHELTER_DATE =
            DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH);

    // turns a ResultSet into a list of rows, then closes it
    private static List<Map<String, Object>> toList(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (rs) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    Object value = rs.getObject(i);
                    if (value instanceof java.sql.Date || value instanceof java.time.LocalDate) {
                        value = value.toString();
                    }
                    row.put(meta.getColumnLabel(i), value);
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private static String shelterDate(LocalDate d) {
        return d.format(SHELTER_DATE);
    }

    private static long asLong(Object v) {
        return v instanceof Number ? ((Number) v).longValue() : 0L;
    }

    // ---------------------------------------------------------------------
    // Animal Rescue Report
    // Types + total number of animals rescued per branch for a year (and
    // optionally a month), based on date_registry. Ordered by branch A-Z.
    // Reuses Animal_Information.getAllAnimals().
    // Pass month = null to cover the whole year.
    // ---------------------------------------------------------------------
    public List<Map<String, Object>> generateAnimalRescueReport(int year, Integer month) throws SQLException {

        Map<String, Map<String, Integer>> counts = new TreeMap<>();

        for (Map<String, Object> animal : new Animal_Information(connection).getAllAnimals()) {
            Object registry = animal.get("date_registry");
            if (registry == null) continue;

            LocalDate date = LocalDate.parse(registry.toString().substring(0, 10));
            if (date.getYear() != year) continue;
            if (month != null && date.getMonthValue() != month) continue;

            String branch = String.valueOf(animal.get("branch"));
            String species = animal.get("species") == null ? "Unknown" : animal.get("species").toString();

            counts.computeIfAbsent(branch, b -> new TreeMap<>()).merge(species, 1, Integer::sum);
        }

        List<Map<String, Object>> report = new ArrayList<>();
        counts.forEach((branch, bySpecies) -> bySpecies.forEach((species, total) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("branch", branch);
            row.put("species", species);
            row.put("total_rescued", total);
            report.add(row);
        }));
        return report;
    }

    // ---------------------------------------------------------------------
    // Animal Medication Report
    // Every treatment of one animal: medication name, date, category, status.
    // Whole record (no date range).
    // ---------------------------------------------------------------------
    public List<Map<String, Object>> generateAnimalMedicationReport(int animalID) throws SQLException {

        String query =
                "SELECT ai.animal_ID, ai.name, t.medication_name, t.date_treatment, " +
                        "t.treatment_category, t.status " +
                        "FROM animal_information ai " +
                        "JOIN animal_medical_treatment t ON ai.animal_ID = t.animal_ID " +
                        "WHERE ai.animal_ID = ? " +
                        "ORDER BY t.date_treatment";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, animalID);
            return toList(statement.executeQuery());
        }
    }

    // ---------------------------------------------------------------------
    // Species Routine Medication Report
    // Routine treatments (treatment_type = 'Routine') of one animal, shown
    // with its species and whether each has been administered yet.
    // ---------------------------------------------------------------------
    public List<Map<String, Object>> generateSpeciesRoutineMedicationReport(int animalID) throws SQLException {

        String query =
                "SELECT ai.animal_ID, ai.name, ai.species, t.medication_name, t.treatment_category, " +
                        "t.date_treatment, t.status, " +
                        "CASE WHEN t.status = 'Completed' THEN 'Administered' " +
                        "ELSE 'Not yet administered' END AS administered " +
                        "FROM animal_information ai " +
                        "JOIN animal_medical_treatment t ON ai.animal_ID = t.animal_ID " +
                        "WHERE ai.animal_ID = ? " +
                        "AND t.treatment_type = 'Routine' " +
                        "ORDER BY t.date_treatment";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, animalID);
            return toList(statement.executeQuery());
        }
    }

    // ---------------------------------------------------------------------
    // Branch Treatment Report
    // Animals (ID + name) in a branch that still need a given medication,
    // i.e. its treatment status is pending or on-going.
    // ---------------------------------------------------------------------
    public List<Map<String, Object>> generateBranchTreatmentReport(String branch, String medicationName) throws SQLException {

        String query =
                "SELECT DISTINCT ai.animal_ID, ai.name, t.medication_name, t.status " +
                        "FROM animal_information ai " +
                        "JOIN animal_medical_treatment t ON ai.animal_ID = t.animal_ID " +
                        "WHERE ai.branch = ? " +
                        "AND t.medication_name = ? " +
                        // accepts 'On-going', 'Ongoing', 'Pending' in any letter case
                        "AND LOWER(REPLACE(t.status, '-', '')) IN ('pending', 'ongoing') " +
                        "ORDER BY ai.animal_ID";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, branch);
            statement.setString(2, medicationName);
            return toList(statement.executeQuery());
        }
    }

    // ---------------------------------------------------------------------
    // Animal Condition Report
    // All medical conditions of one animal.
    // NOTE: joined to the condition table directly through animal_ID. The
    // treatment link column is spelled "medicalcondtion_ID" in
    // Animal_Medical_Condition but "medicalcondition_ID" in
    // Animal_Medical_Treatment, so it is avoided here.
    // ---------------------------------------------------------------------
    public List<Map<String, Object>> generateAnimalConditionReport(int animalID) throws SQLException {

        String query =
                "SELECT ai.animal_ID, ai.name, c.condition_name, c.condition_classification, " +
                        "c.condition_state, c.start_date, c.end_date " +
                        "FROM animal_information ai " +
                        "JOIN animal_medical_condition c ON ai.animal_ID = c.animal_ID " +
                        "WHERE ai.animal_ID = ? " +
                        "ORDER BY c.start_date";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, animalID);
            return toList(statement.executeQuery());
        }
    }

    // ---------------------------------------------------------------------
    // Donation Report
    // For a Year + Month:
    //   "in_kind_items"     : each in-kind item (name from Supplies Inventory)
    //                         with its aggregated quantity
    //   "in_kind_total"     : total in-kind quantity
    //   "cash_by_branch"    : total cash received per branch
    // Reuses Donations.filterByDate and Supplies_Inventory.filterByItem.
    // Assumes donations has item_ID, branch, cash_amount, in_kind_quantity
    // (as used by Main / donations.html).
    // ---------------------------------------------------------------------
    public Map<String, Object> generateDonationReport(int year, int month) throws SQLException {

        LocalDate first = LocalDate.of(year, month, 1);
        LocalDate last = first.withDayOfMonth(first.lengthOfMonth());

        Donations donations = new Donations(connection);
        Supplies_Inventory supplies = new Supplies_Inventory(connection);

        Map<String, Long> inKindByItem = new TreeMap<>();
        Map<String, Long> cashByBranch = new TreeMap<>();
        Map<Integer, String> itemNames = new HashMap<>(); // avoids re-querying the same item
        long inKindTotal = 0;

        try (ResultSet rs = donations.filterByDate(shelterDate(first), shelterDate(last))) {
            while (rs.next()) {
                long cash = rs.getLong("cash_amount");
                boolean cashNull = rs.wasNull();
                long qty = rs.getLong("in_kind_quantity");
                boolean qtyNull = rs.wasNull();

                if (!cashNull && cash > 0) {
                    cashByBranch.merge(rs.getString("branch"), cash, Long::sum);
                }

                if (!qtyNull && qty > 0) {
                    int itemId = rs.getInt("item_ID");
                    String name = itemNames.get(itemId);
                    if (name == null) {
                        name = "Item #" + itemId;
                        try (ResultSet item = supplies.filterByItem(itemId)) {
                            if (item.next()) name = item.getString("item_name");
                        }
                        itemNames.put(itemId, name);
                    }
                    inKindByItem.merge(name, qty, Long::sum);
                    inKindTotal += qty;
                }
            }
        }

        List<Map<String, Object>> inKindRows = new ArrayList<>();
        inKindByItem.forEach((name, total) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("item_name", name);
            row.put("total_quantity", total);
            inKindRows.add(row);
        });

        List<Map<String, Object>> cashRows = new ArrayList<>();
        cashByBranch.forEach((branch, total) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("branch", branch);
            row.put("total_cash", total);
            cashRows.add(row);
        });

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("year", year);
        report.put("month", month);
        report.put("in_kind_items", inKindRows);
        report.put("in_kind_total", inKindTotal);
        report.put("cash_by_branch", cashRows);
        return report;
    }

    // ---------------------------------------------------------------------
    // Supply Tracking Report
    // Total stock (restocks - usages) up to the end of the given Year/Month,
    // optionally narrowed to one category and/or one item name
    // (pass null to skip a filter).
    // Reuses Supplies_Inventory.getTotalStock (new overload, see notes).
    // ---------------------------------------------------------------------
    public List<Map<String, Object>> generateSupplyTrackingReport(int year, int month,
                                                                  String category, String itemName) throws SQLException {

        LocalDate first = LocalDate.of(year, month, 1);
        LocalDate last = first.withDayOfMonth(first.lengthOfMonth());

        return toList(new Supplies_Inventory(connection)
                .getTotalStock(shelterDate(last), category, itemName));
    }


    // Adoption status of one animal, as a row
    public List<Map<String, Object>> getAnimalAdoptionStatus(int animalID) throws SQLException {
        String query =
                "SELECT ai.animal_ID, ai.name, ai.species, ai.branch, " +
                        "CASE WHEN COUNT(a.adoption_ID) > 0 THEN 1 ELSE 0 END AS is_adopted " +
                        "FROM animal_information ai " +
                        "LEFT JOIN adoptions a ON ai.animal_ID = a.animal_ID AND a.status = 'Completed' " +
                        "WHERE ai.animal_ID = ? " +
                        "GROUP BY ai.animal_ID, ai.name, ai.species, ai.branch";
        try (PreparedStatement st = connection.prepareStatement(query)) {
            st.setInt(1, animalID);
            return toList(st.executeQuery());
        }
    }

    // Monthly adoption report as rows (completed adoptions only)
    public List<Map<String, Object>> getMonthlyAdoptionRows(int month, int year) throws SQLException {
        String query =
                "SELECT ai.branch, ai.species, COUNT(DISTINCT ai.animal_ID) AS total_adopted " +
                        "FROM animal_information ai JOIN adoptions a ON ai.animal_ID = a.animal_ID " +
                        "WHERE a.status = 'Completed' AND MONTH(a.date_adopted) = ? AND YEAR(a.date_adopted) = ? " +
                        "GROUP BY ai.branch, ai.species ORDER BY ai.branch, ai.species";
        try (PreparedStatement st = connection.prepareStatement(query)) {
            st.setInt(1, month);
            st.setInt(2, year);
            return toList(st.executeQuery());
        }
    }

    // Volunteers report: distinct count per role, plus the volunteer list
    public Map<String, Object> generateVolunteersReportData(String branch, int year, Integer volunteerId) throws SQLException {
        String extra = volunteerId != null ? " AND v.volunteer_ID = ?" : "";
        String base = "FROM volunteers v JOIN volunteer_shift vs ON v.volunteer_ID = vs.volunteer_ID " +
                "WHERE vs.branch = ? AND YEAR(vs.date) = ?" + extra;

        Map<String, Object> report = new LinkedHashMap<>();
        String[] queries = {
                "SELECT v.role, COUNT(DISTINCT v.volunteer_ID) AS total_volunteers " + base + " GROUP BY v.role ORDER BY v.role",
                "SELECT DISTINCT v.volunteer_ID, v.volunteer_name, v.role " + base + " ORDER BY v.role, v.volunteer_name"
        };
        String[] keys = {"summary", "volunteers"};

        for (int q = 0; q < 2; q++) {
            try (PreparedStatement st = connection.prepareStatement(queries[q])) {
                st.setString(1, branch);
                st.setInt(2, year);
                if (volunteerId != null) st.setInt(3, volunteerId);
                report.put(keys[q], toList(st.executeQuery()));
            }
        }
        return report;
    }
}
