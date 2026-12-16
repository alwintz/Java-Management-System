package app.model;                                         // Lives in the model package

import jakarta.persistence.Entity;                         // Marks the class as a database table
import jakarta.persistence.Table;                          // Sets the table name

@Entity                                                    // This class becomes a database table
@Table(name = "teachers")                                  // Table name: teachers
public class Teachers extends Person {                     // A teacher IS a Person → inherits id, names, email

    private String subject;                                // Teacher-only field, e.g. "Java"

    // Empty constructor, required by JPA
    public Teachers() {
    }

    // Names and email go up to Person, subject stays here
    public Teachers(String firstName, String lastName, String email, String subject) {
        super(firstName, lastName, email);                 // super = call the parent (Person)
        this.subject = subject;
    }

    // Teachers' own version of the abstract method from Person
    @Override
    public String getRole() {
        return "Teacher";
    }

    // Getter
    public String getSubject() {
        return subject;
    }

    // Setter
    public void setSubject(String subject) {
        this.subject = subject;
    }
}