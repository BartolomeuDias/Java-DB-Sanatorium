package validation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class ClientValidator {
    private static final int MAX_NAME = 128;
    private static final int MAX_PHONE = 20;
    private static final int MAX_EMAIL = 128;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[\\d\\s\\-+()]+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private ClientValidator() {}

    public static String validate(String fullName, LocalDate birthDate, String phone, String email) {
        List<String> errors = new ArrayList<>();

        if (isBlank(fullName)) errors.add("Full name cannot be empty");
        else if (fullName.length() > MAX_NAME) errors.add("Full name cannot exceed " + MAX_NAME + " characters");

        if (isBlank(phone)) errors.add("Phone cannot be empty");
        else if (phone.length() > MAX_PHONE) errors.add("Phone cannot exceed " + MAX_PHONE + " characters");
        else if (!PHONE_PATTERN.matcher(phone).matches()) errors.add("Phone format is invalid (use digits, spaces, -, +, (), only)");

        if (email != null && !email.isBlank()) {
            if (email.length() > MAX_EMAIL) errors.add("Email cannot exceed " + MAX_EMAIL + " characters");
            else if (!EMAIL_PATTERN.matcher(email).matches()) errors.add("Email format is invalid");
        }

        if (birthDate != null) {
            LocalDate today = LocalDate.now();
            if (birthDate.isAfter(today)) errors.add("Birth date cannot be in the future");
            if (birthDate.isBefore(LocalDate.of(1900, 1, 1))) errors.add("Birth date seems too old");
        }

        return errors.isEmpty() ? "" : String.join("; ", errors);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}