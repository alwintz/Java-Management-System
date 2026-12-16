package app.controller;                                        // Lives in the controller package

import app.model.Attendance;                                   // PRESENT / ABSENT
import app.model.Enrollment;                                   // Our Enrollment model class
import app.repository.EnrollmentRepository;                    // Database access for enrollments
import app.repository.LessonsRepository;                      // Database access for lessons
import app.repository.StudentsRepository;                     // Database access for students
import org.springframework.http.ResponseEntity;                // Lets us return 404, 409 etc.
import org.springframework.web.bind.annotation.*;              // @RestController, @GetMapping, @PostMapping, etc.

import java.util.List;                                         // Java's List type

@RestController                                                // This class answers HTTP requests
@RequestMapping("/lessons/{lessonId}/students")                // URLs look like /lessons/1/students
public class EnrollmentController {

    private final EnrollmentRepository enrollments;            // Read and write enrollments
    private final StudentsRepository students;                 // Look up students
    private final LessonsRepository lessons;                   // Look up lessons

    // Spring passes the three repositories in automatically
    public EnrollmentController(EnrollmentRepository enrollments,
                                StudentsRepository students,
                                LessonsRepository lessons) {
        this.enrollments = enrollments;
        this.students = students;
        this.lessons = lessons;
    }

    // SHOW ATTENDANCE: GET /lessons/1/students
    @GetMapping
    public List<Enrollment> getByLesson(@PathVariable Long lessonId) {
        return enrollments.findByLessonId(lessonId);           // All students of this lesson
    }

    // ASSIGN: POST /lessons/1/students/2 → assigns student 2 to lesson 1
    @PostMapping("/{studentId}")
    public ResponseEntity<Enrollment> assign(@PathVariable Long lessonId, @PathVariable Long studentId) {
        var student = students.findById(studentId);            // Look for the student
        var lesson = lessons.findById(lessonId);               // Look for the lesson
        if (student.isEmpty() || lesson.isEmpty()) {           // One of them doesn't exist
            return ResponseEntity.notFound().build();          // → 404
        }
        if (enrollments.existsByStudentIdAndLessonId(studentId, lessonId)) {  // Already assigned
            return ResponseEntity.status(409).build();         // → 409 Conflict
        }
        Enrollment saved = enrollments.save(new Enrollment(student.get(), lesson.get()));  // Create and save
        return ResponseEntity.ok(saved);                       // → 200 OK
    }

    // MARK ATTENDANCE: PUT /lessons/1/students/attendance/5?value=PRESENT
    @PutMapping("/attendance/{enrollmentId}")
    public ResponseEntity<Enrollment> markAttendance(@PathVariable Long enrollmentId,
                                                     @RequestParam Attendance value) {
        return enrollments.findById(enrollmentId)              // Look for the enrollment
                .map(e -> {                                    // Found → set attendance
                    e.setAttendance(value);
                    return ResponseEntity.ok(enrollments.save(e));  // Save and return 200 OK
                })
                .orElse(ResponseEntity.notFound().build());    // Not found → 404
    }
}