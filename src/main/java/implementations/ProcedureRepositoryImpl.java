package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.ProcedureEntity;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.ProcedureRepository;

public class ProcedureRepositoryImpl implements ProcedureRepository {

	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(ProcedureEntity procedure) {
		try {
            em.persist(procedure);
        } catch (Exception e) {
            System.err.println("Error saving Procedure: " + e.getMessage());
        }
	}

	@Override
	public ProcedureEntity findById(Integer id) {
		return em.find(ProcedureEntity.class, id);
	}

	@Override
	public List<ProcedureEntity> findAll() {
		Map<Integer, Object> data = em.getDataForClass(ProcedureEntity.class);
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (ProcedureEntity) obj)
                .toList();
	}

	@Override
	public void update(ProcedureEntity procedure) {
		try {
            em.merge(procedure);
        } catch (Exception e) {
            System.err.println("Error updating Procedure: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		ProcedureEntity procedure = findById(id);
        if (procedure != null) {
            try {
                em.remove(procedure);
            } catch (Exception e) {
                System.err.println("Error deleting Procedure: " + e.getMessage());
            }
        }
	}
	
	@Override
	public List<ProcedureEntity> findPaginated(int offset, int limit) {
	    Map<Integer, Object> data = em.getDataForClass(ProcedureEntity.class);
	    return data.values().stream()
	            .map(obj -> (ProcedureEntity) obj)
	            .sorted((p1, p2) -> Integer.compare(p1.getProcedureId(), p2.getProcedureId()))
	            .skip(offset)
	            .limit(limit)
	            .toList();
	}

	@Override
	public int countAll() {
	    Map<Integer, Object> data = em.getDataForClass(ProcedureEntity.class);
	    return data.size();
	}
}
