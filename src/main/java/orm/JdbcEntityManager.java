package orm;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;
import java.math.BigDecimal;

import annotations.*;

public class JdbcEntityManager implements EntityManager {

	private final Connection connection;
	
	public JdbcEntityManager(String url, String user, String password) {
        try {
            this.connection = DriverManager.getConnection(url, user, password);
            this.connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
    }
	
	@Override
	public void persist(Object entity) {
		Class<?> cls = entity.getClass();
        Entity entityAnn = cls.getAnnotation(Entity.class);
        String tableName = entityAnn.tableName();

        StringBuilder sql = new StringBuilder("INSERT INTO ").append(tableName).append(" (");
        StringBuilder values = new StringBuilder(" VALUES (");

        List<Object> params = new ArrayList<>();
        List<Field> fields = getAllFields(cls);

        Field idField = null;
        Integer id = null;

        for (Field field : fields) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(Id.class)) {
                idField = field;
                try {
                    id = (Integer) field.get(entity);
                } catch (Exception e) { /* ignore */ }
                continue;
            }
            if (field.isAnnotationPresent(Column.class)) {
                Column col = field.getAnnotation(Column.class);
                sql.append(col.name()).append(", ");
                values.append("?, ");
                try {
                    params.add(field.get(entity));
                } catch (Exception e) {
                    params.add(null);
                }
            }
        }

        sql.setLength(sql.length() - 2);
        values.setLength(values.length() - 2);
        sql.append(")").append(values).append(")");

        if (idField != null && id == null) {
            sql.append(" RETURNING ").append(getColumnName(idField));
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (idField != null && id == null && rs.next()) {
                id = rs.getInt(1);
                idField.set(entity, id);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error persisting entity: " + e.getMessage(), e);
        }
		
	}

	@Override
	public <T> T find(Class<T> cls, Integer id) {
	    Entity entityAnn = cls.getAnnotation(Entity.class);
	    if (entityAnn == null) throw new IllegalArgumentException("Not an @Entity");

	    String tableName = entityAnn.tableName();
	    String idColumn = getIdColumnName(cls);

	    String sql = "SELECT * FROM " + tableName + " WHERE " + idColumn + " = ?";

	    try (PreparedStatement ps = connection.prepareStatement(sql)) {
	        ps.setInt(1, id);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                T entity = cls.getDeclaredConstructor().newInstance();
	                mapResultSetToEntity(rs, entity);
	                loadRelations(entity);
	                return entity;
	            }
	        }
	    } catch (Exception e) {
	        throw new RuntimeException("Error finding entity: " + e.getMessage(), e);
	    }
	    return null;
	}

	@Override
	public void merge(Object entity) {
	    Class<?> cls = entity.getClass();
	    Entity entityAnn = cls.getAnnotation(Entity.class);
	    String tableName = entityAnn.tableName();
	    String idColumn = getIdColumnName(cls);
	    Integer id = getIdValue(entity);
	    if (id == null) throw new IllegalArgumentException("ID cannot be null for update");

	    StringBuilder sql = new StringBuilder("UPDATE ").append(tableName).append(" SET ");
	    List<Object> params = new ArrayList<>();

	    for (Field field : getAllFields(cls)) {
	        field.setAccessible(true);
	        if (field.isAnnotationPresent(Id.class) || !field.isAnnotationPresent(Column.class)) {
	            continue;
	        }
	        Column col = field.getAnnotation(Column.class);
	        sql.append(col.name()).append(" = ?, ");
	        try {
	            params.add(field.get(entity));
	        } catch (Exception e) {
	            params.add(null);
	        }
	    }
	    sql.setLength(sql.length() - 2); // remove last ", "
	    sql.append(" WHERE ").append(idColumn).append(" = ?");
	    params.add(id);

	    try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
	        for (int i = 0; i < params.size(); i++) {
	            ps.setObject(i + 1, params.get(i));
	        }
	        ps.executeUpdate();
	    } catch (SQLException e) {
	        throw new RuntimeException("Error updating entity: " + e.getMessage(), e);
	    }
	}

	@Override
	public void remove(Object entity) {
	    Integer id = getIdValue(entity);
	    if (id == null) throw new IllegalArgumentException("Cannot remove entity without ID");

	    Class<?> cls = entity.getClass();
	    Entity entityAnn = cls.getAnnotation(Entity.class);
	    String tableName = entityAnn.tableName();
	    String idColumn = getIdColumnName(cls);

	    String sql = "DELETE FROM " + tableName + " WHERE " + idColumn + " = ?";
	    try (PreparedStatement ps = connection.prepareStatement(sql)) {
	        ps.setInt(1, id);
	        ps.executeUpdate();
	    } catch (SQLException e) {
	        throw new RuntimeException("Error deleting entity: " + e.getMessage(), e);
	    }
	}

    @Override
    public <T> List<T> findAll(Class<T> cls) {
        Entity entityAnn = cls.getAnnotation(Entity.class);
        if (entityAnn == null) throw new IllegalArgumentException("Not an @Entity");

        String tableName = entityAnn.tableName();
        String sql = "SELECT * FROM " + tableName;

        List<T> result = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                T entity = cls.getDeclaredConstructor().newInstance();
                mapResultSetToEntity(rs, entity);
                loadRelations(entity);
                result.add(entity);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error finding all: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public Map<Integer, Object> getDataForClass(Class<?> cls) {
        List<?> list = findAll(cls);
        Map<Integer, Object> map = new HashMap<>();
        for (Object obj : list) {
            Integer id = getIdValue(obj);
            if (id != null) {
                map.put(id, obj);
            }
        }
        return map;
    }

    private List<Field> getAllFields(Class<?> cls) {
        List<Field> fields = new ArrayList<>();
        while (cls != null) {
            fields.addAll(Arrays.asList(cls.getDeclaredFields()));
            cls = cls.getSuperclass();
        }
        return fields;
    }

    private String getIdColumnName(Class<?> cls) {
        for (Field f : getAllFields(cls)) {
            if (f.isAnnotationPresent(Id.class)) {
                Column col = f.getAnnotation(Column.class);
                return col != null && !col.name().isEmpty() ? col.name() : f.getName();
            }
        }
        return "id";
    }

    private Integer getIdValue(Object entity) {
        for (Field f : getAllFields(entity.getClass())) {
            if (f.isAnnotationPresent(Id.class)) {
                f.setAccessible(true);
                try {
                    return (Integer) f.get(entity);
                } catch (Exception e) {
                    return null;
                }
            }
        }
        return null;
    }

    private void mapResultSetToEntity(ResultSet rs, Object entity) throws Exception {
        for (Field field : getAllFields(entity.getClass())) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(Column.class)) {
                Column col = field.getAnnotation(Column.class);
                Object value = rs.getObject(col.name());
                if (value != null) {
                    if (field.getType() == BigDecimal.class) {
                        field.set(entity, value);
                    } else if (field.getType() == java.util.Date.class) {
                        Timestamp ts = rs.getTimestamp(col.name());
                        field.set(entity, ts != null ? new java.util.Date(ts.getTime()) : null);
                    } else {
                        field.set(entity, value);
                    }
                }
            }
        }
    }

    private void loadRelations(Object entity) throws Exception {
        for (Field field : entity.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(ManyToOne.class)) {
                field.setAccessible(true);
                ManyToOne manyToOne = field.getAnnotation(ManyToOne.class);
                String fkColumn = manyToOne.columnName();

                Field fkField = null;
                for (Field f : entity.getClass().getDeclaredFields()) {
                    if (f.isAnnotationPresent(Column.class)) {
                        Column col = f.getAnnotation(Column.class);
                        if (col.name().equals(fkColumn)) {
                            fkField = f;
                            break;
                        }
                    }
                }

                if (fkField != null) {
                    fkField.setAccessible(true);
                    Integer foreignId = (Integer) fkField.get(entity);
                    if (foreignId != null) {
                        Object related = find(field.getType(), foreignId);
                        field.set(entity, related);
                    }
                }
            }
        }
    }
    
    private String getColumnName(Field field) {
        Column column = field.getAnnotation(Column.class);
        if (column != null && !column.name().isEmpty()) {
            return column.name();
        }
        return field.getName();
    }
}
