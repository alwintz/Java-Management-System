package app.repository;                                        // Lives in the repository package

import app.model.Lessons;                                      // Our Lessons model class
import org.springframework.data.jpa.repository.JpaRepository;  // Spring's ready-made database access

// Spring creates the code automatically: save, findAll, findById, deleteById
public interface LessonsRepository extends JpaRepository<Lessons, Long> {
}