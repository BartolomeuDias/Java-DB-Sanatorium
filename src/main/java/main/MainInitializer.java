package main;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import orm.EntityManagerFactory;

@WebListener
public class MainInitializer implements ServletContextListener {

	@Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
        	
        	Class.forName("org.postgresql.Driver");
        	
        	String url = "jdbc:postgresql://localhost:5432/Sanatorium(java)";
            String user = "postgres";
            String pass = "qazwsxedcasd";

            EntityManagerFactory.initJdbc(url, user, pass);
            System.out.println("ORM успешно инициализирован: " + url);
        } catch (Exception e) {
            // Логируем, но НЕ бросаем дальше
            System.err.println("ОШИБКА ИНИЦИАЛИЗАЦИИ ORM: " + e.getMessage());
            e.printStackTrace();
            // НЕ бросаем: throw e; — иначе контекст умрёт
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // optional
    }
}
