package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.ProcedureSchedule;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.ProcedureScheduleRepository;

public class ProcedureScheduleRepositoryImpl implements ProcedureScheduleRepository {

	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(ProcedureSchedule schedule) {
		try {
            em.persist(schedule);
        } catch (Exception e) {
            System.err.println("Error saving ProcedureSchedule: " + e.getMessage());
        }
	}

	@Override
	public ProcedureSchedule findById(Integer id) {
		return em.find(ProcedureSchedule.class, id);
	}

	@Override
	public List<ProcedureSchedule> findAll() {
		Map<Integer, Object> data = em.getDataForClass(ProcedureSchedule.class);
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (ProcedureSchedule) obj)
                .toList();
	}

	@Override
	public void update(ProcedureSchedule schedule) {
		try {
            em.merge(schedule);
        } catch (Exception e) {
            System.err.println("Error updating ProcedureSchedule: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		ProcedureSchedule schedule = findById(id);
        if (schedule != null) {
            try {
                em.remove(schedule);
            } catch (Exception e) {
                System.err.println("Error deleting ProcedureSchedule: " + e.getMessage());
            }
        }
	}
	
	@Override
	public List<ProcedureSchedule> findPaginated(int offset, int limit) {
	    Map<Integer, Object> data = em.getDataForClass(ProcedureSchedule.class);
	    return data.values().stream()
	            .map(obj -> (ProcedureSchedule) obj)
	            .sorted((p1, p2) -> Integer.compare(p1.getScheduleId(), p2.getScheduleId()))
	            .skip(offset)
	            .limit(limit)
	            .toList();
	}

	@Override
	public int countAll() {
	    Map<Integer, Object> data = em.getDataForClass(ProcedureSchedule.class);
	    return data.size();
	}
}
