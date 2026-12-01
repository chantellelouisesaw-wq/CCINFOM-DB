import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import io.javalin.http.staticfiles.Location;

import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        // settings come from db.properties (or environment variables) so the password is not in the code
        java.util.Properties props = new java.util.Properties();
        try (java.io.FileInputStream in = new java.io.FileInputStream("db.properties")) {
            props.load(in);
        } catch (java.io.IOException e) {
            System.out.println("Could not read db.properties: " + e.getMessage());
        }

        String dbUser = props.getProperty("DB_USER", env("DB_USER", "root"));
        String dbPassword = props.getProperty("DB_PASSWORD", env("DB_PASSWORD", ""));
        String adminUser = props.getProperty("APP_USER", env("APP_USER", "admin"));
        String adminPassword = props.getProperty("APP_PASSWORD", env("APP_PASSWORD", "admin"));

        //testing lang
        System.out.println(adminUser);
        System.out.println(adminPassword);

        Animal_Shelter_Datebase db = new Animal_Shelter_Datebase(dbUser, dbPassword);

        // serves dashboard.html, login.html, styles.css, main.js from the ./public folder
        Javalin app = Javalin.create(config ->
                config.staticFiles.add("public", Location.EXTERNAL)
        ).start(3333);

        app.get("/", ctx -> ctx.redirect("/login.html"));

        // ================= auth =================
        // every /api route except login needs a logged-in session
        app.before("/api/*", ctx -> {
            if (ctx.path().equals("/api/login")) return;
            if (ctx.sessionAttribute("username") == null) throw new UnauthorizedResponse("Not logged in");
        });

        app.post("/api/login", ctx -> {
            Map<String, Object> body = body(ctx);
            String user = String.valueOf(body.get("username"));
            String pass = String.valueOf(body.get("password"));
            if (user.equals(adminUser) && pass.equals(adminPassword)) {
                ctx.sessionAttribute("username", user);
                ctx.json(Map.of("username", user));
            } else {
                ctx.status(401).json(Map.of("error", "Wrong username or password"));
            }
        });

        app.get("/api/me", ctx -> ctx.json(Map.of("username", ctx.sessionAttribute("username"))));

        app.post("/api/logout", ctx -> {
            ctx.req().getSession().invalidate();
            ctx.json(Map.of("message", "Signed out"));
        });

        // ================= animals =================
        app.get("/api/animals", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(new Animal_Information(conn).getAllAnimals());
            }
        });

        app.post("/api/animals", ctx -> {
            AnimalForm f = AnimalForm.from(body(ctx));
            try (Connection conn = db.get_connection()) {
                new Animal_Information(conn).addAnimal(f.name, f.age, f.status, f.dateRegistry,
                        f.branch, f.diet, f.species, f.breed, f.skinColor, f.eyeColor);
                ctx.json(Map.of("message", "Record added!"));
            }
        });

        app.put("/api/animals/{id}", ctx -> {
            int id = idParam(ctx);
            AnimalForm f = AnimalForm.from(body(ctx));
            try (Connection conn = db.get_connection()) {
                boolean updated = new Animal_Information(conn).updateAnimal(id, f.name, f.age, f.status,
                        f.dateRegistry, f.branch, f.diet, f.species, f.breed, f.skinColor, f.eyeColor);
                respond(ctx, updated, "Record updated!", "Animal not found");
            }
        });

        app.delete("/api/animals/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Animal_Information(conn).deleteAnimal(id), "Record deleted", "Animal not found");
            }
        });
        // ================= donations =================
        app.get("/api/donations", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(Rows.of(new Donations(conn).retrieveDonations()));
            }
        });

        app.post("/api/donations", ctx -> {
            Map<String, Object> b = body(ctx);
            String item = required(b, "item_name", "Item name");
            String donor = required(b, "donor_name", "Donor name");
            String branch = required(b, "branch", "Branch");
            String type = oneOf(b, "donation_type", "Donation type", "Cash", "In-kind");
            int amount = intRequired(b, "amount", "Amount");
            LocalDate date = dateRequired(b, "date_received", "Date received");

            try (Connection conn = db.get_connection()) {
                new Donations(conn).addToDonations(item, donor, branch, type, amount, shelterDate(date));
                ctx.json(Map.of("message", "Donation added!"));
            }
        });

        app.delete("/api/donations/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Donations(conn).deleteToDonations(id) == 1, "Donation deleted", "Donation not found");
            }
        });

        // ================= supplies inventory =================
        app.get("/api/supplies", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(Rows.of(new Supplies_Inventory(conn).retrieveSuppliesInventory()));
            }
        });

        app.post("/api/supplies", ctx -> {
            Map<String, Object> b = body(ctx);
            String name = required(b, "item_name", "Item name");
            String type = oneOf(b, "item_type", "Type", "restock", "usage");
            String category = oneOf(b, "category", "Category", "Medicine", "Food", "Cash");
            int quantity = intRequired(b, "quantity", "Quantity");
            LocalDate date = dateRequired(b, "record_date", "Record date");

            try (Connection conn = db.get_connection()) {
                new Supplies_Inventory(conn).addToSuppliesInventory(name, type, category, quantity, shelterDate(date));
                ctx.json(Map.of("message", "Item added!"));
            }
        });

        app.delete("/api/supplies/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Supplies_Inventory(conn).deleteToSuppliesInventory(id) == 1, "Item deleted", "Item not found");
            }
        });

        // ================= volunteers =================
        app.get("/api/volunteers", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(Rows.of(new Volunteers(conn).retrieveVolunteer()));
            }
        });

        app.post("/api/volunteers", ctx -> {
            Map<String, Object> b = body(ctx);
            String name = required(b, "volunteer_name", "Name");
            String role = required(b, "role", "Role");

            try (Connection conn = db.get_connection()) {
                new Volunteers(conn).addToVolunteers(name, role);
                ctx.json(Map.of("message", "Volunteer added!"));
            }
        });

        app.delete("/api/volunteers/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Volunteers(conn).deleteToVolunteers(id) == 1, "Volunteer deleted", "Volunteer not found");
            }
        });

        // ================= volunteer shifts =================
        app.get("/api/shifts", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(Rows.of(new Volunteer_Shift(conn).retrieveVolunteerShift()));
            }
        });

        app.post("/api/shifts", ctx -> {
            Map<String, Object> b = body(ctx);
            int volunteerId = intRequired(b, "volunteer_ID", "Volunteer");
            String branch = required(b, "branch", "Branch");
            LocalDate date = dateRequired(b, "date", "Date");

            try (Connection conn = db.get_connection()) {
                new Volunteer_Shift(conn).addToVolunteerShift(volunteerId, branch, shelterDate(date));
                ctx.json(Map.of("message", "Shift added!"));
            }
        });

        app.delete("/api/shifts/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Volunteer_Shift(conn).deleteToVolunteerShift(id) == 1, "Shift deleted", "Shift not found");
            }
        });

        // ================= adoptions =================
        app.get("/api/adoptions", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(new Adoptions(conn).listAdoptions());
            }
        });

        app.post("/api/adoptions", ctx -> {
            Map<String, Object> b = body(ctx);
            int adoptionId = intRequired(b, "adoption_ID", "Adoption ID");
            String name = required(b, "adopter_name", "Adopter name");
            int age = intRequired(b, "age", "Age");
            String city = required(b, "city", "City");
            String barangay = required(b, "barangay", "Barangay");
            String phone = required(b, "phone_number", "Phone number");
            int animalId = intRequired(b, "animal_ID", "Animal ID");
            String email = required(b, "email", "Email");
            LocalDate date = dateRequired(b, "date_adopted", "Date adopted");
            String status = required(b, "status", "Status");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Adoptions(conn).addAdoption(adoptionId, name, age, city, barangay, phone, animalId, email, date, status);
                if (!ok) throw new BadInput("Could not add the adoption (check the Animal ID exists and the Adoption ID is unused)");
                ctx.json(Map.of("message", "Adoption added!"));
            }
        });

        app.delete("/api/adoptions/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Adoptions(conn).deleteAdoption(id), "Adoption deleted", "Adoption not found");
            }
        });

        // ================= animal medical treatment =================
        app.get("/api/treatments", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(new Animal_Medical_Treatment(conn).listTreatments());
            }
        });

        app.post("/api/treatments", ctx -> {
            Map<String, Object> b = body(ctx);
            int animalId = intRequired(b, "animal_ID", "Animal ID");
            int conditionId = intRequired(b, "medicalcondition_ID", "Medical condition ID");
            String medication = required(b, "medication_name", "Medication");
            LocalDate date = dateRequired(b, "date_treatment", "Date of treatment");
            String category = required(b, "treatment_category", "Treatment category");
            String type = required(b, "treatment_type", "Treatment type");
            String status = required(b, "status", "Status");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Animal_Medical_Treatment(conn).addTreatment(animalId, conditionId, medication, date, category, type, status);
                if (!ok) throw new BadInput("Could not add the treatment (check the Animal ID and Medical condition ID exist)");
                ctx.json(Map.of("message", "Treatment added!"));
            }
        });

        app.delete("/api/treatments/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Animal_Medical_Treatment(conn).deleteTreatment(id), "Treatment deleted", "Treatment not found");
            }
        });

        // ================= medical conditions =================

        app.get("/api/conditions", ctx -> {
            try (Connection conn = db.get_connection()) {
                ctx.json(new Animal_Medical_Condition(conn).getAllConditionsList());
            }
        });

        app.post("/api/conditions", ctx -> {
            Map<String, Object> b = body(ctx);
            int animalId = intRequired(b, "animal_ID", "Animal");
            String name = required(b, "condition_name", "Condition name");
            String classification = required(b, "condition_classification", "Classification");
            String state = required(b, "condition_state", "State");
            LocalDate start = dateRequired(b, "start_date", "Start date");
            LocalDate end = dateOptional(b, "end_date", "End date");
            if (end != null && end.isBefore(start)) throw new BadInput("End date cannot be before start date");

            try (Connection conn = db.get_connection()) {
                new Animal_Medical_Condition(conn).addConditionOrThrow(animalId, name, classification, state, start, end);
                ctx.json(Map.of("message", "Condition added!"));
            }
        });

        app.delete("/api/conditions/{id}", ctx -> {
            int id = idParam(ctx);
            try (Connection conn = db.get_connection()) {
                respond(ctx, new Animal_Medical_Condition(conn).deleteConditionOrThrow(id), "Condition deleted", "Condition not found");
            }
        });
// ================= reports =================
        app.get("/api/reports/animal", ctx -> {
            int id = queryInt(ctx, "animal_id", "Animal ID");
            try (Connection conn = db.get_connection()) {
                ReportGenerator rg = new ReportGenerator(conn);
                ctx.json(Map.of(
                        "medication", rg.generateAnimalMedicationReport(id),
                        "routine", rg.generateSpeciesRoutineMedicationReport(id),
                        "adoption", rg.getAnimalAdoptionStatus(id),
                        "conditions", rg.generateAnimalConditionReport(id)));
            }
        });

        app.get("/api/reports/animal-rescue", ctx -> {
            int year = queryInt(ctx, "year", "Year");
            Integer month = queryIntOptional(ctx, "month", "Month");
            try (Connection conn = db.get_connection()) {
                ctx.json(new ReportGenerator(conn).generateAnimalRescueReport(year, month));
            }
        });

        app.get("/api/reports/branch-treatment", ctx -> {
            String branch = queryRequired(ctx, "branch", "Branch");
            String medication = queryRequired(ctx, "medication", "Medication");
            try (Connection conn = db.get_connection()) {
                ctx.json(new ReportGenerator(conn).generateBranchTreatmentReport(branch, medication));
            }
        });

        app.get("/api/reports/donations", ctx -> {
            int year = queryInt(ctx, "year", "Year");
            int month = queryInt(ctx, "month", "Month");
            try (Connection conn = db.get_connection()) {
                ctx.json(new ReportGenerator(conn).generateDonationReport(year, month));
            }
        });

        app.get("/api/reports/supplies", ctx -> {
            int year = queryInt(ctx, "year", "Year");
            int month = queryInt(ctx, "month", "Month");
            String category = ctx.queryParam("category");
            String item = ctx.queryParam("item");
            if (category != null && category.isBlank()) category = null;
            if (item != null && item.isBlank()) item = null;
            try (Connection conn = db.get_connection()) {
                ctx.json(new ReportGenerator(conn).generateSupplyTrackingReport(year, month, category, item));
            }
        });

        app.get("/api/reports/volunteers", ctx -> {
            String branch = queryRequired(ctx, "branch", "Branch");
            int year = queryInt(ctx, "year", "Year");
            Integer volunteerId = queryIntOptional(ctx, "volunteer_id", "Volunteer");
            try (Connection conn = db.get_connection()) {
                ctx.json(new ReportGenerator(conn).generateVolunteersReportData(branch, year, volunteerId));
            }
        });

        app.get("/api/reports/adoptions", ctx -> {
            int year = queryInt(ctx, "year", "Year");
            int month = queryInt(ctx, "month", "Month");
            try (Connection conn = db.get_connection()) {
                ctx.json(new ReportGenerator(conn).getMonthlyAdoptionRows(month, year));
            }
        });

        // ---------- adoptions (ID in the URL, so the Adoption ID can't be changed) ----------
        app.put("/api/adoptions/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            String name = required(b, "adopter_name", "Adopter name");
            int age = intRequired(b, "age", "Age");
            String city = required(b, "city", "City");
            String barangay = required(b, "barangay", "Barangay");
            String phone = required(b, "phone_number", "Phone number");
            int animalId = intRequired(b, "animal_ID", "Animal ID");
            String email = required(b, "email", "Email");
            LocalDate date = dateRequired(b, "date_adopted", "Date adopted");
            String status = required(b, "status", "Status");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Adoptions(conn).updateAdoption(id, name, age, city, barangay, phone, animalId, email, date, status);
                if (!ok) throw new BadInput("Could not update the adoption (check it exists and the Animal ID is valid)");
                ctx.json(Map.of("message", "Adoption updated!"));
            }
        });

// ---------- treatments ----------
        app.put("/api/treatments/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            int animalId = intRequired(b, "animal_ID", "Animal ID");
            int conditionId = intRequired(b, "medicalcondition_ID", "Medical condition ID");
            String medication = required(b, "medication_name", "Medication");
            LocalDate date = dateRequired(b, "date_treatment", "Date of treatment");
            String category = required(b, "treatment_category", "Treatment category");
            String type = required(b, "treatment_type", "Treatment type");
            String status = required(b, "status", "Status");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Animal_Medical_Treatment(conn).updateTreatment(id, animalId, conditionId, medication, date, category, type, status);
                if (!ok) throw new BadInput("Could not update the treatment (check it exists and the Animal ID / Condition ID are valid)");
                ctx.json(Map.of("message", "Treatment updated!"));
            }
        });

// ---------- medical conditions ----------
        app.put("/api/conditions/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            int animalId = intRequired(b, "animal_ID", "Animal");
            String name = required(b, "condition_name", "Condition name");
            String classification = required(b, "condition_classification", "Classification");
            String state = required(b, "condition_state", "State");
            LocalDate start = dateRequired(b, "start_date", "Start date");
            LocalDate end = dateOptional(b, "end_date", "End date");
            if (end != null && end.isBefore(start)) throw new BadInput("End date cannot be before start date");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Animal_Medical_Condition(conn).updateCondition(id, animalId, name, classification, state, start, end);
                if (!ok) throw new BadInput("Could not update the condition (check it exists and the Animal is valid)");
                ctx.json(Map.of("message", "Condition updated!"));
            }
        });

// ---------- volunteers ----------
        app.put("/api/volunteers/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            String name = required(b, "volunteer_name", "Name");
            String role = required(b, "role", "Role");

            try (Connection conn = db.get_connection()) {
                respond(ctx, new Volunteers(conn).update(id, name, role), "Volunteer updated!", "Volunteer not found");
            }
        });

// ---------- shifts ----------
        app.put("/api/shifts/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            int volunteerId = intRequired(b, "volunteer_ID", "Volunteer");
            String branch = required(b, "branch", "Branch");
            LocalDate date = dateRequired(b, "date", "Date");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Volunteer_Shift(conn).update(id, volunteerId, branch, shelterDate(date));
                if (!ok) throw new BadInput("Could not update the shift (check it exists)");
                ctx.json(Map.of("message", "Shift updated!"));
            }
        });

// ---------- donations ----------
        app.put("/api/donations/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            String item = required(b, "item_name", "Item name");
            String donor = required(b, "donor_name", "Donor name");
            String branch = required(b, "branch", "Branch");
            String type = oneOf(b, "donation_type", "Donation type", "Cash", "In-kind");
            int amount = intRequired(b, "amount", "Amount");
            LocalDate date = dateRequired(b, "date_received", "Date received");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Donations(conn).update(id, item, donor, branch, type, amount, shelterDate(date));
                respond(ctx, ok, "Donation updated!", "Donation not found");
            }
        });

// ---------- supplies ----------
        app.put("/api/supplies/{id}", ctx -> {
            int id = idParam(ctx);
            Map<String, Object> b = body(ctx);
            String name = required(b, "item_name", "Item name");
            String type = oneOf(b, "item_type", "Type", "restock", "usage");
            String category = oneOf(b, "category", "Category", "Medicine", "Food", "Cash");
            int quantity = intRequired(b, "quantity", "Quantity");
            LocalDate date = dateRequired(b, "record_date", "Record date");

            try (Connection conn = db.get_connection()) {
                boolean ok = new Supplies_Inventory(conn).update(id, name, type, category, quantity, shelterDate(date));
                respond(ctx, ok, "Item updated!", "Item not found");
            }
        });

        // ================= errors (always JSON so the pages can show the message) =================
        app.exception(BadInput.class, (e, ctx) ->
                ctx.status(400).json(Map.of("error", e.getMessage())));

        app.exception(SQLIntegrityConstraintViolationException.class, (e, ctx) -> {
            String msg = e.getMessage() != null && e.getMessage().contains("Duplicate")
                    ? "That record already exists (duplicate name, or the volunteer already has a shift that day)."
                    : "Invalid data: " + e.getMessage();
            ctx.status(409).json(Map.of("error", msg));
        });

        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            ctx.status(500).json(Map.of("error", e.getMessage() == null ? "Server error" : e.getMessage()));
        });

        System.out.println("Server running at http://localhost:3333/login.html");
    }

    // HELPERS

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }

    // thrown when the form data is wrong
    static class BadInput extends RuntimeException {
        BadInput(String message) { super(message); }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> body(Context ctx) {
        return ctx.bodyAsClass(Map.class);
    }

    private static int idParam(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new BadInput("Invalid ID");
        }
    }

    private static void respond(Context ctx, boolean ok, String okMessage, String notFoundMessage) {
        if (ok) ctx.json(Map.of("message", okMessage));
        else ctx.status(404).json(Map.of("error", notFoundMessage));
    }

    // trimmed text, or null when missing/blank
    private static String optional(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) return null;
        String s = v.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private static String required(Map<String, Object> m, String key, String label) {
        String s = optional(m, key);
        if (s == null) throw new BadInput(label + " is required");
        return s;
    }

    private static String oneOf(Map<String, Object> m, String key, String label, String... allowed) {
        String s = required(m, key, label);
        if (!List.of(allowed).contains(s)) throw new BadInput(label + " must be one of: " + String.join(", ", allowed));
        return s;
    }

    private static int parseWholeNumber(String s, String label) {
        try {
            int n = Integer.parseInt(s);
            if (n < 0) throw new BadInput(label + " cannot be negative");
            return n;
        } catch (NumberFormatException e) {
            throw new BadInput(label + " must be a whole number");
        }
    }

    private static int intRequired(Map<String, Object> m, String key, String label) {
        return parseWholeNumber(required(m, key, label), label);
    }

    private static int intOrZero(Map<String, Object> m, String key, String label) {
        String s = optional(m, key);
        return s == null ? 0 : parseWholeNumber(s, label);
    }

    private static Integer intOptional(Map<String, Object> m, String key, String label) {
        String s = optional(m, key);
        return s == null ? null : parseWholeNumber(s, label);
    }

    // donations supplies shift files take dates as dd MM yyyy text
    private static String shelterDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd MM yyyy", Locale.ENGLISH));
    }

    private static LocalDate dateRequired(Map<String, Object> m, String key, String label) {
        try {
            return LocalDate.parse(required(m, key, label));
        } catch (DateTimeParseException e) {
            throw new BadInput(label + " is not a valid date");
        }
    }

    private static String queryRequired(Context ctx, String key, String label) {
        String s = ctx.queryParam(key);
        if (s == null || s.isBlank()) throw new BadInput(label + " is required");
        return s.trim();
    }

    private static int queryInt(Context ctx, String key, String label) {
        return parseWholeNumber(queryRequired(ctx, key, label), label);
    }

    private static Integer queryIntOptional(Context ctx, String key, String label) {
        String s = ctx.queryParam(key);
        return (s == null || s.isBlank()) ? null : parseWholeNumber(s.trim(), label);
    }

    // reads and validates the JSON the animal form sends
    private static class AnimalForm {
        String name, status, branch, diet, species, breed, skinColor, eyeColor;
        Integer age;
        LocalDate dateRegistry;

        static AnimalForm from(Map<String, Object> b) {
            AnimalForm f = new AnimalForm();
            f.name = required(b, "name", "Name");
            f.branch = required(b, "branch", "Branch");
            f.dateRegistry = dateRequired(b, "date_registry", "Registry date");
            f.age = intOptional(b, "age", "Age");
            f.status = "Deceased".equals(optional(b, "status")) ? "Deceased" : "Alive"; // matches the ENUM
            f.diet = optional(b, "diet");
            f.species = optional(b, "species");
            f.breed = optional(b, "breed");
            f.skinColor = optional(b, "skin_color");
            f.eyeColor = optional(b, "eye_color");
            return f;
        }
    }

    private static LocalDate dateOptional(Map<String, Object> m, String key, String label) {
        String s = optional(m, key);
        if (s == null) return null;
        try { return LocalDate.parse(s); }
        catch (DateTimeParseException e) { throw new BadInput(label + " is not a valid date"); }
    }
}