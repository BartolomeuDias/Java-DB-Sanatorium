package validation;

import java.util.ArrayList;
import java.util.List;

public final class HotelRoomValidator {
    private static final int MAX_NUMBER = 10;
    private static final int MIN_CAPACITY = 1;

    private HotelRoomValidator() {}

    public static String validate(String roomNumber, int capacity) {
        List<String> errors = new ArrayList<>();

        if (isBlank(roomNumber)) errors.add("Room number cannot be empty");
        else if (roomNumber.length() > MAX_NUMBER) errors.add("Room number cannot exceed " + MAX_NUMBER + " characters");

        if (capacity < MIN_CAPACITY) errors.add("Capacity must be at least " + MIN_CAPACITY);

        return errors.isEmpty() ? "" : String.join("; ", errors);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
