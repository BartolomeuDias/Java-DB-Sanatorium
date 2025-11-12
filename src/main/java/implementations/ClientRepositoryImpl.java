package implementations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entities.Client;
import orm.EntityManager;
import orm.EntityManagerFactory;
import repositories.ClientRepository;

public class ClientRepositoryImpl implements ClientRepository {
	
	private final EntityManager em = EntityManagerFactory.getInstance();
	
	@Override
	public void save(Client client) {
		try {
			em.persist(client);
		}
		catch (Exception e) {
			System.err.println("Error saving Client: " + e.getMessage());
		}
	}

	@Override
	public Client findById(Integer id) {
		return em.find(Client.class, id);
	}

	@Override
	public List<Client> findAll() {
		Map<Integer, Object> data = em.getDataForClass(Client.class); 
        return new ArrayList<>(data.values()).stream()
                .map(obj -> (Client) obj)
                .toList();
	}

	@Override
	public void update(Client client) {
		try {
            em.merge(client);
        } catch (Exception e) {
            System.err.println("Error updating Client: " + e.getMessage());
        }
	}

	@Override
	public void deleteById(Integer id) {
		Client client = findById(id);
        if (client != null) {
            try {
                em.remove(client);
            } catch (Exception e) {
                System.err.println("Error deleting Client: " + e.getMessage());
            }
        }
	}
	
	@Override
	public Client findByPhone(String phone) {
	    return findAll().stream()
	            .filter(c -> phone != null && phone.equals(c.getPhone()))
	            .findFirst()
	            .orElse(null);
	}

	@Override
	public Client findByEmail(String email) {
	    return findAll().stream()
	            .filter(c -> email != null && email.equals(c.getEmail()))
	            .findFirst()
	            .orElse(null);
	}
	
	@Override
	public List<Client> findPaginated(int offset, int limit) {
	    Map<Integer, Object> data = em.getDataForClass(Client.class);
	    return data.values().stream()
	            .map(obj -> (Client) obj)
	            .sorted((c1, c2) -> Integer.compare(c1.getClientId(), c2.getClientId()))
	            .skip(offset)
	            .limit(limit)
	            .toList();
	}

	@Override
	public int countAll() {
	    Map<Integer, Object> data = em.getDataForClass(Client.class);
	    return data.size();
	}
}
