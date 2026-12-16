package app.controller;                                        // Lives in the controller package

import app.model.Lessons;                                      // Our Lessons model class
import app.model.Teachers;                                     // Our Teachers model class
import app.repository.LessonsRepository;                      // Database access for lessons
import app.repository.TeachersRepository;                     // Database access for teachers
import org.springframework.http.ResponseEntity;                // Lets us return 400, 404 or 204 responses
import org.springframework.web.bind.annotation.*;              // @RestController, @GetMapping, @PostMapping, etc.

import java.util.List;                                         // Java's List type

@RestController                                                // This class answers HTTP requests
@RequestMapping("/lessons")                                    // All URLs start with /lessons
public class LessonController {

    private final LessonsRepository repository;                // Read and write lessons
    private final TeachersRepository teachers;                 // Look up teachers

    // Spring passes both repositories in automatically
    public LessonController(LessonsRepository repository, TeachersRepository teachers) {
        this.repository = repository;
        this.teachers = teachers;
    }

    // READ all: GET /lessons
    @GetMapping
    public List<Lessons> getAll() {
        return repository.findAll();                           // Returns all lessons (with their teacher) as JSON
    }

    // READ one: GET /lessons/1
    @GetMapping("/{id}")
    public ResponseEntity<Lessons> getById(@PathVariable Long id) {
        return repository.findById(id)                         // Look for the lesson
                .map(ResponseEntity::ok)                       // Found → 200 OK
                .orElse(ResponseEntity.notFound().build());    // Not found → 404
    }

    // ADD: POST /lessons
    // Body example: {"title":"Java Basics","teacher":{"id":1},"date":"2026-12-20"}
    @PostMapping
    public ResponseEntity<Lessons> add(@RequestBody Lessons lesson) {
        Teachers teacher = findTeacher(lesson.getTeacher());   // Load the full teacher by its id
        if (teacher == null) {                                 // No teacher or wrong id
            return ResponseEntity.badRequest().build();        // → 400 Bad Request
        }
        lesson.setTeacher(teacher);                            // Link the real teacher
        return ResponseEntity.ok(repository.save(lesson));     // Save and return 200 OK
    }

    // UPDATE: PUT /lessons/1
    @PutMapping("/{id}")
    public ResponseEntity<Lessons> update(@PathVariable Long id, @RequestBody Lessons data) {
        Teachers teacher = findTeacher(data.getTeacher());     // Load the full teacher by its id
        if (teacher == null) {                                 // No teacher or wrong id
            return ResponseEntity.badRequest().build();        // → 400 Bad Request
        }
        return repository.findById(id)                         // Look for the lesson
                .map(lesson -> {                               // Found → change its values
                    lesson.setTitle(data.getTitle());
                    lesson.setTeacher(teacher);
                    lesson.setDate(data.getDate());
                    return ResponseEntity.ok(repository.save(lesson));  // Save and return 200 OK
                })
                .orElse(ResponseEntity.notFound().build());    // Not found → 404
    }

    // DELETE: DELETE /lessons/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {                      // Lesson doesn't exist
            return ResponseEntity.notFound().build();          // → 404
        }
        repository.deleteById(id);                             // Delete it
        return ResponseEntity.noContent().build();             // → 204 (done, no data)
    }

    // The request only contains the teacher's id → load the full teacher from the database
    private Teachers findTeacher(Teachers fromRequest) {
        if (fromRequest == null || fromRequest.getId() == null) {
            return null;                                       // No teacher sent
        }
        return teachers.findById(fromRequest.getId()).orElse(null);  // null if the id doesn't exist
    }
}