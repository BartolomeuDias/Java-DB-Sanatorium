package services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import page_utils.PaginationResult;
import entities.*;
import repositories.*;
import validation.ProcedureScheduleValidator;

public class ProcedureScheduleService {
	private final ProcedureScheduleRepository scheduleRepository;
    private final ProcedureService procedureService;
    private final RoomProcedureService roomProcedureService;
    private final StaffService staffService;
    private final BookingService bookingService;

    public ProcedureScheduleService(ProcedureScheduleRepository scheduleRepository,
                                    ProcedureService procedureService,
                                    RoomProcedureService roomProcedureService,
                                    StaffService staffService,
                                    BookingService bookingService) {
        this.scheduleRepository = scheduleRepository;
        this.procedureService = procedureService;
        this.roomProcedureService = roomProcedureService;
        this.staffService = staffService;
        this.bookingService = bookingService;
    }

    public void addSchedule(int procedureId, int roomId, int staffId, int bookingId, LocalDateTime dateTime) {
        String error = ProcedureScheduleValidator.validate(procedureId, roomId, staffId, bookingId, dateTime);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: " + error);
        }

        ProcedureEntity proc = procedureService.findById(procedureId);
        RoomProcedure room = roomProcedureService.findById(roomId);
        Staff staff = staffService.findById(staffId);
        Booking booking = bookingService.findById(bookingId);

        if (proc == null || room == null || staff == null || booking == null) {
            throw new IllegalArgumentException("Один из объектов не найден.");
        }

        ProcedureSchedule schedule = new ProcedureSchedule();
        schedule.setProcedure(proc);
        schedule.setRoom(room);
        schedule.setStaff(staff);
        schedule.setBooking(booking);
        schedule.setDateTime(Timestamp.valueOf(dateTime));
        scheduleRepository.save(schedule);
    }

    public void updateSchedule(int id, Integer procedureId, Integer roomId, Integer staffId, Integer bookingId, LocalDateTime dateTime) {
        ProcedureSchedule schedule = scheduleRepository.findById(id);
        if (schedule == null) throw new IllegalArgumentException("Расписание не найдено.");

        int newProcId = procedureId != null ? procedureId : schedule.getProcedure().getProcedureId();
        int newRoomId = roomId != null ? roomId : schedule.getRoom().getRoomId();
        int newStaffId = staffId != null ? staffId : schedule.getStaff().getStaffId();
        int newBookingId = bookingId != null ? bookingId : schedule.getBooking().getBookingId();
        LocalDateTime newDateTime = dateTime != null ? dateTime : ((Timestamp) schedule.getDateTime()).toLocalDateTime();

        String error = ProcedureScheduleValidator.validate(newProcId, newRoomId, newStaffId, newBookingId, newDateTime);
        if (!error.isEmpty()) throw new IllegalArgumentException("Ошибка: " + error);

        ProcedureEntity proc = procedureService.findById(newProcId);
        RoomProcedure room = roomProcedureService.findById(newRoomId);
        Staff staff = staffService.findById(newStaffId);
        Booking booking = bookingService.findById(newBookingId);

        if (proc == null || room == null || staff == null || booking == null) {
            throw new IllegalArgumentException("Один из объектов не найден.");
        }

        schedule.setProcedure(proc);
        schedule.setRoom(room);
        schedule.setStaff(staff);
        schedule.setBooking(booking);
        schedule.setDateTime(Timestamp.valueOf(newDateTime));
        scheduleRepository.update(schedule);
    }

    public ProcedureSchedule findById(int id) {
        return scheduleRepository.findById(id);
    }

    public List<ProcedureSchedule> findAll() {
        return scheduleRepository.findAll();
    }

    public List<ProcedureSchedule> findByClientId(int clientId) {
        return scheduleRepository.findAll().stream()
                .filter(s -> s.getBooking() != null
                        && s.getBooking().getClient() != null
                        && s.getBooking().getClient().getClientId().equals(clientId))
                .toList();
    }

    public List<ProcedureSchedule> findByStaffId(int staffId) {
        return scheduleRepository.findAll().stream()
                .filter(s -> s.getStaff() != null && s.getStaff().getStaffId().equals(staffId))
                .toList();
    }

    public List<ProcedureSchedule> findByRoomId(int roomId) {
        return scheduleRepository.findAll().stream()
                .filter(s -> s.getRoom() != null && s.getRoom().getRoomId().equals(roomId))
                .toList();
    }

    public List<ProcedureSchedule> findByProcedureId(int procedureId) {
        return scheduleRepository.findAll().stream()
                .filter(s -> s.getProcedure() != null && s.getProcedure().getProcedureId().equals(procedureId))
                .toList();
    }

    public void deleteById(int id) {
        scheduleRepository.deleteById(id);
    }
    
    public PaginationResult<ProcedureSchedule> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<ProcedureSchedule> schedules = scheduleRepository.findPaginated(offset, size);
        int total = scheduleRepository.countAll();
        return new PaginationResult<>(schedules, total, page, size);
    }
}
