package org.example;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class App {
    public static void main(String[] args) {
        var sf = HibernateUtil.getSessionFactory();

        Long id;

        // HQL
        // 1) CREATE
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Student s = new Student("Ivan", "Petrenko");
            Student s2 = new Student("Ivan2", "Petrenko");
            Student s3 = new Student("Ivan3", "Petrenko");
            session.persist(s); // transient -> managed, INSERT буде на flush/commit
            session.persist(s2);
            session.persist(s3);

            tx.commit();
            id = s.getId();
            System.out.println("\nCreated: " + s);
        }

        // 2) READ (get)
//        try (Session session = sf.openSession()) {
//            Student s = session.get(Student.class, id);
//            System.out.println("\nLoaded by id: " + s);
//        }

        // 3) UPDATE (dirty checking)
//        try (Session session = sf.openSession()) {
//            Transaction tx = session.beginTransaction();
//
//            Student s = session.get(Student.class, id); // managed
//            s.setFirstName("Ivan-Updated"); // Hibernate сам зробить UPDATE при commit
//
//            tx.commit();
//            System.out.println("\nUpdated (dirty checking): " + s);
//        }
//
//        try (Session session = sf.openSession()) {
//            Student s = session.get(Student.class, id);
//            System.out.println("\nLoaded by id: " + s);
//        }
//
//        // 4) HQL (працює з КЛАСАМИ та ПОЛЯМИ, не з таблицями/колонками)
//        try (Session session = sf.openSession()) {
//            List<Student> list = session.createQuery(
//                            "select s from Student s where s.firstName like :p", Student.class)
//                    .setParameter("p", "Ivan%")
//                    .getResultList();
//
//            System.out.println("\nHQL result:");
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

        HibernateUtil.shutdown();
    }
}