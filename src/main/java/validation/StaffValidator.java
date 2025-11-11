package validation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class StaffValidator {
    private static final int MAX_NAME = 128;
    private static final int MAX_POSITION = 64;
    private static final int MAX_PHONE = 20;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[\\d\\s\\-+()]+$");

    private StaffValidator() {}

    public static String validate(String fullName, String position, String phone) {
        List<String> errors = new ArrayList<>();

        if (isBlank(fullName)) errors.add("Full name cannot be empty");
        else if (fullName.length() > MAX_NAME) errors.add("Full name cannot exceed " + MAX_NAME + " characters");

        if (isBlank(position)) errors.add("Position cannot be empty");
        else if (position.length() > MAX_POSITION) errors.add("Position cannot exceed " + MAX_POSITION + " characters");

        if (isBlank(phone)) errors.add("Phone cannot be empty");
        else if (phone.length() > MAX_PHONE) errors.add("Phone cannot exceed " + MAX_PHONE + " characters");
        else if (!PHONE_PATTERN.matcher(phone).matches()) errors.add("Phone format is invalid");

        return errors.isEmpty() ? "" : String.join("; ", errors);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
