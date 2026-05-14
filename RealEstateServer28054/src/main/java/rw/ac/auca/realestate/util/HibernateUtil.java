package rw.ac.auca.realestate.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static volatile SessionFactory sessionFactory;

    private HibernateUtil() {}

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null) {
                    String dbHost = System.getenv().getOrDefault("DB_HOST", "localhost");
                    String dbPort = System.getenv().getOrDefault("DB_PORT", "3306");
                    String dbName = System.getenv().getOrDefault("DB_NAME", "real_estate_valuation_db");
                    String dbUser = System.getenv().getOrDefault("DB_USER", "remvats_user");
                    String dbPass = System.getenv().getOrDefault("DB_PASS", "remvats_pass");

                    String url = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName
                               + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

                    try {
                        sessionFactory = new Configuration()
                            .configure("hibernate.cfg.xml")
                            .setProperty("hibernate.connection.url", url)
                            .setProperty("hibernate.connection.username", dbUser)
                            .setProperty("hibernate.connection.password", dbPass)
                            .buildSessionFactory();
                        System.out.println("[Hibernate] SessionFactory initialized.");
                    } catch (Exception e) {
                        System.err.println("[Hibernate] Failed to initialize: " + e.getMessage());
                        throw new RuntimeException("Hibernate init failed", e);
                    }
                }
            }
        }
        return sessionFactory;
    }

    // Use this in tests to swap in the H2 config
    public static SessionFactory buildFromConfig(String configFile) {
        return new Configuration().configure(configFile).buildSessionFactory();
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
