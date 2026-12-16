package app.controller;

import app.model.Students;
import app.repository.StudentsRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentsRepository repository;

    // Spring passes the repository in automatically
    public StudentController(StudentsRepository repository) {
        this.repository = repository;
    }

    // READ all: GET /students
    @GetMapping
    public List<Students> getAll() {
        return repository.findAll();
    }

    // READ one: GET /students/1
    @GetMapping("/{id}")
    public ResponseEntity<Students> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ADD: POST /students
    @PostMapping
    public Students add(@RequestBody Students student) {
        return repository.save(student);
    }

    // UPDATE: PUT /students/1
    @PutMapping("/{id}")
    public ResponseEntity<Students> update(@PathVariable Long id, @RequestBody Students data) {
        return repository.findById(id)
                .map(student -> {
                    student.setFirstName(data.getFirstName());
                    student.setLastName(data.getLastName());
                    student.setEmail(data.getEmail());
                    return ResponseEntity.ok(repository.save(student));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE: DELETE /students/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}