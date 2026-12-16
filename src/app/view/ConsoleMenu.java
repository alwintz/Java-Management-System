package app.view;                                              // Lives in the view package

import app.model.Attendance;                                   // PRESENT / ABSENT
import app.model.Enrollment;                                   // Student + lesson + attendance
import app.model.Lessons;                                      // Our Lessons model class
import app.model.Person;                                       // Parent class of Students and Teachers
import app.model.Students;                                     // Our Students model class
import app.model.Teachers;                                     // Our Teachers model class
import org.springframework.boot.CommandLineRunner;             // Spring calls run() after startup
import org.springframework.core.ParameterizedTypeReference;    // Helper to read a JSON list into a List
import org.springframework.stereotype.Component;               // Tells Spring to create this class
import org.springframework.web.client.HttpClientErrorException;  // Error answers from the API (404, 409)
import org.springframework.web.client.RestClient;              // HTTP client to call our API

import java.time.LocalDate;                                    // Java's date type
import java.util.ArrayList;                                    // A list we can add to
import java.util.List;                                         // Java's List type

@Component                                                     // Spring creates this object when the app starts
public class ConsoleMenu implements CommandLineRunner {         // Runs after the app is ready

    private final RestClient api = RestClient.create("http://localhost:8080");  // HTTP client for our API
    private final ConsoleHelper helper;                        // Shared methods from ConsoleHelper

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
            System.out.println("2. Teachers");
            System.out.println("3. Lessons");
            System.out.println("4. Show all people");
            System.out.println("X. Exit");

            String choice = helper.ask("Choose: ").toUpperCase();
            switch (choice) {
                case "1" -> studentsMenu();
                case "2" -> teachersMenu();
                case "3" -> lessonsMenu();
                case "4" -> showAllPeople();
                case "X" -> helper.exit();
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ================= SHOW ALL PEOPLE (inheritance + polymorphism) =================
    private void showAllPeople() {
        List<Person> people = new ArrayList<>();               // One list for BOTH types, possible because both extend Person
        people.addAll(helper.loadStudents());                  // Add all students
        people.addAll(helper.loadTeachers());                  // Add all teachers

        System.out.println("\n=== ALL PEOPLE ===");
        if (people.isEmpty()) {
            System.out.println("No people yet.");
            return;
        }
        for (Person p : people) {                              // Each p is a Students or Teachers object
            helper.printPerson(p);                             // getRole() prints "Student" or "Teacher" automatically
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
                case "1" -> addStudent();
                case "2" -> showStudents();
                case "3" -> updateStudent();
                case "4" -> deleteStudent();
                case "B" -> { return; }
                case "X" -> helper.exit();
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addStudent() {
        System.out.println("\n=== ADD STUDENT === (empty input = cancel)");
        String firstName = helper.ask("First name: ");
        if (firstName.isEmpty()) return;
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

    private void showStudents() {
        List<Students> students = helper.loadStudents();
        System.out.println("\n=== ALL STUDENTS ===");
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        for (Students s : students) {
            helper.printPerson(s);                             // Same print method as for teachers
        }
    }

    private void updateStudent() {
        Students s = helper.chooseStudent("UPDATE STUDENT");
        if (s == null) return;

        System.out.println("(empty input = keep current value)");
        String firstName = helper.ask("First name [" + s.getFirstName() + "]: ");
        String lastName = helper.ask("Last name [" + s.getLastName() + "]: ");
        String email = helper.ask("Email [" + s.getEmail() + "]: ");

        Students changes = new Students(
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

    private void deleteStudent() {
        Students s = helper.chooseStudent("DELETE STUDENT");
        if (s == null) return;

        String answer = helper.ask("Delete " + s.getFullName() + "? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        api.delete()                                           // HTTP DELETE
                .uri("/students/{id}", s.getId())
                .retrieve()
                .toBodilessEntity();
        System.out.println("Student deleted.");
    }

    // ================= TEACHERS MENU =================
    private void teachersMenu() {
        while (true) {
            System.out.println("\n=== TEACHERS ===");
            System.out.println("1. Add teacher");
            System.out.println("2. Show teachers");
            System.out.println("3. Update teacher");
            System.out.println("4. Delete teacher");
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = helper.ask("Choose: ").toUpperCase();
            switch (choice) {
                case "1" -> addTeacher();
                case "2" -> showTeachers();
                case "3" -> updateTeacher();
                case "4" -> deleteTeacher();
                case "B" -> { return; }
                case "X" -> helper.exit();
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addTeacher() {
        System.out.println("\n=== ADD TEACHER === (empty input = cancel)");
        String firstName = helper.ask("First name: ");
        if (firstName.isEmpty()) return;
        String lastName = helper.ask("Last name: ");
        if (lastName.isEmpty()) return;
        String email = helper.ask("Email: ");
        if (email.isEmpty()) return;
        String subject = helper.ask("Subject: ");
        if (subject.isEmpty()) return;

        Teachers created = api.post()                          // HTTP POST = add
                .uri("/teachers")
                .body(new Teachers(firstName, lastName, email, subject))
                .retrieve()
                .body(Teachers.class);
        System.out.println("Teacher added with id " + created.getId());
    }

    private void showTeachers() {
        List<Teachers> teachers = helper.loadTeachers();
        System.out.println("\n=== ALL TEACHERS ===");
        if (teachers.isEmpty()) {
            System.out.println("No teachers yet.");
            return;
        }
        for (Teachers t : teachers) {
            helper.printPerson(t);                             // Same print method as for students
            System.out.println("   Subject: " + t.getSubject());  // Teacher-only field
        }
    }

    private void updateTeacher() {
        Teachers t = helper.chooseTeacher("UPDATE TEACHER");
        if (t == null) return;

        System.out.println("(empty input = keep current value)");
        String firstName = helper.ask("First name [" + t.getFirstName() + "]: ");
        String lastName = helper.ask("Last name [" + t.getLastName() + "]: ");
        String email = helper.ask("Email [" + t.getEmail() + "]: ");
        String subject = helper.ask("Subject [" + t.getSubject() + "]: ");

        Teachers changes = new Teachers(
                firstName.isEmpty() ? t.getFirstName() : firstName,
                lastName.isEmpty() ? t.getLastName() : lastName,
                email.isEmpty() ? t.getEmail() : email,
                subject.isEmpty() ? t.getSubject() : subject
        );
        api.put()                                              // HTTP PUT = update
                .uri("/teachers/{id}", t.getId())
                .body(changes)
                .retrieve()
                .toBodilessEntity();
        System.out.println("Teacher updated.");
    }

    private void deleteTeacher() {
        Teachers t = helper.chooseTeacher("DELETE TEACHER");
        if (t == null) return;

        String answer = helper.ask("Delete " + t.getFullName() + "? Their lessons will have no teacher. (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        api.delete()                                           // HTTP DELETE
                .uri("/teachers/{id}", t.getId())
                .retrieve()
                .toBodilessEntity();
        System.out.println("Teacher deleted.");
    }

    // ================= LESSONS MENU =================
    private void lessonsMenu() {
        while (true) {
            System.out.println("\n=== LESSONS ===");
            System.out.println("1. Add lesson");
            System.out.println("2. Show lessons");
            System.out.println("3. Update lesson");
            System.out.println("4. Delete lesson");
            System.out.println("5. Assign student to lesson");
            System.out.println("6. Mark attendance");
            System.out.println("7. Show attendance");
            System.out.println("B. Back");
            System.out.println("X. Exit");

            String choice = helper.ask("Choose: ").toUpperCase();
            switch (choice) {
                case "1" -> addLesson();
                case "2" -> showLessons();
                case "3" -> updateLesson();
                case "4" -> deleteLesson();
                case "5" -> assignStudent();
                case "6" -> markAttendance();
                case "7" -> showAttendance();
                case "B" -> { return; }
                case "X" -> helper.exit();
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ---------- 1. ADD LESSON ----------
    private void addLesson() {
        System.out.println("\n=== ADD LESSON === (empty input = cancel)");
        String title = helper.ask("Title: ");
        if (title.isEmpty()) return;
        LocalDate date = helper.askDate("Date (YYYY-MM-DD): ");
        if (date == null) return;
        Teachers teacher = helper.chooseTeacher("CHOOSE TEACHER");  // Pick from the teachers list
        if (teacher == null) {
            System.out.println("Cancelled. Add a teacher first if the list is empty.");
            return;
        }

        Lessons created = api.post()                           // HTTP POST = add
                .uri("/lessons")
                .body(new Lessons(title, teacher, date))
                .retrieve()
                .body(Lessons.class);
        System.out.println("Lesson added with id " + created.getId());
    }

    // ---------- 2. SHOW LESSONS ----------
    private void showLessons() {
        List<Lessons> lessons = helper.loadLessons();
        System.out.println("\n=== ALL LESSONS ===");
        if (lessons.isEmpty()) {
            System.out.println("No lessons yet.");
            return;
        }
        for (Lessons l : lessons) {
            System.out.println("ID " + l.getId() + ": " + l.getTitle()
                    + " | Teacher: " + teacherName(l) + " | Date: " + l.getDate());
        }
    }

    // ---------- 3. UPDATE LESSON ----------
    private void updateLesson() {
        Lessons l = helper.chooseLesson("UPDATE LESSON");
        if (l == null) return;

        System.out.println("(empty input = keep current value)");
        String title = helper.ask("Title [" + l.getTitle() + "]: ");
        LocalDate date = helper.askDate("Date [" + l.getDate() + "]: ");

        Teachers teacher = l.getTeacher();                     // Keep the current teacher by default
        String change = helper.ask("Teacher [" + teacherName(l) + "] - change? (y/n): ");
        if (change.equalsIgnoreCase("y")) {
            Teachers chosen = helper.chooseTeacher("CHOOSE TEACHER");
            if (chosen != null) teacher = chosen;              // Back → keep the old teacher
        }
        if (teacher == null) {
            System.out.println("A lesson needs a teacher. Update cancelled.");
            return;
        }

        Lessons changes = new Lessons(
                title.isEmpty() ? l.getTitle() : title,
                teacher,
                date == null ? l.getDate() : date
        );
        api.put()                                              // HTTP PUT = update
                .uri("/lessons/{id}", l.getId())
                .body(changes)
                .retrieve()
                .toBodilessEntity();
        System.out.println("Lesson updated.");
    }

    // ---------- 4. DELETE LESSON ----------
    private void deleteLesson() {
        Lessons l = helper.chooseLesson("DELETE LESSON");
        if (l == null) return;

        String answer = helper.ask("Delete " + l.getTitle() + "? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        api.delete()                                           // HTTP DELETE
                .uri("/lessons/{id}", l.getId())
                .retrieve()
                .toBodilessEntity();
        System.out.println("Lesson deleted.");
    }

    // ---------- 5. ASSIGN STUDENT ----------
    private void assignStudent() {
        Lessons l = helper.chooseLesson("ASSIGN: choose lesson");      // First pick the lesson
        if (l == null) return;
        Students s = helper.chooseStudent("ASSIGN: choose student");   // Then pick the student
        if (s == null) return;

        try {
            api.post()                                         // HTTP POST /lessons/1/students/2
                    .uri("/lessons/{lessonId}/students/{studentId}", l.getId(), s.getId())
                    .retrieve()
                    .toBodilessEntity();
            System.out.println(s.getFullName() + " assigned to " + l.getTitle() + ".");
        } catch (HttpClientErrorException e) {                 // API answered with an error
            if (e.getStatusCode().value() == 409) {            // 409 = already assigned
                System.out.println("This student is already assigned to this lesson.");
            } else {
                System.out.println("Could not assign: " + e.getStatusCode());
            }
        }
    }

    // ---------- 6. MARK ATTENDANCE ----------
    private void markAttendance() {
        Lessons l = helper.chooseLesson("MARK ATTENDANCE: choose lesson");
        if (l == null) return;

        List<Enrollment> list = loadEnrollments(l.getId());    // Students in this lesson
        System.out.println("\n=== MARK ATTENDANCE: " + l.getTitle() + " (" + l.getDate() + ") ===");
        if (list.isEmpty()) {
            System.out.println("No students assigned to this lesson.");
            return;
        }
        System.out.println("(Enter = skip student)");
        for (Enrollment e : list) {                            // Ask for each student
            String choice = helper.ask(e.getStudent().getFullName() + ":  1. Present  2. Absent  → ");
            Attendance value;
            if (choice.equals("1")) value = Attendance.PRESENT;
            else if (choice.equals("2")) value = Attendance.ABSENT;
            else continue;                                     // Anything else → skip this student

            api.put()                                          // HTTP PUT .../attendance/5?value=PRESENT
                    .uri("/lessons/{lessonId}/students/attendance/{id}?value={value}",
                            l.getId(), e.getId(), value)
                    .retrieve()
                    .toBodilessEntity();
        }
        System.out.println("Attendance saved.");
    }

    // ---------- 7. SHOW ATTENDANCE ----------
    // Shows every lesson with its students and their status, no selection needed
    private void showAttendance() {
        List<Lessons> lessons = helper.loadLessons();          // All lessons
        System.out.println("\n=== ATTENDANCE ===");
        if (lessons.isEmpty()) {
            System.out.println("No lessons yet.");
            return;
        }
        for (Lessons l : lessons) {                            // One block per lesson
            System.out.println("\n" + l.getTitle() + " (" + l.getDate() + ") - Teacher: " + teacherName(l));
            List<Enrollment> list = loadEnrollments(l.getId());  // Students in this lesson
            if (list.isEmpty()) {
                System.out.println("   No students assigned.");
                continue;                                      // Next lesson
            }
            for (Enrollment e : list) {                        // One line per student
                String status = e.getAttendance() == null ? "NOT MARKED" : e.getAttendance().toString();
                System.out.println("   " + e.getStudent().getFullName() + "   " + status);
            }
        }
    }

    // Gets all enrollments of one lesson from the API
    private List<Enrollment> loadEnrollments(Long lessonId) {
        List<Enrollment> list = api.get()                      // HTTP GET /lessons/1/students
                .uri("/lessons/{lessonId}/students", lessonId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Enrollment>>() {});
        return list == null ? List.of() : list;               // Never return null
    }

    // Teacher's name, or "none" if the teacher was deleted
    private String teacherName(Lessons l) {
        return l.getTeacher() == null ? "none" : l.getTeacher().getFullName();
    }
}