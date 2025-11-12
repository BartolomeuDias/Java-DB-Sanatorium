package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.RoomProcedure;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.RoomProcedureRepository;

public class RoomProcedureRepositoryImpl implements RoomProcedureRepository{

	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(RoomProcedure roomProcedure) {
		try {
            em.persist(roomProcedure);
        } catch (Exception e) {
            System.err.println("Error saving RoomProcedure: " + e.getMessage());
        }
	}

	@Override
	public RoomProcedure findById(Integer id) {
		return em.find(RoomProcedure.class, id);
	}

	@Override
	public List<RoomProcedure> findAll() {
		Map<Integer, Object> data = em.getDataForClass(RoomProcedure.class);
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (RoomProcedure) obj)
                .toList();
	}

	@Override
	public void update(RoomProcedure roomProcedure) {
		try {
            em.merge(roomProcedure);
        } catch (Exception e) {
            System.err.println("Error updating RoomProcedure: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		RoomProcedure roomProcedure = findById(id);
        if (roomProcedure != null) {
            try {
                em.remove(roomProcedure);
            } catch (Exception e) {
                System.err.println("Error deleting RoomProcedure: " + e.getMessage());
            }
        }
	}
	
	@Override
	public RoomProcedure findByRoomNumber(String roomNumber) {
	    return findAll().stream()
	            .filter(r -> roomNumber != null && roomNumber.equals(r.getRoomNumber()))
	            .findFirst()
	            .orElse(null);
	}
	
	@Override
	public List<RoomProcedure> findPaginated(int offset, int limit) {
	    Map<Integer, Object> data = em.getDataForClass(RoomProcedure.class);
	    return data.values().stream()
	            .map(obj -> (RoomProcedure) obj)
	            .sorted((r1, r2) -> Integer.compare(r1.getRoomId(), r2.getRoomId()))
	            .skip(offset)
	            .limit(limit)
	            .toList();
	}

	@Override
	public int countAll() {
	    Map<Integer, Object> data = em.getDataForClass(RoomProcedure.class);
	    return data.size();
	}
}
