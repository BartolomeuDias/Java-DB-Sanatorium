package orm;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import annotations.Column;
import annotations.Entity;
import annotations.Id;
import annotations.ManyToOne;

public class InMemoryEntityManager implements EntityManager {
    private static InMemoryEntityManager instance = null;
    private final Map<Class<?>, Map<Integer, Object>> data = new HashMap<>();
    private final Map<Class<?>, AtomicInteger> idGenerators = new HashMap<>();

    InMemoryEntityManager() {}

    public static InMemoryEntityManager getInstance() {
        if (instance == null) {
            instance = new InMemoryEntityManager();
        }
        return instance;
    }
    
    @Override
    public void persist(Object entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        Class<?> cls = entity.getClass();
        if (!cls.isAnnotationPresent(Entity.class)) {
            throw new IllegalArgumentException("Not an entity");
        }
        try {
            Field idField = findIdField(cls);
            if (idField == null) {
                throw new IllegalArgumentException("No ID field found in entity");
            }
            idField.setAccessible(true);
            if (idField.get(entity) == null) {
                AtomicInteger currentId = idGenerators.getOrDefault(cls, new AtomicInteger(0));
                int nextId = currentId.incrementAndGet();
                idField.set(entity, nextId);
                idGenerators.put(cls, currentId);
            }
            data.computeIfAbsent(cls, k -> new HashMap<>()).put((Integer) idField.get(entity), entity);
            loadRelations(entity);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Error saving entity: " + e.getMessage(), e);
        }
    }

    @Override
    public <T> T find(Class<T> cls, Integer id) {
        if (!cls.isAnnotationPresent(Entity.class)) {
            throw new IllegalArgumentException("Not an entity");
        }
        Map<Integer, Object> entities = data.get(cls);
        if (entities != null) {
            Object entity = entities.get(id);
            if (entity != null) {
                loadRelations(entity);
                return cls.cast(entity);
            }
        }
        return null;
    }

    @Override
    public void merge(Object entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        Class<?> cls = entity.getClass();
        if (!cls.isAnnotationPresent(Entity.class)) {
            throw new IllegalArgumentException("Not an entity");
        }
        try {
            Field idField = findIdField(cls);
            if (idField == null) {
                throw new IllegalArgumentException("No ID field found in entity");
            }
            idField.setAccessible(true);
            Integer id = (Integer) idField.get(entity);
            if (id == null) {
                throw new IllegalArgumentException("Entity ID cannot be null");
            }
            data.computeIfAbsent(cls, k -> new HashMap<>()).put(id, entity);
            loadRelations(entity);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Error updating entity: " + e.getMessage(), e);
        }
    }

    @Override
    public void remove(Object entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        Class<?> cls = entity.getClass();
        if (!cls.isAnnotationPresent(Entity.class)) {
            throw new IllegalArgumentException("Not an entity");
        }
        try {
            Field idField = findIdField(cls);
            if (idField == null) {
                throw new IllegalArgumentException("No ID field found in entity");
            }
            idField.setAccessible(true);
            Integer id = (Integer) idField.get(entity);
            if (id != null) {
                Map<Integer, Object> entities = data.get(cls);
                if (entities != null) {
                    entities.remove(id);
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Error removing entity: " + e.getMessage(), e);
        }
    }
    
    @Override
    public <T> List<T> findAll(Class<T> cls) {
        Map<Integer, Object> entities = data.getOrDefault(cls, new HashMap<>());
        return entities.values().stream()
                .map(cls::cast)
                .toList();
    }

    
    private Field findIdField(Class<?> cls) {
        for (Field field : cls.getDeclaredFields()) {
            if (field.isAnnotationPresent(Id.class)) {
                return field;
            }
        }
        return null;
    }

    private void loadRelations(Object entity) {
        if (entity == null) return;
        try {
            for (Field field : entity.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(ManyToOne.class)) {
                    field.setAccessible(true);
                    Object related = field.get(entity);
                    if (related != null) {
                        Field relIdField = findIdField(related.getClass());
                        if (relIdField == null) {
                            throw new IllegalStateException("No @Id field found in related entity " + related.getClass().getName());
                        }
                        relIdField.setAccessible(true);
                        Integer relId = (Integer) relIdField.get(related);
                        if (relId != null) {
                            Object loadedRelated = find(related.getClass(), relId);
                            if (loadedRelated == null && field.getAnnotation(Column.class) != null && !field.getAnnotation(Column.class).nullable()) {
                                throw new IllegalStateException("Related entity " + related.getClass().getSimpleName() + " with ID " + relId + " not found");
                            }
                            field.set(entity, loadedRelated);
                        }
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Error loading relations: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<Integer, Object> getDataForClass(Class<?> cls) {
        return data.getOrDefault(cls, new HashMap<>());
    }

}
