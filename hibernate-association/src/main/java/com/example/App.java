package com.example;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class App {
    public static void main(String[] args) {
        var sf = HibernateUtil.getSessionFactory();

        Long groupId;

        // 1) SEED DATA
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            Group g1 = new Group("CS-21");
            g1.addStudent(new Student("Ivan"));
            g1.addStudent(new Student("Olia"));

            Group g2 = new Group("CS-22");
            g2.addStudent(new Student("Taras"));
            g2.addStudent(new Student("Dmytro"));

            session.persist(g1);
            session.persist(g2);

            tx.commit();
            groupId = g1.getId();
        }

        // 2) DEMO: N+1
        try (Session session = sf.openSession()) {
            System.out.println("\n=== N+1 demo ===");
            // 1st query
            List<Group> groups = session.createQuery("select g from Group g", Group.class).getResultList();

            // ось тут всі студенти вже присутні
            for (Group g : groups) { // N
                // звернення до LAZY колекції викликає ДОДАТКОВИЙ SQL для кожної групи
                System.out.println(g);
                // +1 query
//                System.out.println(g + " -> studentsCount=" + g.getStudents().size());
            }
        }
//
//        // 3) FIX: fetch join
//        try (Session session = sf.openSession()) {
//            System.out.println("\n=== Fetch join fix ===");
//            List<Group> groups = session.createQuery(
//                    "select distinct g from Group g left join fetch g.students",
//                    Group.class
//            ).getResultList();
//
//            for (Group g : groups) {
//                // тепер не буде додаткових SELECT, бо students вже завантажені JOIN-ом
//                System.out.println(g + " -> studentsCount=" + g.getStudents().size());
//            }
//        }
//
//        // 4) DEMO: LazyInitializationException (спеціально ламаємо)
//        Group detachedGroup;
//        try (Session session = sf.openSession()) {
//            System.out.println("\n=== LazyInitializationException demo ===");
//            detachedGroup = session.get(Group.class, groupId);
//
//            // Не торкаємось students тут (лишимо LAZY неініціалізованим)
//            System.out.println("Loaded group inside session: " + detachedGroup);
//        } // <- session закрилась, detachedGroup тепер detached
//
//        // Тепер пробуємо звернутись до LAZY колекції ПІСЛЯ закриття session
//        try {
//            System.out.println("Now accessing students after session closed...");
//            System.out.println(detachedGroup.getStudents().size()); // тут має впасти
//        } catch (Exception e) {
//            System.out.println("Expected error: " + e.getClass().getName());
//            System.out.println("Message: " + e.getMessage());
//        }
////
//        // 5) FIX: 2 правильні способи
//        // 5.1) Fix #1: fetch join (отримати group разом зі students)
//        try (Session session = sf.openSession()) {
//            System.out.println("\n=== Fix #1: fetch join single group ===");
//
//            Group g = session.createQuery(
//                            "select g from Group g left join fetch g.students where g.id = :id",
//                            Group.class
//                    ).setParameter("id", groupId)
//                    .getSingleResult();
//
//            // можна закривати сесію, бо students вже завантажені
//            System.out.println("studentsCount=" + g.getStudents().size());
//        }
//
//        // 5.2) Fix #2: explicit initialization (Hibernate.initialize)
//        try (Session session = sf.openSession()) {
//            System.out.println("\n=== Fix #2: Hibernate.initialize ===");
//
//            Group g = session.get(Group.class, groupId);
//            Hibernate.initialize(g.getStudents()); // примусово завантажили колекцію поки сесія відкрита
//            // після цього students будуть доступні і поза сесією
//            System.out.println("studentsCount=" + g.getStudents().size());
//        }

        sf.close();
    }
}