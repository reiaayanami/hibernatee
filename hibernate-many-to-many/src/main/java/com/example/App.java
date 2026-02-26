package com.example;

import jakarta.persistence.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.time.Instant;
import java.util.*;

/**
 * Проєкт D показує:
 * 1) Простий ManyToMany Student <-> Course (join table student_courses)
 * 2) "Правильний" ManyToMany через Enrollment (асоціативна сутність з полями)
 */
public class App {

    public static void main(String[] args) {
        SessionFactory sf = buildSessionFactory();

        Long studentId;

        // ---------------------------
        // 1) Seed data
        // ---------------------------
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = new Student("Ivan");
            Course c1 = new Course("DB-101", "Databases Basics");
            Course c2 = new Course("JAVA-201", "Java Core");

            session.persist(c1);
            session.persist(c2);
            session.persist(s);

            // A) Простий ManyToMany (join table)
            s.addCourseSimple(c1);
            s.addCourseSimple(c2);

            // Для Enrollment нам потрібні id (бо composite key), тому flush
            session.flush();

            // B) "Правильний" ManyToMany через Enrollment
            Enrollment e1 = Enrollment.create(s, c1, Instant.now(), 95);
            Enrollment e2 = Enrollment.create(s, c2, Instant.now(), 88);

            session.persist(e1);
            session.persist(e2);

            tx.commit();
            studentId = s.getId();
        }

        // ---------------------------
        // 2) Показуємо простий ManyToMany
        // ---------------------------
//        try (Session session = sf.openSession()) {
//            System.out.println("\n=== Simple ManyToMany (join table student_courses) ===");
//
//            Student s = session.get(Student.class, studentId);
//
//            // LAZY: coursesSimple підвантажиться при першому зверненні
//            for (Course c : s.getCoursesSimple()) {
//                System.out.println("Student " + s.getName() + " has course: " + c);
//            }
//        }
//
//        // ---------------------------
//        // 3) Показуємо "правильний" зв’язок через Enrollment
//        // ---------------------------
        try (Session session = sf.openSession()) {
            System.out.println("\n=== Enrollment as entity (course + grade + enrolledAt) ===");

            List<Enrollment> list = session.createQuery(
                    "select e from Enrollment e " +
                            "join fetch e.course " +
                            "join fetch e.student " +
                            "order by e.enrolledAt",
                    Enrollment.class
            ).getResultList();

            for (Enrollment e : list) {
                System.out.println(
                        "Student=" + e.getStudent().getName() +
                                ", Course=" + e.getCourse().getCode() +
                                ", Grade=" + e.getGrade() +
                                ", EnrolledAt=" + e.getEnrolledAt()
                );
            }
        }

        sf.close();
    }

    // ---------------------------
    // SessionFactory builder (properties)
    // ---------------------------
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

        // Реєструємо сутності
        cfg.addAnnotatedClass(Student.class);
        cfg.addAnnotatedClass(Course.class);
        cfg.addAnnotatedClass(Enrollment.class);

        return cfg.buildSessionFactory();
    }
}

/* ============================================================
   1) Student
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
     * A) Простий ManyToMany
     *
     * Join table student_courses:
     * - student_id
     * - course_id
     *
     * Це чистий зв’язок без додаткових полів.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "student_courses",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> coursesSimple = new LinkedHashSet<>();

    public Student() {}
    public Student(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }

    public Set<Course> getCoursesSimple() { return coursesSimple; }

    /**
     * Helper: тримаємо двосторонній зв’язок у Java
     */
    public void addCourseSimple(Course course) {
        coursesSimple.add(course);
        course.getStudentsSimple().add(this);
    }
}

/* ============================================================
   2) Course
   ============================================================ */
@Entity
@Table(name = "courses")
class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 200)
    private String title;

    /**
     * Зворотня сторона simple ManyToMany
     * mappedBy = поле в Student
     */
    @ManyToMany(mappedBy = "coursesSimple", fetch = FetchType.LAZY)
    private Set<Student> studentsSimple = new LinkedHashSet<>();

    public Course() {}
    public Course(String code, String title) {
        this.code = code;
        this.title = title;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public Set<Student> getStudentsSimple() { return studentsSimple; }

    @Override public String toString() {
        return "Course{id=" + id + ", code='" + code + "', title='" + title + "'}";
    }
}

/* ============================================================
   3) EnrollmentId (Composite key)
   ============================================================ */
@Embeddable
class EnrollmentId implements java.io.Serializable {
    private Long studentId;
    private Long courseId;

    public EnrollmentId() {}
    public EnrollmentId(Long studentId, Long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EnrollmentId that)) return false;
        return Objects.equals(studentId, that.studentId) &&
                Objects.equals(courseId, that.courseId);
    }

    @Override public int hashCode() {
        return Objects.hash(studentId, courseId);
    }
}

/* ============================================================
   4) Enrollment (асоціативна сутність)
   ============================================================ */
@Entity
@Table(name = "enrollments")
class Enrollment {

    /**
     * Тут ключ складається з двох частин (student_id, course_id).
     */
    @EmbeddedId
    private EnrollmentId id;

    /**
     * MapsId("studentId") означає:
     * - це поле student відповідає частині composite key studentId
     * - тобто student_id і в PK, і як FK на students.id
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("studentId")
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("courseId")
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "enrolled_at", nullable = false)
    private Instant enrolledAt;

    private Integer grade;

    public Enrollment() {}

    /**
     * Фабрика-метод щоб не забути правильно ініціалізувати id.
     */
    public static Enrollment create(Student student, Course course, Instant enrolledAt, Integer grade) {
        Enrollment e = new Enrollment();
        e.student = student;
        e.course = course;
        e.enrolledAt = enrolledAt;
        e.grade = grade;
        e.id = new EnrollmentId(student.getId(), course.getId());
        return e;
    }

    public EnrollmentId getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public Instant getEnrolledAt() { return enrolledAt; }
    public Integer getGrade() { return grade; }
}