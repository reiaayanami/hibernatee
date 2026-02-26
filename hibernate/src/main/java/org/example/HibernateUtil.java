package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class HibernateUtil {
    private static SessionFactory sessionFactory;

    private HibernateUtil() {}

    public static SessionFactory getSessionFactory() {
        // session factory
        // session
        // transaction

        if (sessionFactory == null) {
            Properties props = new Properties();
            try (InputStream in = HibernateUtil.class.getClassLoader()
                    .getResourceAsStream("hibernateA.properties")) {

                if (in == null) {
                    throw new IllegalStateException("Can't find hibernateA.properties in classpath");
                }
                props.load(in);

            } catch (IOException e) {
                throw new RuntimeException("Failed to load hibernateA.properties", e);
            }

            Configuration cfg = new Configuration();
            cfg.setProperties(props);           // ✅ Ось правильний спосіб
            cfg.addAnnotatedClass(Student.class);

            sessionFactory = cfg.buildSessionFactory();
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) sessionFactory.close();
    }
}