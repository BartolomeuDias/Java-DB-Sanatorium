package services;

import java.util.List;

import page_utils.PaginationResult;
import entities.Staff;
import repositories.ProcedureScheduleRepository;
import repositories.StaffRepository;
import validation.StaffValidator;

public class StaffService {
	private final StaffRepository staffRepository;
    private final ProcedureScheduleRepository scheduleRepository;

    public StaffService(StaffRepository staffRepository, ProcedureScheduleRepository scheduleRepository) {
        this.staffRepository = staffRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public void addStaff(String fullName, String position, String phone) {
        String error = StaffValidator.validate(fullName, position, phone);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: " + error);
        }

        if (phone != null && staffRepository.findAll().stream().anyMatch(s -> phone.equals(s.getPhone()))) {
            throw new IllegalArgumentException("Сотрудник с таким телефоном уже существует.");
        }

        Staff staff = new Staff();
        staff.setFullName(fullName);
        staff.setPosition(position);
        staff.setPhone(phone);
        staffRepository.save(staff);
    }

    public void updateStaff(int id, String fullName, String position, String phone) {
        Staff staff = staffRepository.findById(id);
        if (staff == null) throw new IllegalArgumentException("Сотрудник не найден.");

        String newFullName = fullName != null && !fullName.isBlank() ? fullName : staff.getFullName();
        String newPosition = position != null && !position.isBlank() ? position : staff.getPosition();
        String newPhone = phone != null && !phone.isBlank() ? phone : staff.getPhone();

        String error = StaffValidator.validate(newFullName, newPosition, newPhone);
        if (!error.isEmpty()) throw new IllegalArgumentException("Ошибка: " + error);

        if (newPhone != null && staffRepository.findAll().stream()
                .anyMatch(s -> newPhone.equals(s.getPhone()) && !s.getStaffId().equals(id))) {
            throw new IllegalArgumentException("Сотрудник с таким телефоном уже существует.");
        }

        staff.setFullName(newFullName);
        staff.setPosition(newPosition);
        staff.setPhone(newPhone);
        staffRepository.update(staff);
    }

    public Staff findById(int id) {
        return staffRepository.findById(id);
    }

    public List<Staff> findAll() {
        return staffRepository.findAll();
    }

    public void deleteById(int id) {
        Staff staff = staffRepository.findById(id);
        if (staff == null) {
            throw new IllegalArgumentException("Сотрудник не найден.");
        }

        boolean isScheduled = scheduleRepository.findAll().stream()
                .anyMatch(s -> s.getStaff() != null && s.getStaff().getStaffId().equals(id));

        if (isScheduled) {
            throw new IllegalStateException("Нельзя удалить сотрудника: он назначен на процедуры.");
        }

        staffRepository.deleteById(id);
    }
    
    public PaginationResult<Staff> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<Staff> staff = staffRepository.findPaginated(offset, size);
        int total = staffRepository.countAll();
        return new PaginationResult<>(staff, total, page, size);
    }
}
