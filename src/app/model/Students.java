package app.model;                                         // Lives in the model package

import jakarta.persistence.Entity;                         // Marks the class as a database table
import jakarta.persistence.Table;                          // Sets the table name

@Entity                                                    // This class becomes a database table
@Table(name = "students")                                  // Table name: students
public class Students extends Person {                     // A student IS a Person → inherits id, names, email

    // Empty constructor, required by JPA
    public Students() {
    }

    // Passes the data up to Person's constructor
    public Students(String firstName, String lastName, String email) {
        super(firstName, lastName, email);                 // super = call the parent (Person)
    }

    // Students' own version of the abstract method from Person
    @Override
    public String getRole() {
        return "Student";
    }
}