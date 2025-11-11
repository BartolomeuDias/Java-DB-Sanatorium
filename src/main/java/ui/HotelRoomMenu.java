package ui;

import java.util.List;

import services.HotelRoomService;

public class HotelRoomMenu {
	private final HotelRoomService hotelRoomService;

    public HotelRoomMenu(HotelRoomService hotelRoomService) {
        this.hotelRoomService = hotelRoomService;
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
        System.out.println("\n=== Номера отеля ===");
        System.out.println("1. Все номера");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = hotelRoomService.findAll();
        printListOrEmpty(list, "Нет номеров.");
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(hotelRoomService.findById(id));
    }

    private void add() {
        String number = InputUtils.readString("Номер комнаты: ");
        int capacity = InputUtils.readInt("Вместимость: ", 1, Integer.MAX_VALUE);
        hotelRoomService.addHotelRoom(number, capacity);
        System.out.println("Номер добавлен.");
    }

    private void update() {
        int id = InputUtils.readInt("ID номера: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String number = InputUtils.readString("Новый номер (Enter = оставить): ");
        String capacityStr = InputUtils.readString("Новая вместимость (Enter = оставить): ");

        Integer capacity = capacityStr.isEmpty() ? null : Integer.parseInt(capacityStr);
        hotelRoomService.updateHotelRoom(id, number.isEmpty() ? null : number, capacity);
        System.out.println("Номер обновлён.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        hotelRoomService.deleteById(id);
        System.out.println("Номер удалён.");
    }

    private void printListOrEmpty(List<?> list, String msg) {
        if (list.isEmpty()) System.out.println(msg);
        else list.forEach(System.out::println);
    }
}
