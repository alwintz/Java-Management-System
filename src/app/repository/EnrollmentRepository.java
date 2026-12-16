package app.repository;                                        // Lives in the repository package

import app.model.Enrollment;                                   // Our Enrollment model class
import org.springframework.data.jpa.repository.JpaRepository;  // Spring's ready-made database access

import java.util.List;                                         // Java's List type

// Spring creates the code automatically: save, findAll, findById, deleteById
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // All enrollments of one lesson (used for attendance)
    // Spring builds the query from the method name: find...By + Lesson + Id
    List<Enrollment> findByLessonId(Long lessonId);

    // Checks if a student is already assigned to a lesson
    boolean existsByStudentIdAndLessonId(Long studentId, Long lessonId);
}