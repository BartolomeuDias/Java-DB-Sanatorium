package orm;

import java.util.List;
import java.util.Map;

public interface EntityManager {
	void persist(Object entity);
    <T> T find(Class<T> cls, Integer id);
    void merge(Object entity);
    void remove(Object entity);
    <T> List<T> findAll(Class<T> cls);
    Map<Integer, Object> getDataForClass(Class<?> cls);
}
