package com.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.util.Properties;

public final class HibernateUtil {
    private static SessionFactory sf;

    private HibernateUtil() {}

    public static SessionFactory getSessionFactory() {
        if (sf == null) {
            Properties props = new Properties();
            try (InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream("hibernate.properties")) {
                if (in == null) throw new IllegalStateException("hibernate.properties not found");
                props.load(in);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Configuration cfg = new Configuration();
            cfg.setProperties(props);
            cfg.addAnnotatedClass(Group.class);
            cfg.addAnnotatedClass(Student.class);

            sf = cfg.buildSessionFactory();
        }
        return sf;
    }
}