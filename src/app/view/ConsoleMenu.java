package app.view;                                              // This class lives in the app.view package (the "View" in MVC)

import app.model.Students;                                     // Our Students model class, used to send and receive student data
import org.springframework.boot.CommandLineRunner;             // Interface: Spring calls its run() method automatically after startup
import org.springframework.core.ParameterizedTypeReference;    // Helper to read a JSON list into List<Students>
import org.springframework.stereotype.Component;               // Annotation: tells Spring to create this class automatically
import org.springframework.web.client.RestClient;              // Spring's HTTP client, used to call our REST API

import java.util.List;                                         // Java's List type, to hold the students returned by the API
import java.util.Scanner;                                      // Reads what the user types in the console

@Component                                                     // Spring creates one object of this class when the app starts
public class ConsoleMenu implements CommandLineRunner {         // CommandLineRunner = Spring runs this class after the app is ready

    private final RestClient api = RestClient.create("http://localhost:8080");  // HTTP client pointing to our own API
    private final Scanner scanner = new Scanner(System.in);                     // Reads keyboard input from the console

    @Override                                                  // We replace the run() method from CommandLineRunner
    public void run(String... args) {                          // Spring calls this automatically after startup
        while (true) {                                         // Keep showing the main menu until the user exits
            System.out.println("\n=== MAIN MENU ===");         // Menu title
            System.out.println("1. Add student");              // Option 1: create a new student
            System.out.println("2. Show students");            // Option 2: list all students
            System.out.println("X. Exit");                     // Option X: close the program
            System.out.print("Choose: ");                      // Ask the user for a choice

            String choice = scanner.nextLine().trim().toUpperCase();  // Read input, remove spaces, make uppercase (x → X)
            switch (choice) {                                  // Decide what to do based on the input
                case "1" -> addStudent();                      // 1 → go to the add-student screen
                case "2" -> showStudents();                    // 2 → go to the student list
                case "X" -> exit();                            // X → close the program
                default -> System.out.println("Invalid option.");  // Anything else → error message, menu shows again
            }
        }
    }

    // ---------- ADD ----------
    private void addStudent() {                                // Screen for creating a new student
        System.out.println("\n=== ADD STUDENT === (empty input = cancel)");  // Title + hint how to cancel
        String firstName = ask("First name: ");                // Ask for the first name
        if (firstName.isEmpty()) return;                       // Empty → cancel and go back to the main menu
        String lastName = ask("Last name: ");                  // Ask for the last name
        if (lastName.isEmpty()) return;                        // Empty → cancel
        String email = ask("Email: ");                         // Ask for the email
        if (email.isEmpty()) return;                           // Empty → cancel

        Students created = api.post()                          // Send an HTTP POST request (= add)
                .uri("/students")                              // To the URL http://localhost:8080/students
                .body(new Students(firstName, lastName, email))  // The new student, sent as JSON
                .retrieve()                                    // Send the request and get the response
                .body(Students.class);                         // Turn the JSON response back into a Students object

        System.out.println("Student added with id " + created.getId());  // Show the id the database gave it
    }

    // ---------- READ (list) ----------
    private void showStudents() {                              // Screen that lists all students
        while (true) {                                         // Stay on this screen until Back or Exit
            List<Students> students = api.get()                // Send an HTTP GET request (= read)
                    .uri("/students")                          // To http://localhost:8080/students
                    .retrieve()                                // Send the request and get the response
                    .body(new ParameterizedTypeReference<List<Students>>() {});  // Turn the JSON list into List<Students>

            System.out.println("\n=== STUDENTS ===");          // Screen title
            if (students == null || students.isEmpty()) {      // If there are no students in the database
                System.out.println("No students yet.");        // Tell the user
                return;                                        // Go back to the main menu
            }
            for (int i = 0; i < students.size(); i++) {        // Loop through all students
                Students s = students.get(i);                  // Take the student at position i
                System.out.println((i + 1) + ". " + s.getFirstName() + " " + s.getLastName());  // Print "1. Anna Mueller"
            }
            System.out.println("B. Back");                     // Option: back to the main menu
            System.out.println("X. Exit");                     // Option: close the program
            System.out.print("Select a student: ");            // Ask which student

            String choice = scanner.nextLine().trim().toUpperCase();  // Read the user's input
            if (choice.equals("B")) return;                    // B → back to the main menu
            if (choice.equals("X")) exit();                    // X → close the program

            try {                                              // The input might not be a valid number
                int index = Integer.parseInt(choice) - 1;      // Convert "1" to 0 (lists start at 0)
                studentMenu(students.get(index));              // Open the commands for the selected student
            } catch (NumberFormatException | IndexOutOfBoundsException e) {  // Not a number, or number too big
                System.out.println("Invalid option.");         // Show an error, the list appears again
            }
        }
    }

    // ---------- Commands for one student ----------
    private void studentMenu(Students student) {               // Screen with commands for one selected student
        while (true) {                                         // Stay here until Back, Exit or Delete
            System.out.println("\n=== " + student.getFirstName() + " " + student.getLastName() + " ===");  // Student's name as title
            System.out.println("1. Show details");             // Option 1: show all data
            System.out.println("2. Update student");           // Option 2: change the data
            System.out.println("3. Delete student");           // Option 3: remove the student
            System.out.println("B. Back");                     // Option: back to the student list
            System.out.println("X. Exit");                     // Option: close the program
            System.out.print("Choose: ");                      // Ask for a choice

            String choice = scanner.nextLine().trim().toUpperCase();  // Read the user's input
            switch (choice) {                                  // Decide what to do
                case "1" -> showDetails(student);              // 1 → print the details
                case "2" -> student = updateStudent(student);  // 2 → update, and keep the new version
                case "3" -> {                                  // 3 → delete
                    if (deleteStudent(student)) return;        // If really deleted, go back to the list
                }
                case "B" -> { return; }                        // B → back to the student list
                case "X" -> exit();                            // X → close the program
                default -> System.out.println("Invalid option.");  // Anything else → error message
            }
        }
    }

    // ---------- READ (one) ----------
    private void showDetails(Students s) {                     // Prints all data of one student
        System.out.println("\nID:         " + s.getId());      // The id from the database
        System.out.println("First name: " + s.getFirstName()); // First name
        System.out.println("Last name:  " + s.getLastName());  // Last name
        System.out.println("Email:      " + s.getEmail());     // Email
    }

    // ---------- UPDATE ----------
    private Students updateStudent(Students s) {               // Changes a student's data, returns the updated student
        System.out.println("\n=== UPDATE === (empty input = keep current value)");  // Title + hint
        String firstName = ask("First name [" + s.getFirstName() + "]: ");  // Ask, showing the current value in [ ]
        String lastName = ask("Last name [" + s.getLastName() + "]: ");     // Same for last name
        String email = ask("Email [" + s.getEmail() + "]: ");               // Same for email

        Students changes = new Students(                       // Build an object with the new values
                firstName.isEmpty() ? s.getFirstName() : firstName,  // Empty → keep old value, else use new one
                lastName.isEmpty() ? s.getLastName() : lastName,     // Same for last name
                email.isEmpty() ? s.getEmail() : email               // Same for email
        );

        Students updated = api.put()                           // Send an HTTP PUT request (= update)
                .uri("/students/{id}", s.getId())              // To /students/1 ({id} is replaced by the student's id)
                .body(changes)                                 // The new values, sent as JSON
                .retrieve()                                    // Send the request and get the response
                .body(Students.class);                         // Turn the JSON response into a Students object

        System.out.println("Student updated.");                // Confirm to the user
        return updated;                                        // Return the new version so the menu shows the new name
    }

    // ---------- DELETE ----------
    private boolean deleteStudent(Students s) {                // Deletes a student, returns true if deleted
        String answer = ask("Delete " + s.getFirstName() + " " + s.getLastName() + "? (y/n): ");  // Ask for confirmation
        if (!answer.equalsIgnoreCase("y")) {                   // If the answer is not y or Y
            System.out.println("Cancelled.");                  // Tell the user nothing happened
            return false;                                      // Not deleted, stay in the student menu
        }
        api.delete()                                           // Send an HTTP DELETE request
                .uri("/students/{id}", s.getId())              // To /students/1
                .retrieve()                                    // Send the request
                .toBodilessEntity();                           // DELETE returns no data, so we don't read a body
        System.out.println("Student deleted.");                // Confirm to the user
        return true;                                           // Deleted, the caller goes back to the list
    }

    // ---------- Helpers ----------
    private String ask(String label) {                         // Small helper: show a question and read the answer
        System.out.print(label);                               // Print the question, e.g. "First name: "
        return scanner.nextLine().trim();                      // Return the typed answer without extra spaces
    }

    private void exit() {                                      // Closes the whole program
        System.out.println("Goodbye!");                        // Goodbye message
        System.exit(0);                                        // Stop Java (0 = finished normally)
    }
}