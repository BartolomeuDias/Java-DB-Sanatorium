package validation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ProcedureScheduleValidator {
    private ProcedureScheduleValidator() {}

    public static String validate(int procedureId, int roomId, int staffId, int bookingId, LocalDateTime dateTime) {
        List<String> errors = new ArrayList<>();

        if (procedureId <= 0) errors.add("Procedure ID must be positive");
        if (roomId <= 0) errors.add("Room ID must be positive");
        if (staffId <= 0) errors.add("Staff ID must be positive");
        if (bookingId <= 0) errors.add("Booking ID must be positive");
        if (dateTime == null) errors.add("Date and time is required");

        return errors.isEmpty() ? "" : String.join("; ", errors);
    }
}
