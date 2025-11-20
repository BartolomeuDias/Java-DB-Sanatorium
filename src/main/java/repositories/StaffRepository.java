package repositories;

import java.util.List;

import entities.Staff;

public interface StaffRepository extends Repository<Staff> {
    void save(Staff staff);
    Staff findById(Integer id);
    List<Staff> findAll();
    void update(Staff staff);
    void deleteById(Integer id);
    
    Staff findByPhone(String phone);
    
    List<Staff> findPaginated(int offset, int limit);
    int countAll();
}
