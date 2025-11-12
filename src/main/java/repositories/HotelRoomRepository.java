package repositories;

import java.util.List;

import entities.HotelRoom;

public interface HotelRoomRepository extends Repository<HotelRoom> {
    void save(HotelRoom hotelRoom);
    HotelRoom findById(Integer id);
    List<HotelRoom> findAll();
    void update(HotelRoom hotelRoom);
    void deleteById(Integer id);
    
    HotelRoom findByRoomNumber(String roomNumber);
    
    List<HotelRoom> findPaginated(int offset, int limit);
    int countAll();
}