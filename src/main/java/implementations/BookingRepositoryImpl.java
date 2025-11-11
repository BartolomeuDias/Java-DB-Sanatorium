package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.Booking;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.BookingRepository;

public class BookingRepositoryImpl implements BookingRepository {

	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(Booking booking) {
		try {
            em.persist(booking);
        } catch (Exception e) {
            System.err.println("Error saving Booking: " + e.getMessage());
        }
	}

	@Override
	public Booking findById(Integer id) {
		return em.find(Booking.class, id);
	}

	@Override
	public List<Booking> findAll() {
		Map<Integer, Object> data = em.getDataForClass(Booking.class);
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (Booking) obj)
                .toList();
	}

	@Override
	public void update(Booking booking) {
		try {
            em.merge(booking);
        } catch (Exception e) {
            System.err.println("Error updating Booking: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		Booking booking = findById(id);
        if (booking != null) {
            try {
                em.remove(booking);
            } catch (Exception e) {
                System.err.println("Error deleting Booking: " + e.getMessage());
            }
        }
	}
}
