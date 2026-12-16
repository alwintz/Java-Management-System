package app.repository;                                        // Lives in the repository package

import app.model.Teachers;                                     // Our Teachers model class
import org.springframework.data.jpa.repository.JpaRepository;  // Spring's ready-made database access

// Spring creates the code automatically: save, findAll, findById, deleteById
public interface TeachersRepository extends JpaRepository<Teachers, Long> {
}