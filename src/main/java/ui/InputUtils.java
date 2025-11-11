package ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputUtils {
	private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
                System.out.println("Значение должно быть от " + min + " до " + max);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static LocalDate readLocalDate(String prompt, boolean required) {
        while (true) {
            String input = readString(prompt);
            if (!required && input.isEmpty()) return null;
            if (required && input.isEmpty()) {
                System.out.println("Поле обязательно для заполнения.");
                continue;
            }
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат. Используйте: yyyy-MM-dd");
            }
        }
    }

    public static LocalDateTime readLocalDateTime(String prompt) {
        while (true) {
            String input = readString(prompt);
            if (input.isEmpty()) {
                System.out.println("Поле обязательно.");
                continue;
            }
            try {
                return LocalDateTime.parse(input, TIMESTAMP_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат. Используйте: yyyy-MM-dd HH:mm:ss");
            }
        }
    }

    public static BigDecimal readBigDecimal(String prompt, boolean required) {
        while (true) {
            String input = readString(prompt);
            if (!required && input.isEmpty()) return null;
            if (required && input.isEmpty()) {
                System.out.println("Поле обязательно.");
                continue;
            }
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Неверный формат числа.");
            }
        }
    }
    
    public static void close() { scanner.close(); }
}
