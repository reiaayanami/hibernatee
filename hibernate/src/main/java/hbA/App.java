package hbA;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class App {
    public static void main(String[] args) {
        var sf = HibernateUtil.getSessionFactory();

        Long id;

        // -------- CREATE --------
        // Важливо: persist = “зроби об’єкт managed”
        // SQL INSERT піде на flush/commit
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = new Student("Ivan", "Petrenko");
            session.persist(s);

            tx.commit();
            id = s.getId();
            System.out.println("\nCreated: " + s);
        }

        // -------- READ --------
        // session.get -> об’єкт одразу managed в межах цієї Session
        try (Session session = sf.openSession()) {
            Student s = session.get(Student.class, id);
            System.out.println("\nLoaded: " + s);
        }

        // -------- UPDATE (dirty checking) --------
        // Тут ключ: ми НЕ викликаємо session.update()
        // Ми змінюємо поле managed-об’єкта і робимо commit.
        // Hibernate бачить різницю і робить UPDATE сам.
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = session.get(Student.class, id); // managed
            s.setFirstName("Ivan-Updated");             // змінили поле

            tx.commit(); // <- Hibernate flush: UPDATE students set first_name=...
            System.out.println("\nUpdated: " + s);
        }

        // -------- HQL --------
        // HQL працює з класами/полями: Student, firstName
        // Це НЕ назви таблиць/колонок.
        try (Session session = sf.openSession()) {
            List<Student> list = session.createQuery(
                            "select s from Student s where s.firstName like :p",
                            Student.class
                    ).setParameter("p", "Ivan%")
                    .getResultList();

            System.out.println("\nHQL result:");
            list.forEach(System.out::println);
        }

        // -------- DELETE --------
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = session.get(Student.class, id);
            session.remove(s);

            tx.commit();
            System.out.println("\nDeleted id=" + id);
        }

        HibernateUtil.shutdown();
    }
}