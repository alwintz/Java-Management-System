package app.view;                                              // Lives in the view package, next to ConsoleMenu

import app.model.Students;                                     // Our Students model class
import org.springframework.core.ParameterizedTypeReference;    // Helper to read a JSON list into List<Students>
import org.springframework.stereotype.Component;               // Tells Spring to create this class automatically
import org.springframework.web.client.RestClient;              // HTTP client to call our API

import java.util.List;                                         // Java's List type
import java.util.Scanner;                                      // Reads what the user types

@Component                                                     // Spring creates one object and gives it to ConsoleMenu
public class ConsoleHelper {                                   // Shared small methods used by the menus

    private final RestClient api = RestClient.create("http://localhost:8080");  // HTTP client for our API
    private final Scanner scanner = new Scanner(System.in);                     // Keyboard input

    // Shows a question and returns the typed answer
    public String ask(String label) {
        System.out.print(label);                               // Print the question
        return scanner.nextLine().trim();                      // Return the answer without extra spaces
    }

    // Closes the program
    public void exit() {
        System.out.println("Goodbye!");
        System.exit(0);                                        // Stop Java (0 = finished normally)
    }

    // Gets all students from the API
    public List<Students> loadStudents() {
        List<Students> students = api.get()                    // HTTP GET = read
                .uri("/students")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Students>>() {});
        return students == null ? List.of() : students;       // Never return null
    }

    // Shows a numbered list and returns the chosen student (null = Back)
    public Students chooseStudent(String title) {
        while (true) {
            List<Students> students = loadStudents();          // Get the current list
            System.out.println("\n=== " + title + " ===");
            if (students.isEmpty()) {
                System.out.println("No students yet.");
                return null;
            }
            for (int i = 0; i < students.size(); i++) {        // Print "1. Tim Zeynalov"
                Students s = students.get(i);
                System.out.println((i + 1) + ". " + s.getFirstName() + " " + s.getLastName());
            }
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = ask("Select a student: ").toUpperCase();
            if (choice.equals("B")) return null;               // Back
            if (choice.equals("X")) exit();                    // Close the program
            try {
                return students.get(Integer.parseInt(choice) - 1);  // "1" → first student
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Invalid option.");         // Not valid → ask again
            }
        }
    }
}