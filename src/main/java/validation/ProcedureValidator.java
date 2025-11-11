package validation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ProcedureValidator {
    private static final int MAX_NAME = 128;
    private static final int MIN_DURATION = 1;
    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");

    private ProcedureValidator() {}

    public static String validate(String name, int duration, BigDecimal price) {
        List<String> errors = new ArrayList<>();

        if (isBlank(name)) errors.add("Procedure name cannot be empty");
        else if (name.length() > MAX_NAME) errors.add("Name cannot exceed " + MAX_NAME + " characters");

        if (duration < MIN_DURATION) errors.add("Duration must be at least " + MIN_DURATION + " minute");
        if (price == null || price.compareTo(MIN_PRICE) < 0) errors.add("Price must be at least " + MIN_PRICE);

        return errors.isEmpty() ? "" : String.join("; ", errors);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
