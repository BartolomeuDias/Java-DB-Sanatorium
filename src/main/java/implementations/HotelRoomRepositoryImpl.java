package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.HotelRoom;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.HotelRoomRepository;

public class HotelRoomRepositoryImpl implements HotelRoomRepository{

	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(HotelRoom hotelRoom) {
		try {
            em.persist(hotelRoom);
        } catch (Exception e) {
            System.err.println("Error saving HotelRoom: " + e.getMessage());
        }
	}

	@Override
	public HotelRoom findById(Integer id) {
		return em.find(HotelRoom.class, id);
	}

	@Override
	public List<HotelRoom> findAll() {
		Map<Integer, Object> data = em.getDataForClass(HotelRoom.class);
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (HotelRoom) obj)
                .toList();
	}

	@Override
	public void update(HotelRoom hotelRoom) {
		try {
            em.merge(hotelRoom);
        } catch (Exception e) {
            System.err.println("Error updating HotelRoom: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		HotelRoom hotelRoom = findById(id);
        if (hotelRoom != null) {
            try {
                em.remove(hotelRoom);
            } catch (Exception e) {
                System.err.println("Error deleting HotelRoom: " + e.getMessage());
            }
        }
	}
	
	@Override
	public HotelRoom findByRoomNumber(String roomNumber) {
	    return findAll().stream()
	            .filter(r -> roomNumber != null && roomNumber.equals(r.getRoomNumber()))
	            .findFirst()
	            .orElse(null);
	}
	
	@Override
	public List<HotelRoom> findPaginated(int offset, int limit) {
	    Map<Integer, Object> data = em.getDataForClass(HotelRoom.class);
	    return data.values().stream()
	            .map(obj -> (HotelRoom) obj)
	            .sorted((h1, h2) -> Integer.compare(h1.getHotelRoomId(), h2.getHotelRoomId()))
	            .skip(offset)
	            .limit(limit)
	            .toList();
	}

	@Override
	public int countAll() {
	    Map<Integer, Object> data = em.getDataForClass(HotelRoom.class);
	    return data.size();
	}
}
