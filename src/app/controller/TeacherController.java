package app.controller;                                        // Lives in the controller package

import app.model.Teachers;                                     // Our Teachers model class
import app.repository.TeachersRepository;                     // Database access for teachers
import org.springframework.http.ResponseEntity;                // Lets us return 404 or 204 responses
import org.springframework.web.bind.annotation.*;              // @RestController, @GetMapping, @PostMapping, etc.

import java.util.List;                                         // Java's List type

@RestController                                                // This class answers HTTP requests
@RequestMapping("/teachers")                                   // All URLs start with /teachers
public class TeacherController {

    private final TeachersRepository repository;               // Used to read and write teachers

    // Spring passes the repository in automatically
    public TeacherController(TeachersRepository repository) {
        this.repository = repository;
    }

    // READ all: GET /teachers
    @GetMapping
    public List<Teachers> getAll() {
        return repository.findAll();                           // Returns all teachers as JSON
    }

    // READ one: GET /teachers/1
    @GetMapping("/{id}")
    public ResponseEntity<Teachers> getById(@PathVariable Long id) {
        return repository.findById(id)                         // Look for the teacher
                .map(ResponseEntity::ok)                       // Found → 200 OK with the teacher
                .orElse(ResponseEntity.notFound().build());    // Not found → 404
    }

    // ADD: POST /teachers
    @PostMapping
    public Teachers add(@RequestBody Teachers teacher) {       // JSON body → Teachers object
        return repository.save(teacher);                       // Save and return it with its new id
    }

    // UPDATE: PUT /teachers/1
    @PutMapping("/{id}")
    public ResponseEntity<Teachers> update(@PathVariable Long id, @RequestBody Teachers data) {
        return repository.findById(id)                         // Look for the teacher
                .map(teacher -> {                              // Found → change its values
                    teacher.setFirstName(data.getFirstName());  // Setter inherited from Person
                    teacher.setLastName(data.getLastName());    // Setter inherited from Person
                    teacher.setEmail(data.getEmail());          // Setter inherited from Person
                    teacher.setSubject(data.getSubject());      // Teachers' own setter
                    return ResponseEntity.ok(repository.save(teacher));  // Save and return 200 OK
                })
                .orElse(ResponseEntity.notFound().build());    // Not found → 404
    }

    // DELETE: DELETE /teachers/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {                      // Teacher doesn't exist
            return ResponseEntity.notFound().build();          // → 404
        }
        repository.deleteById(id);                             // Delete it
        return ResponseEntity.noContent().build();             // → 204 (done, no data)
    }
}