package app.view;                                              // Lives in the view package

import app.model.Students;                                     // Our Students model class
import org.springframework.boot.CommandLineRunner;             // Spring calls run() after startup
import org.springframework.stereotype.Component;               // Tells Spring to create this class
import org.springframework.web.client.RestClient;              // HTTP client to call our API

import java.util.List;                                         // Java's List type

@Component                                                     // Spring creates this object when the app starts
public class ConsoleMenu implements CommandLineRunner {         // Runs after the app is ready

    private final RestClient api = RestClient.create("http://localhost:8080");  // HTTP client for our API
    private final ConsoleHelper helper;                        // The shared methods from ConsoleHelper

    // Spring passes the ConsoleHelper in automatically
    public ConsoleMenu(ConsoleHelper helper) {
        this.helper = helper;
    }

    // ================= MAIN MENU =================
    @Override
    public void run(String... args) {
        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Students");
            System.out.println("2. Lessons");
            System.out.println("X. Exit");

            String choice = helper.ask("Choose: ").toUpperCase();
            switch (choice) {
                case "1" -> studentsMenu();                    // Go to the students menu
                case "2" -> System.out.println("Lessons: coming soon.");  // Placeholder
                case "X" -> helper.exit();                     // Close the program
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ================= STUDENTS MENU =================
    private void studentsMenu() {
        while (true) {
            System.out.println("\n=== STUDENTS ===");
            System.out.println("1. Add student");
            System.out.println("2. Show students");
            System.out.println("3. Update student");
            System.out.println("4. Delete student");
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = helper.ask("Choose: ").toUpperCase();
            switch (choice) {
                case "1" -> addStudent();                      // Create
                case "2" -> showStudents();                    // Read
                case "3" -> updateStudent();                   // Update
                case "4" -> deleteStudent();                   // Delete
                case "B" -> { return; }                        // Back to main menu
                case "X" -> helper.exit();                     // Close the program
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ---------- 1. ADD ----------
    private void addStudent() {
        System.out.println("\n=== ADD STUDENT === (empty input = cancel)");
        String firstName = helper.ask("First name: ");
        if (firstName.isEmpty()) return;                       // Empty → cancel
        String lastName = helper.ask("Last name: ");
        if (lastName.isEmpty()) return;
        String email = helper.ask("Email: ");
        if (email.isEmpty()) return;

        Students created = api.post()                          // HTTP POST = add
                .uri("/students")
                .body(new Students(firstName, lastName, email))
                .retrieve()
                .body(Students.class);

        System.out.println("Student added with id " + created.getId());
    }

    // ---------- 2. SHOW ----------
    private void showStudents() {
        List<Students> students = helper.loadStudents();       // Get all students
        System.out.println("\n=== ALL STUDENTS ===");
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        for (Students s : students) {                          // One line per student
            System.out.println("ID " + s.getId() + ": " + s.getFirstName() + " "
                    + s.getLastName() + " (" + s.getEmail() + ")");
        }
    }

    // ---------- 3. UPDATE ----------
    private void updateStudent() {
        Students s = helper.chooseStudent("UPDATE STUDENT");   // Pick a student
        if (s == null) return;                                 // Back was chosen

        System.out.println("(empty input = keep current value)");
        String firstName = helper.ask("First name [" + s.getFirstName() + "]: ");
        String lastName = helper.ask("Last name [" + s.getLastName() + "]: ");
        String email = helper.ask("Email [" + s.getEmail() + "]: ");

        Students changes = new Students(                       // Empty → keep old value
                firstName.isEmpty() ? s.getFirstName() : firstName,
                lastName.isEmpty() ? s.getLastName() : lastName,
                email.isEmpty() ? s.getEmail() : email
        );

        api.put()                                              // HTTP PUT = update
                .uri("/students/{id}", s.getId())
                .body(changes)
                .retrieve()
                .toBodilessEntity();

        System.out.println("Student updated.");
    }

    // ---------- 4. DELETE ----------
    private void deleteStudent() {
        Students s = helper.chooseStudent("DELETE STUDENT");   // Pick a student
        if (s == null) return;                                 // Back was chosen

        String answer = helper.ask("Delete " + s.getFirstName() + " " + s.getLastName() + "? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {                   // Anything but y → cancel
            System.out.println("Cancelled.");
            return;
        }

        api.delete()                                           // HTTP DELETE
                .uri("/students/{id}", s.getId())
                .retrieve()
                .toBodilessEntity();

        System.out.println("Student deleted.");
    }
}