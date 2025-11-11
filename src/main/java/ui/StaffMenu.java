package ui;

import java.util.List;

import services.StaffService;

public class StaffMenu {
	private final StaffService staffService;

    public StaffMenu(StaffService staffService) {
        this.staffService = staffService;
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
        System.out.println("\n=== Сотрудники ===");
        System.out.println("1. Все сотрудники");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = staffService.findAll();
        printListOrEmpty(list, "Сотрудники отсутствуют.");
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(staffService.findById(id));
    }

    private void add() {
        String name = InputUtils.readString("Имя: ");
        String position = InputUtils.readString("Должность: ");
        String phone = InputUtils.readString("Телефон (пусто = null): ");

        staffService.addStaff(name, position, phone.isEmpty() ? null : phone);
        System.out.println("Сотрудник добавлен.");
    }

    private void update() {
        int id = InputUtils.readInt("ID сотрудника: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String name = InputUtils.readString("Новое имя (Enter = оставить): ");
        String position = InputUtils.readString("Новая должность (Enter = оставить): ");
        String phone = InputUtils.readString("Новый телефон (Enter = оставить): ");

        staffService.updateStaff(
            id,
            name.isEmpty() ? null : name,
            position.isEmpty() ? null : position,
            phone.isEmpty() ? null : phone
        );
        System.out.println("Сотрудник обновлён.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        staffService.deleteById(id);
        System.out.println("Сотрудник удалён.");
    }

    private void printListOrEmpty(List<?> list, String emptyMsg) {
        if (list.isEmpty()) {
            System.out.println(emptyMsg);
        } else {
            list.forEach(System.out::println);
        }
    }
}
