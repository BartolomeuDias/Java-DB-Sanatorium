package repositories;

import java.util.List;

import entities.RoomProcedure;

public interface RoomProcedureRepository extends Repository<RoomProcedure> {
    void save(RoomProcedure roomProcedure);
    RoomProcedure findById(Integer id);
    List<RoomProcedure> findAll();
    void update(RoomProcedure roomProcedure);
    void deleteById(Integer id);
    
    RoomProcedure findByRoomNumber(String roomNumber);
    
    List<RoomProcedure> findPaginated(int offset, int limit);
    int countAll();
}
