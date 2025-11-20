package repositories;

import java.util.List;

import entities.ProcedureSchedule;

public interface ProcedureScheduleRepository extends Repository<ProcedureSchedule> {
    void save(ProcedureSchedule schedule);
    ProcedureSchedule findById(Integer id);
    List<ProcedureSchedule> findAll();
    void update(ProcedureSchedule schedule);
    void deleteById(Integer id);
    
    List<ProcedureSchedule> findPaginated(int offset, int limit);
    int countAll();
}