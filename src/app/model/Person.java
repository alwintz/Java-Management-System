package app.model;                                         // Lives in the model package

import com.fasterxml.jackson.annotation.JsonIgnore;        // Hides a getter from the JSON
import jakarta.persistence.GeneratedValue;                 // Lets the database create the id
import jakarta.persistence.GenerationType;                 // How the id is created
import jakarta.persistence.Id;                             // Marks the primary key
import jakarta.persistence.MappedSuperclass;               // Parent class whose fields go into the children's tables

@MappedSuperclass                                          // No own table: its fields are added to students and teachers tables
public abstract class Person {                             // abstract = you can't create a plain Person, only a Student or Teacher

    @Id                                                    // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // Database numbers it: 1, 2, 3...
    private Long id;

    private String firstName;                              // Shared by students and teachers
    private String lastName;
    private String email;

    // Empty constructor, required by JPA
    protected Person() {
    }

    // Constructor used by the children (Students, Teachers)
    protected Person(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    // Each child must say what role it is → polymorphism
    @JsonIgnore                                            // Not sent in the API's JSON
    public abstract String getRole();

    // Shared method: "Tim Zeynalov"
    @JsonIgnore                                            // Not sent in the API's JSON
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    // Setters
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}