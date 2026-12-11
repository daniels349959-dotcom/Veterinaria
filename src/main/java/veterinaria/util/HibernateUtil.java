package veterinaria.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateUtil {
    private static final SessionFactory FABRICA = new Configuration()
            .configure()
            .setProperty("hibernate.connection.url", JdbcUtil.URL)
            .setProperty("hibernate.connection.username", JdbcUtil.USUARIO)
            .setProperty("hibernate.connection.password", JdbcUtil.PASSWORD)
            .buildSessionFactory();

    private HibernateUtil() {
    }

    public static SessionFactory obtenerSessionFactory() {
        return FABRICA;
    }
}
