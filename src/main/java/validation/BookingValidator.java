package validation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class BookingValidator {
    private BookingValidator() {}

    public static String validate(int clientId, int hotelRoomId, LocalDate checkIn, LocalDate checkOut) {
        List<String> errors = new ArrayList<>();

        if (clientId <= 0) errors.add("Client ID must be positive");
        if (hotelRoomId <= 0) errors.add("Hotel Room ID must be positive");
        if (checkIn == null) errors.add("Check-in date is required");
        if (checkOut == null) errors.add("Check-out date is required");
        if (checkIn != null && checkOut != null && !checkOut.isAfter(checkIn))
            errors.add("Check-out must be after check-in");

        return errors.isEmpty() ? "" : String.join("; ", errors);
    }
}
