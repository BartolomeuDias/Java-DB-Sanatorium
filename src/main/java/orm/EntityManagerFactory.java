package orm;

public class EntityManagerFactory {
    private static EntityManager instance;

    public static void initInMemory() {
        instance = new InMemoryEntityManager();
    }

    public static void initJdbc(String url, String user, String password) {
        instance = new JdbcEntityManager(url, user, password);
    }

    public static EntityManager getInstance() {
        if (instance == null) {
            initInMemory(); 
        }
        return instance;
    }
}