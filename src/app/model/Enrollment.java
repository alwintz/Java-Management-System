package app.model;                                         // Lives in the model package

import jakarta.persistence.*;                              // @Entity, @Id, @ManyToOne, @JoinColumn, etc.
import org.hibernate.annotations.OnDelete;                 // Lets the database clean up automatically
import org.hibernate.annotations.OnDeleteAction;           // The type of clean-up (CASCADE)

@Entity                                                    // This class becomes a database table
@Table(name = "enrollments",                               // Table name: enrollments
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "lesson_id"}))  // A student can't be assigned to the same lesson twice
public class Enrollment {

    @Id                                                    // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // Database numbers it: 1, 2, 3...
    private Long id;

    @ManyToOne                                             // Many enrollments can belong to one student
    @JoinColumn(name = "student_id", nullable = false)     // Column that stores the student's id
    @OnDelete(action = OnDeleteAction.CASCADE)             // Student deleted → their enrollments are deleted too
    private Students student;

    @ManyToOne                                             // Many enrollments can belong to one lesson
    @JoinColumn(name = "lesson_id", nullable = false)      // Column that stores the lesson's id
    @OnDelete(action = OnDeleteAction.CASCADE)             // Lesson deleted → its enrollments are deleted too
    private Lessons lesson;

    @Enumerated(EnumType.STRING)                           // Saves "PRESENT"/"ABSENT" as text, not as 0/1
    private Attendance attendance;                         // Empty (null) until attendance is marked

    // Empty constructor, required by JPA
    public Enrollment() {
    }

    // Constructor to assign a student to a lesson
    public Enrollment(Students student, Lessons lesson) {
        this.student = student;
        this.lesson = lesson;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Students getStudent() {
        return student;
    }

    public Lessons getLesson() {
        return lesson;
    }

    public Attendance getAttendance() {
        return attendance;
    }

    // Setter (only attendance can change; student and lesson stay fixed)
    public void setAttendance(Attendance attendance) {
        this.attendance = attendance;
    }
}