package repositories;

import java.util.List;

import entities.Client;

public interface ClientRepository extends Repository<Client> {
	void save(Client client);
    Client findById(Integer id);
    List<Client> findAll(); 
    void update(Client client); 
    void deleteById(Integer id);
    
    Client findByPhone(String phone);
    Client findByEmail(String email);
    
    List<Client> findPaginated(int offset, int limit);
    int countAll();
}
