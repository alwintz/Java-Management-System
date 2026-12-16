package app.model;                                         // Lives in the model package

import jakarta.persistence.*;                              // @Entity, @Id, @ManyToOne, @JoinColumn, etc.
import org.hibernate.annotations.OnDelete;                 // Lets the database clean up automatically
import org.hibernate.annotations.OnDeleteAction;           // The type of clean-up (SET_NULL)

import java.time.LocalDate;                                // Java's date type (e.g. 2026-12-20)

@Entity                                                    // This class becomes a database table
@Table(name = "lessons")                                   // Table name: lessons
public class Lessons {

    @Id                                                    // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // Database numbers it: 1, 2, 3...
    private Long id;

    private String title;                                  // Lesson name, e.g. "Java Basics"

    @ManyToOne                                             // Many lessons can have the same teacher
    @JoinColumn(name = "teacher_id")                       // Column that stores the teacher's id
    @OnDelete(action = OnDeleteAction.SET_NULL)            // Teacher deleted → lesson stays, teacher becomes empty
    private Teachers teacher;                              // Was a String, now a real teacher

    private LocalDate date;                                // Date of the lesson

    // Empty constructor, required by JPA
    public Lessons() {
    }

    // Constructor to create a lesson with data
    public Lessons(String title, Teachers teacher, LocalDate date) {
        this.title = title;
        this.teacher = teacher;
        this.date = date;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Teachers getTeacher() {
        return teacher;
    }

    public LocalDate getDate() {
        return date;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setTeacher(Teachers teacher) {
        this.teacher = teacher;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}