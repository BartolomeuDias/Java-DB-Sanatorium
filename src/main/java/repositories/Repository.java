package repositories;

import java.util.List;

public interface Repository<T> {
    void save(T entity);
    T findById(Integer id);
    List<T> findAll();
    void update(T entity);
    void deleteById(Integer entity);
    
    List<T> findPaginated(int offset, int limit);
    int countAll();
}