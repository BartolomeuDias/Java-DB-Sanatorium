package services;

import java.util.List;

import page_utils.PaginationResult;
import entities.HotelRoom;
import repositories.BookingRepository;
import repositories.HotelRoomRepository;
import validation.HotelRoomValidator;

public class HotelRoomService {
	private final HotelRoomRepository hotelRoomRepository;
    private final BookingRepository bookingRepository;

    public HotelRoomService(HotelRoomRepository hotelRoomRepository, BookingRepository bookingRepository) {
        this.hotelRoomRepository = hotelRoomRepository;
        this.bookingRepository = bookingRepository;
    }

    public void addHotelRoom(String roomNumber, int capacity) {
        String error = HotelRoomValidator.validate(roomNumber, capacity);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: " + error);
        }

        if (hotelRoomRepository.findAll().stream().anyMatch(r -> roomNumber.equals(r.getRoomNumber()))) {
            throw new IllegalArgumentException("Номер с таким номером уже существует.");
        }

        HotelRoom room = new HotelRoom();
        room.setRoomNumber(roomNumber);
        room.setCapacity(capacity);
        hotelRoomRepository.save(room);
    }

    public void updateHotelRoom(int id, String roomNumber, Integer capacity) {
        HotelRoom room = hotelRoomRepository.findById(id);
        if (room == null) throw new IllegalArgumentException("Номер не найден.");

        String newRoomNumber = roomNumber != null && !roomNumber.isBlank() ? roomNumber : room.getRoomNumber();
        int newCapacity = capacity != null ? capacity : room.getCapacity();

        String error = HotelRoomValidator.validate(newRoomNumber, newCapacity);
        if (!error.isEmpty()) throw new IllegalArgumentException("Ошибка: " + error);

        if (hotelRoomRepository.findAll().stream()
                .anyMatch(r -> newRoomNumber.equals(r.getRoomNumber()) && !r.getHotelRoomId().equals(id))) {
            throw new IllegalArgumentException("Номер с таким номером уже существует.");
        }

        room.setRoomNumber(newRoomNumber);
        room.setCapacity(newCapacity);
        hotelRoomRepository.update(room);
    }

    public HotelRoom findById(int id) {
        return hotelRoomRepository.findById(id);
    }

    public List<HotelRoom> findAll() {
        return hotelRoomRepository.findAll();
    }

    public void deleteById(int id) {
        HotelRoom room = hotelRoomRepository.findById(id);
        if (room == null) {
            throw new IllegalArgumentException("Номер не найден.");
        }

        boolean isUsed = bookingRepository.findAll().stream()
                .anyMatch(b -> b.getHotelRoom() != null && b.getHotelRoom().getHotelRoomId().equals(id));

        if (isUsed) {
            throw new IllegalStateException("Нельзя удалить номер: он используется в бронированиях.");
        }

        hotelRoomRepository.deleteById(id);
    }
    
    public PaginationResult<HotelRoom> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<HotelRoom> hotelRooms = hotelRoomRepository.findPaginated(offset, size);
        int total = hotelRoomRepository.countAll();
        return new PaginationResult<>(hotelRooms, total, page, size);
    }
}
