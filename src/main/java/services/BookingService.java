package services;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import page_utils.PaginationResult;
import entities.Booking;
import entities.Client;
import entities.HotelRoom;
import repositories.BookingRepository;
import repositories.ProcedureScheduleRepository;
import validation.BookingValidator;

public class BookingService {
	private final BookingRepository bookingRepository;
    private final ClientService clientService;
    private final HotelRoomService hotelRoomService;
    private final ProcedureScheduleRepository scheduleRepository;

    public BookingService(BookingRepository bookingRepository,
                          ClientService clientService,
                          HotelRoomService hotelRoomService,
                          ProcedureScheduleRepository scheduleRepository) {
        this.bookingRepository = bookingRepository;
        this.clientService = clientService;
        this.hotelRoomService = hotelRoomService;
        this.scheduleRepository = scheduleRepository;
    }

    public void addBooking(int clientId, int hotelRoomId, LocalDate dateIn, LocalDate dateOut) {
        String error = BookingValidator.validate(clientId, hotelRoomId, dateIn, dateOut);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: " + error);
        }

        Client client = clientService.findById(clientId);
        HotelRoom room = hotelRoomService.findById(hotelRoomId);
        if (client == null || room == null) {
            throw new IllegalArgumentException("Клиент или номер не найден.");
        }

        if (isRoomBookedInPeriod(room, dateIn, dateOut, null)) {
            throw new IllegalArgumentException("Номер уже забронирован в указанный период.");
        }

        Booking booking = new Booking();
        booking.setClient(client);
        booking.setHotelRoom(room);
        booking.setDateIn(Date.valueOf(dateIn));
        booking.setDateOut(Date.valueOf(dateOut));
        bookingRepository.save(booking);
    }

    public void updateBooking(int id, Integer clientId, Integer hotelRoomId, LocalDate dateIn, LocalDate dateOut) {
        Booking booking = bookingRepository.findById(id);
        if (booking == null) throw new IllegalArgumentException("Бронирование не найдено.");

        int newClientId = clientId != null ? clientId : booking.getClient().getClientId();
        int newRoomId = hotelRoomId != null ? hotelRoomId : booking.getHotelRoom().getHotelRoomId();
        LocalDate newDateIn = dateIn != null ? dateIn : ((Date) booking.getDateIn()).toLocalDate();
        LocalDate newDateOut = dateOut != null ? dateOut : ((Date) booking.getDateOut()).toLocalDate();

        String error = BookingValidator.validate(newClientId, newRoomId, newDateIn, newDateOut);
        if (!error.isEmpty()) throw new IllegalArgumentException("Ошибка: " + error);

        Client client = clientService.findById(newClientId);
        HotelRoom room = hotelRoomService.findById(newRoomId);
        if (client == null || room == null) throw new IllegalArgumentException("Клиент или номер не найден.");

        if (isRoomBookedInPeriod(room, newDateIn, newDateOut, id)) {
            throw new IllegalArgumentException("Номер уже забронирован в указанный период.");
        }

        booking.setClient(client);
        booking.setHotelRoom(room);
        booking.setDateIn(Date.valueOf(newDateIn));
        booking.setDateOut(Date.valueOf(newDateOut));
        bookingRepository.update(booking);
    }

    private boolean isRoomBookedInPeriod(HotelRoom room, LocalDate in, LocalDate out, Integer excludeId) {
        return bookingRepository.findAll().stream()
                .filter(b -> excludeId == null || !b.getBookingId().equals(excludeId))
                .anyMatch(b -> b.getHotelRoom().getHotelRoomId().equals(room.getHotelRoomId())
                        && !((Date) b.getDateOut()).toLocalDate().isBefore(in)
                        && !((Date) b.getDateIn()).toLocalDate().isAfter(out));
    }

    public Booking findById(int id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public List<Booking> findByClientId(int clientId) {
        return bookingRepository.findAll().stream()
                .filter(b -> b.getClient() != null && b.getClient().getClientId().equals(clientId))
                .toList();
    }

    public void deleteById(int id) {
        Booking booking = bookingRepository.findById(id);
        if (booking == null) {
            throw new IllegalArgumentException("Бронирование не найдено.");
        }

        boolean hasSchedules = scheduleRepository.findAll().stream()
                .anyMatch(s -> s.getBooking() != null && s.getBooking().getBookingId().equals(id));

        if (hasSchedules) {
            throw new IllegalStateException("Нельзя удалить бронирование: к нему привязаны процедуры.");
        }

        bookingRepository.deleteById(id);
    }
    
    public PaginationResult<Booking> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<Booking> bookings = bookingRepository.findPaginated(offset, size);
        int total = bookingRepository.countAll();
        return new PaginationResult<>(bookings, total, page, size);
    }
}
