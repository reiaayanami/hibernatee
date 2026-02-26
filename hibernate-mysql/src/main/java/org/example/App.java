package org.example;

import jakarta.persistence.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.util.List;
import java.util.Properties;

public class App {

    public static void main(String[] args) {
        SessionFactory sf = buildSessionFactory();

        Long id = 1L;

        // 1) INSERT
//        try (Session session = sf.openSession()) {
//            Transaction tx = session.beginTransaction();
//
//            Student s = new Student("Ivan2", "Petrenko");
//            session.persist(s);
//
//            tx.commit();
//            id = s.getId();
//            System.out.println("\nCreated: " + s);
//        }

        // 2) SELECT by id
//        try (Session session = sf.openSession()) {
//            Student s = session.get(Student.class, id);
//            System.out.println("\nLoaded: " + s);
//        }
//
//        // 3) UPDATE (dirty checking)
//        try (Session session = sf.openSession()) {
//            Transaction tx = session.beginTransaction();
//
//            Student s = session.get(Student.class, id); // managed
//            s.setFirstName("Ivan-Updated");             // змінюємо поле
//
//            tx.commit(); // flush -> UPDATE
//            System.out.println("\nUpdated: " + s);
//        }
//
//        // 4) HQL
//        try (Session session = sf.openSession()) {
//            List<Student> list = session.createQuery(
//                    "select s from Student s order by s.id",
//                    Student.class
//            ).getResultList();
//
//            System.out.println("\nAll students:");
//            list.forEach(System.out::println);
//        }
//
//        // 5) DELETE
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = session.get(Student.class, id);
            session.remove(s);

            tx.commit();
            System.out.println("\nDeleted id=" + id);
        }

        sf.close();
    }

    private static SessionFactory buildSessionFactory() {
        Properties props = new Properties();
        try (InputStream in = App.class.getClassLoader().getResourceAsStream("hibernate.properties")) {
            if (in == null) throw new IllegalStateException("hibernate.properties not found in src/main/resources");
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Configuration cfg = new Configuration();
        cfg.setProperties(props);
        cfg.addAnnotatedClass(Student.class);

        return cfg.buildSessionFactory();
    }
}

/* ========= Entity ========= */
@Entity
@Table(name = "students")
class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    public Student() {}

    public Student(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", firstName='" + firstName + "', lastName='" + lastName + "'}";
    }
}