package app.view;                                              // Lives in the view package

import app.model.Lessons;                                      // Our Lessons model class
import app.model.Person;                                       // Parent class of Students and Teachers
import app.model.Students;                                     // Our Students model class
import app.model.Teachers;                                     // Our Teachers model class
import org.springframework.core.ParameterizedTypeReference;    // Helper to read a JSON list into a List
import org.springframework.stereotype.Component;               // Tells Spring to create this class
import org.springframework.web.client.RestClient;              // HTTP client to call our API

import java.time.LocalDate;                                    // Java's date type
import java.time.format.DateTimeParseException;                // Error when a date is typed wrong
import java.util.List;                                         // Java's List type
import java.util.Scanner;                                      // Reads what the user types

@Component                                                     // Spring creates one object and gives it to ConsoleMenu
public class ConsoleHelper {                                   // Shared small methods used by the menus

    private final RestClient api = RestClient.create("http://localhost:8080");  // HTTP client for our API
    private final Scanner scanner = new Scanner(System.in);                     // Keyboard input

    // Shows a question and returns the typed answer
    public String ask(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    // Asks for a date in format YYYY-MM-DD; empty input returns null
    public LocalDate askDate(String label) {
        while (true) {
            String input = ask(label);
            if (input.isEmpty()) return null;                  // Empty → caller decides (cancel or keep)
            try {
                return LocalDate.parse(input);                 // "2026-12-20" → date
            } catch (DateTimeParseException e) {
                System.out.println("Wrong format. Use YYYY-MM-DD, e.g. 2026-12-20.");  // Ask again
            }
        }
    }

    // Closes the program
    public void exit() {
        System.out.println("Goodbye!");
        System.exit(0);
    }

    // Prints ANY person (student or teacher) → polymorphism:
    // Java calls Students.getRole() or Teachers.getRole() depending on the real object
    public void printPerson(Person p) {
        System.out.println("ID " + p.getId() + ": " + p.getFullName()
                + " (" + p.getEmail() + ") - " + p.getRole());
    }

    // ---------- Students ----------

    // Gets all students from the API
    public List<Students> loadStudents() {
        List<Students> list = api.get()
                .uri("/students")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Students>>() {});
        return list == null ? List.of() : list;               // Never return null
    }

    // Shows a numbered student list and returns the chosen one (null = Back)
    public Students chooseStudent(String title) {
        while (true) {
            List<Students> students = loadStudents();
            System.out.println("\n=== " + title + " ===");
            if (students.isEmpty()) {
                System.out.println("No students yet.");
                return null;
            }
            for (int i = 0; i < students.size(); i++) {
                System.out.println((i + 1) + ". " + students.get(i).getFullName());
            }
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = ask("Select a student: ").toUpperCase();
            if (choice.equals("B")) return null;
            if (choice.equals("X")) exit();
            try {
                return students.get(Integer.parseInt(choice) - 1);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Invalid option.");
            }
        }
    }

    // ---------- Teachers ----------

    // Gets all teachers from the API
    public List<Teachers> loadTeachers() {
        List<Teachers> list = api.get()
                .uri("/teachers")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Teachers>>() {});
        return list == null ? List.of() : list;               // Never return null
    }

    // Shows a numbered teacher list and returns the chosen one (null = Back)
    public Teachers chooseTeacher(String title) {
        while (true) {
            List<Teachers> teachers = loadTeachers();
            System.out.println("\n=== " + title + " ===");
            if (teachers.isEmpty()) {
                System.out.println("No teachers yet.");
                return null;
            }
            for (int i = 0; i < teachers.size(); i++) {
                Teachers t = teachers.get(i);
                System.out.println((i + 1) + ". " + t.getFullName() + " (" + t.getSubject() + ")");
            }
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = ask("Select a teacher: ").toUpperCase();
            if (choice.equals("B")) return null;
            if (choice.equals("X")) exit();
            try {
                return teachers.get(Integer.parseInt(choice) - 1);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Invalid option.");
            }
        }
    }

    // ---------- Lessons ----------

    // Gets all lessons from the API
    public List<Lessons> loadLessons() {
        List<Lessons> list = api.get()
                .uri("/lessons")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Lessons>>() {});
        return list == null ? List.of() : list;               // Never return null
    }

    // Shows a numbered lesson list and returns the chosen one (null = Back)
    public Lessons chooseLesson(String title) {
        while (true) {
            List<Lessons> lessons = loadLessons();
            System.out.println("\n=== " + title + " ===");
            if (lessons.isEmpty()) {
                System.out.println("No lessons yet.");
                return null;
            }
            for (int i = 0; i < lessons.size(); i++) {
                Lessons l = lessons.get(i);
                System.out.println((i + 1) + ". " + l.getTitle() + " (" + l.getDate() + ")");
            }
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = ask("Select a lesson: ").toUpperCase();
            if (choice.equals("B")) return null;
            if (choice.equals("X")) exit();
            try {
                return lessons.get(Integer.parseInt(choice) - 1);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Invalid option.");
            }
        }
    }
}