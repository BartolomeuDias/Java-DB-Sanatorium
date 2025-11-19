package services;

import java.util.List;

import page_utils.PaginationResult;
import entities.RoomProcedure;
import repositories.ProcedureScheduleRepository;
import repositories.RoomProcedureRepository;
import validation.RoomProcedureValidator;

public class RoomProcedureService {
	private final RoomProcedureRepository roomProcedureRepository;
    private final ProcedureScheduleRepository scheduleRepository;

    public RoomProcedureService(RoomProcedureRepository roomProcedureRepository, ProcedureScheduleRepository scheduleRepository) {
        this.roomProcedureRepository = roomProcedureRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public void addRoom(String roomNumber, int capacity) {
        String error = RoomProcedureValidator.validate(roomNumber, capacity);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: " + error);
        }

        if (roomProcedureRepository.findAll().stream().anyMatch(r -> roomNumber.equals(r.getRoomNumber()))) {
            throw new IllegalArgumentException("Комната с таким номером уже существует.");
        }

        RoomProcedure room = new RoomProcedure();
        room.setRoomNumber(roomNumber);
        room.setCapacity(capacity);
        roomProcedureRepository.save(room);
    }

    public void updateRoom(int id, String roomNumber, Integer capacity) {
        RoomProcedure room = roomProcedureRepository.findById(id);
        if (room == null) throw new IllegalArgumentException("Комната не найдена.");

        String newRoomNumber = roomNumber != null && !roomNumber.isBlank() ? roomNumber : room.getRoomNumber();
        int newCapacity = capacity != null ? capacity : room.getCapacity();

        String error = RoomProcedureValidator.validate(newRoomNumber, newCapacity);
        if (!error.isEmpty()) throw new IllegalArgumentException("Ошибка: " + error);

        if (roomProcedureRepository.findAll().stream()
                .anyMatch(r -> newRoomNumber.equals(r.getRoomNumber()) && !r.getRoomId().equals(id))) {
            throw new IllegalArgumentException("Комната с таким номером уже существует.");
        }

        room.setRoomNumber(newRoomNumber);
        room.setCapacity(newCapacity);
        roomProcedureRepository.update(room);
    }

    public RoomProcedure findById(int id) {
        return roomProcedureRepository.findById(id);
    }

    public List<RoomProcedure> findAll() {
        return roomProcedureRepository.findAll();
    }

    public void deleteById(int id) {
        RoomProcedure room = roomProcedureRepository.findById(id);
        if (room == null) {
            throw new IllegalArgumentException("Комната не найдена.");
        }

        boolean isUsed = scheduleRepository.findAll().stream()
                .anyMatch(s -> s.getRoom() != null && s.getRoom().getRoomId().equals(id));

        if (isUsed) {
            throw new IllegalStateException("Нельзя удалить комнату: в ней запланированы процедуры.");
        }

        roomProcedureRepository.deleteById(id);
    }
    
    public PaginationResult<RoomProcedure> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<RoomProcedure> procedureRooms = roomProcedureRepository.findPaginated(offset, size);
        int total = roomProcedureRepository.countAll();
        return new PaginationResult<>(procedureRooms, total, page, size);
    }
}
