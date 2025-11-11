package ui;

import java.math.BigDecimal;
import java.util.List;

import services.ProcedureService;

public class ProcedureMenu {
	private final ProcedureService procedureService;

    public ProcedureMenu(ProcedureService procedureService) {
        this.procedureService = procedureService;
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
        System.out.println("\n=== Процедуры ===");
        System.out.println("1. Все процедуры");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = procedureService.findAll();
        printListOrEmpty(list, "Нет процедур.");
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(procedureService.findById(id));
    }

    private void add() {
        String name = InputUtils.readString("Название: ");
        int duration = InputUtils.readInt("Длительность (мин): ", 1, Integer.MAX_VALUE);
        BigDecimal price = InputUtils.readBigDecimal("Цена: ", true);

        procedureService.addProcedure(name, duration, price);
        System.out.println("Процедура добавлена.");
    }

    private void update() {
        int id = InputUtils.readInt("ID процедуры: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String name = InputUtils.readString("Новое название (Enter = оставить): ");
        String durationStr = InputUtils.readString("Новая длительность (Enter = оставить): ");
        String priceStr = InputUtils.readString("Новая цена (Enter = оставить): ");

        Integer duration = durationStr.isEmpty() ? null : Integer.parseInt(durationStr);
        BigDecimal price = priceStr.isEmpty() ? null : new BigDecimal(priceStr);

        procedureService.updateProcedure(id, name.isEmpty() ? null : name, duration, price);
        System.out.println("Процедура обновлена.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        procedureService.deleteById(id);
        System.out.println("Процедура удалена.");
    }

    private void printListOrEmpty(List<?> list, String msg) {
        if (list.isEmpty()) System.out.println(msg);
        else list.forEach(System.out::println);
    }
}
