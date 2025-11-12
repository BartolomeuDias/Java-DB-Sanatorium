package repositories;

import java.util.List;

import entities.ProcedureEntity;

public interface ProcedureRepository extends Repository<ProcedureEntity> {
    void save(ProcedureEntity procedure);
    ProcedureEntity findById(Integer id);
    List<ProcedureEntity> findAll();
    void update(ProcedureEntity procedure);
    void deleteById(Integer id);
    
    List<ProcedureEntity> findPaginated(int offset, int limit);
    int countAll();
}
