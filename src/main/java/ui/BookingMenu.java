package ui;

import java.time.LocalDate;
import java.util.List;

import services.BookingService;

public class BookingMenu {
	private final BookingService bookingService;

    public BookingMenu(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public void show() {
        while (true) {
            printMenu();
            int choice = InputUtils.readInt("Выберите: ", 0, 5);
            if (choice == 0) break;

            try {
                switch (choice) {
                    case 1 -> listAll();
                    case 2 -> findById();
                    case 3 -> add();
                    case 4 -> update();
                    case 5 -> delete();
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Бронирования ===");
        System.out.println("1. Все бронирования");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = bookingService.findAll();
        printListOrEmpty(list, "Нет бронирований.");
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(bookingService.findById(id));
    }

    private void add() {
        int clientId = InputUtils.readInt("ID клиента: ", 1, Integer.MAX_VALUE);
        int roomId = InputUtils.readInt("ID номера: ", 1, Integer.MAX_VALUE);
        LocalDate in = InputUtils.readLocalDate("Заезд (yyyy-MM-dd): ", true);
        LocalDate out = InputUtils.readLocalDate("Выезд (yyyy-MM-dd): ", true);

        bookingService.addBooking(clientId, roomId, in, out);
        System.out.println("Бронирование создано.");
    }

    private void update() {
        int id = InputUtils.readInt("ID бронирования: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String clientIdStr = InputUtils.readString("Новый ID клиента (Enter = оставить): ");
        String roomIdStr = InputUtils.readString("Новый ID номера (Enter = оставить): ");
        LocalDate in = InputUtils.readLocalDate("Новый заезд (Enter = оставить): ", false);
        LocalDate out = InputUtils.readLocalDate("Новый выезд (Enter = оставить): ", false);

        Integer clientId = clientIdStr.isEmpty() ? null : Integer.parseInt(clientIdStr);
        Integer roomId = roomIdStr.isEmpty() ? null : Integer.parseInt(roomIdStr);

        bookingService.updateBooking(id, clientId, roomId, in, out);
        System.out.println("Бронирование обновлено.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        bookingService.deleteById(id);
        System.out.println("Бронирование удалено.");
    }

    private void printListOrEmpty(List<?> list, String msg) {
        if (list.isEmpty()) System.out.println(msg);
        else list.forEach(System.out::println);
    }
}
