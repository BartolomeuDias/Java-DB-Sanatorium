package repositories;

import java.util.List;

import entities.Booking;

public interface BookingRepository extends Repository<Booking> {
    void save(Booking booking);
    Booking findById(Integer id);
    List<Booking> findAll();
    void update(Booking booking);
    void deleteById(Integer id);
    
    List<Booking> findPaginated(int offset, int limit);
    int countAll();
}
