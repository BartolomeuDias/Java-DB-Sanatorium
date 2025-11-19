package services;

import java.math.BigDecimal;
import java.util.List;

import page_utils.PaginationResult;
import entities.ProcedureEntity;
import repositories.ProcedureRepository;
import repositories.ProcedureScheduleRepository;
import validation.ProcedureValidator;

public class ProcedureService {
	private final ProcedureRepository procedureRepository;
    private final ProcedureScheduleRepository scheduleRepository;

    public ProcedureService(ProcedureRepository procedureRepository, ProcedureScheduleRepository scheduleRepository) {
        this.procedureRepository = procedureRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public void addProcedure(String name, int duration, BigDecimal price) {
        String error = ProcedureValidator.validate(name, duration, price);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: " + error);
        }

        ProcedureEntity procedure = new ProcedureEntity();
        procedure.setName(name);
        procedure.setDuration(duration);
        procedure.setPrice(price);
        procedureRepository.save(procedure);
    }

    public void updateProcedure(int id, String name, Integer duration, BigDecimal price) {
        ProcedureEntity procedure = procedureRepository.findById(id);
        if (procedure == null) throw new IllegalArgumentException("Процедура не найдена.");

        String newName = name != null && !name.isBlank() ? name : procedure.getName();
        int newDuration = duration != null ? duration : procedure.getDuration();
        BigDecimal newPrice = price != null ? price : procedure.getPrice();

        String error = ProcedureValidator.validate(newName, newDuration, newPrice);
        if (!error.isEmpty()) throw new IllegalArgumentException("Ошибка: " + error);

        procedure.setName(newName);
        procedure.setDuration(newDuration);
        procedure.setPrice(newPrice);
        procedureRepository.update(procedure);
    }

    public ProcedureEntity findById(int id) {
        return procedureRepository.findById(id);
    }

    public List<ProcedureEntity> findAll() {
        return procedureRepository.findAll();
    }

    public void deleteById(int id) {
        ProcedureEntity proc = procedureRepository.findById(id);
        if (proc == null) {
            throw new IllegalArgumentException("Процедура не найдена.");
        }

        boolean isScheduled = scheduleRepository.findAll().stream()
                .anyMatch(s -> s.getProcedure() != null && s.getProcedure().getProcedureId().equals(id));

        if (isScheduled) {
            throw new IllegalStateException("Нельзя удалить процедуру: она запланирована.");
        }

        procedureRepository.deleteById(id);
    }
    
    public PaginationResult<ProcedureEntity> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<ProcedureEntity> procedures = procedureRepository.findPaginated(offset, size);
        int total = procedureRepository.countAll();
        return new PaginationResult<>(procedures, total, page, size);
    }
}
