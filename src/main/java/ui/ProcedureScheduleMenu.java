package ui;

import java.time.LocalDateTime;
import java.util.List;

import services.ProcedureScheduleService;

public class ProcedureScheduleMenu {
	private final ProcedureScheduleService scheduleService;

    public ProcedureScheduleMenu(ProcedureScheduleService scheduleService) {
        this.scheduleService = scheduleService;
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
        System.out.println("\n=== Расписание процедур ===");
        System.out.println("1. Все записи");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = scheduleService.findAll();
        printListOrEmpty(list, "Нет записей в расписании.");
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(scheduleService.findById(id));
    }

    private void add() {
        int procId = InputUtils.readInt("ID процедуры: ", 1, Integer.MAX_VALUE);
        int roomId = InputUtils.readInt("ID комнаты: ", 1, Integer.MAX_VALUE);
        int staffId = InputUtils.readInt("ID сотрудника: ", 1, Integer.MAX_VALUE);
        int bookingId = InputUtils.readInt("ID бронирования: ", 1, Integer.MAX_VALUE);
        LocalDateTime dt = InputUtils.readLocalDateTime("Дата и время (yyyy-MM-dd HH:mm:ss): ");

        scheduleService.addSchedule(procId, roomId, staffId, bookingId, dt);
        System.out.println("Запись добавлена.");
    }

    private void update() {
        int id = InputUtils.readInt("ID записи: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String procIdStr = InputUtils.readString("Новый ID процедуры (Enter = оставить): ");
        String roomIdStr = InputUtils.readString("Новый ID комнаты (Enter = оставить): ");
        String staffIdStr = InputUtils.readString("Новый ID сотрудника (Enter = оставить): ");
        String bookingIdStr = InputUtils.readString("Новый ID бронирования (Enter = оставить): ");
        LocalDateTime dt = InputUtils.readLocalDateTime("Новое время (Enter = оставить): ");

        Integer procId = procIdStr.isEmpty() ? null : Integer.parseInt(procIdStr);
        Integer roomId = roomIdStr.isEmpty() ? null : Integer.parseInt(roomIdStr);
        Integer staffId = staffIdStr.isEmpty() ? null : Integer.parseInt(staffIdStr);
        Integer bookingId = bookingIdStr.isEmpty() ? null : Integer.parseInt(bookingIdStr);

        scheduleService.updateSchedule(id, procId, roomId, staffId, bookingId, dt);
        System.out.println("Запись обновлена.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        scheduleService.deleteById(id);
        System.out.println("Запись удалена.");
    }

    private void printListOrEmpty(List<?> list, String msg) {
        if (list.isEmpty()) System.out.println(msg);
        else list.forEach(System.out::println);
    }
}
