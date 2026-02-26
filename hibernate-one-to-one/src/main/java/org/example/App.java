package org.example;

import jakarta.persistence.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.util.Properties;

public class App {

    public static void main(String[] args) {
        SessionFactory sf = buildSessionFactory();

        Long studentId;

        // ---------------------------------------
        // 1) Створюємо Student + Profile одним commit
        // Демонструємо cascade=PERSIST
        // ---------------------------------------
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = new Student("Ivan");
            StudentProfile p = new StudentProfile("380991112233", "Likes Hibernate");

            // зв’язуємо обидві сторони правильно
            s.setProfile(p);

            // завдяки cascade=PERSIST профіль збережеться автоматично
            session.persist(s);

            tx.commit();
            studentId = s.getId();
            System.out.println("\nCreated studentId=" + studentId);
        }

        // ---------------------------------------
        // 2) Зчитуємо і показуємо shared PK
        // ---------------------------------------
        try (Session session = sf.openSession()) {
            StudentProfile p = session.get(StudentProfile.class, studentId);
            System.out.println("\nProfile loaded by SAME id:");
            System.out.println("profile.studentId=" + p.getId() + ", phone=" + p.getPhone() + ", bio=" + p.getBio());
        }

        // ---------------------------------------
        // 3) orphanRemoval demo:
        // відв’язали профіль -> Hibernate видалить його з БД
        // ---------------------------------------
        try (Session session = sf.openSession()) {
            System.out.println("\n=== orphanRemoval demo ===");
            Transaction tx = session.beginTransaction();

            Student s = session.get(Student.class, studentId);

            // Відв’язали профіль
            s.setProfile(null);

            tx.commit(); // <- тут має піти DELETE student_profiles

            System.out.println("Profile should be deleted now.");
        }

        // Перевірка: профілю немає
        try (Session session = sf.openSession()) {
            StudentProfile p = session.get(StudentProfile.class, studentId);
            System.out.println("\nProfile after orphanRemoval = " + p);
        }

        // ---------------------------------------
        // 4) cascade REMOVE demo:
        // створимо знову профіль і потім видалимо студента,
        // щоб профіль видалився каскадом.
        // ---------------------------------------
        Long studentId2;
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = new Student("Olia");
            s.setProfile(new StudentProfile("380671234567", "2nd profile"));

            session.persist(s);
            tx.commit();
            studentId2 = s.getId();
        }

        try (Session session = sf.openSession()) {
            System.out.println("\n=== cascade REMOVE demo ===");
            Transaction tx = session.beginTransaction();

            Student s = session.get(Student.class, studentId2);
            session.remove(s); // <- має видалити і профіль

            tx.commit();
            System.out.println("Deleted studentId2=" + studentId2 + " with cascade.");
        }

        // Перевірка: ні студента, ні профілю
        try (Session session = sf.openSession()) {
            System.out.println("Student exists? " + (session.get(Student.class, studentId2) != null));
            System.out.println("Profile exists? " + (session.get(StudentProfile.class, studentId2) != null));
        }

        sf.close();
    }

    private static SessionFactory buildSessionFactory() {
        Properties props = new Properties();
        try (InputStream in = App.class.getClassLoader().getResourceAsStream("hibernate.properties")) {
            if (in == null) throw new IllegalStateException("hibernate.properties not found");
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Configuration cfg = new Configuration();
        cfg.setProperties(props);
        cfg.addAnnotatedClass(Student.class);
        cfg.addAnnotatedClass(StudentProfile.class);

        return cfg.buildSessionFactory();
    }
}

/* ============================================================
   Student
   ============================================================ */
@Entity
@Table(name = "students")
class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /**
     * OneToOne: Student -> Profile
     *
     * mappedBy = "student" означає:
     * - owning side знаходиться в StudentProfile.student
     * - там лежить FK/PK student_id
     *
     * cascade:
     * - PERSIST: при persist(student) persist(profile)
     * - REMOVE: при remove(student) remove(profile)
     *
     * orphanRemoval=true:
     * - якщо student.profile = null -> профіль видалиться
     */
    @OneToOne(mappedBy = "student",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.REMOVE},
            orphanRemoval = true)
    private StudentProfile profile;

    public Student() {}
    public Student(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }

    public StudentProfile getProfile() { return profile; }

    /**
     * Дуже важливо: синхронізувати дві сторони зв’язку.
     * Інакше Hibernate може не поставити FK або зробити зайві UPDATE.
     */
    public void setProfile(StudentProfile profile) {
        // якщо був старий профіль — відв’язуємо його
        if (this.profile != null) {
            this.profile.setStudent(null);
        }
        this.profile = profile;
        if (profile != null) {
            profile.setStudent(this);
        }
    }
}

/* ============================================================
   StudentProfile (owning side, shared PK)
   ============================================================ */
@Entity
@Table(name = "student_profiles")
class StudentProfile {

    /**
     * shared primary key:
     * - PK профілю = student_id
     * - він же FK на students.id
     */
    @Id
    @Column(name = "student_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId // <- ключ: бере id зі student і підставляє в це поле id
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(length = 50)
    private String phone;

    @Column(length = 200)
    private String bio;

    public StudentProfile() {}
    public StudentProfile(String phone, String bio) {
        this.phone = phone;
        this.bio = bio;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public String getPhone() { return phone; }
    public String getBio() { return bio; }
}