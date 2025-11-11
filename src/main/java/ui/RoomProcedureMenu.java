package ui;

import java.util.List;

import services.RoomProcedureService;

public class RoomProcedureMenu {
	private final RoomProcedureService roomService;

    public RoomProcedureMenu(RoomProcedureService roomService) {
        this.roomService = roomService;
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
        System.out.println("\n=== Комнаты для процедур ===");
        System.out.println("1. Все комнаты");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = roomService.findAll();
        printListOrEmpty(list, "Нет комнат.");
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(roomService.findById(id));
    }

    private void add() {
        String number = InputUtils.readString("Номер комнаты: ");
        int capacity = InputUtils.readInt("Вместимость: ", 1, Integer.MAX_VALUE);
        roomService.addRoom(number, capacity);
        System.out.println("Комната добавлена.");
    }

    private void update() {
        int id = InputUtils.readInt("ID комнаты: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String number = InputUtils.readString("Новый номер (Enter = оставить): ");
        String capacityStr = InputUtils.readString("Новая вместимость (Enter = оставить): ");

        Integer capacity = capacityStr.isEmpty() ? null : Integer.parseInt(capacityStr);
        roomService.updateRoom(id, number.isEmpty() ? null : number, capacity);
        System.out.println("Комната обновлена.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        roomService.deleteById(id);
        System.out.println("Комната удалена.");
    }

    private void printListOrEmpty(List<?> list, String msg) {
        if (list.isEmpty()) System.out.println(msg);
        else list.forEach(System.out::println);
    }
}
