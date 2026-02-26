package hbA;

import jakarta.persistence.*;

@Entity                         // 1) Каже: клас = сутність (таблиця в БД)
@Table(name = "students")       // 2) Яка саме таблиця (якщо не вказати, буде students/Student залежно від стратегії)
public class Student {

    @Id                           // 3) Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 4) IDENTITY = “айді генерує БД” (auto-increment/identity column).
    // Hibernate зробить INSERT, потім прочитає згенерований id.
    private Long id;

    @Column(name="first_name", nullable=false, length=100)
    // 5) Column: як поле мапиться на колонку.
    // nullable=false => NOT NULL
    // length=100 => довжина VARCHAR
    private String firstName;

    @Column(name="last_name", nullable=false, length=100)
    private String lastName;

    public Student() {} // 6) Hibernate потрібен no-args constructor

    public Student(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    @Override public String toString() {
        return "Student{id=" + id + ", first='" + firstName + "', last='" + lastName + "'}";
    }
}