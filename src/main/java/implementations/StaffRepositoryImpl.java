package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.Staff;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.StaffRepository;

public class StaffRepositoryImpl implements StaffRepository {

	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(Staff staff) {
		try {
            em.persist(staff);
        } catch (Exception e) {
            System.err.println("Error saving Staff: " + e.getMessage());
        }
	}

	@Override
	public Staff findById(Integer id) {
		return em.find(Staff.class, id);
	}

	@Override
	public List<Staff> findAll() {
		Map<Integer, Object> data = em.getDataForClass(Staff.class);
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (Staff) obj)
                .toList();
	}

	@Override
	public void update(Staff staff) {
		try {
            em.merge(staff);
        } catch (Exception e) {
            System.err.println("Error updating Staff: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		Staff staff = findById(id);
        if (staff != null) {
            try {
                em.remove(staff);
            } catch (Exception e) {
                System.err.println("Error deleting Staff: " + e.getMessage());
            }
        }
	}
	
	@Override
	public Staff findByPhone(String phone) {
	    return findAll().stream()
	            .filter(s -> phone != null && phone.equals(s.getPhone()))
	            .findFirst()
	            .orElse(null);
	}
	
	@Override
	public List<Staff> findPaginated(int offset, int limit) {
	    Map<Integer, Object> data = em.getDataForClass(Staff.class);
	    return data.values().stream()
	            .map(obj -> (Staff) obj)
	            .sorted((s1, s2) -> Integer.compare(s1.getStaffId(), s2.getStaffId()))
	            .skip(offset)
	            .limit(limit)
	            .toList();
	}

	@Override
	public int countAll() {
	    Map<Integer, Object> data = em.getDataForClass(Staff.class);
	    return data.size();
	}
}
