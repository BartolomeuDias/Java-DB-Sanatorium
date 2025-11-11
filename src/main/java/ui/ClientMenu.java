package ui;

import java.time.LocalDate;
import java.util.List;

import services.ClientService;

public class ClientMenu {
	private final ClientService clientService;

    public ClientMenu(ClientService clientService) {
        this.clientService = clientService;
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
        System.out.println("\n=== Клиенты ===");
        System.out.println("1. Все клиенты");
        System.out.println("2. Найти по ID");
        System.out.println("3. Добавить");
        System.out.println("4. Обновить");
        System.out.println("5. Удалить");
        System.out.println("0. Назад");
    }

    private void listAll() {
        List<?> list = clientService.findAll();
        if (list.isEmpty()) {
            System.out.println("Нет клиентов.");
        } else {
            list.forEach(System.out::println);
        }
    }

    private void findById() {
        int id = InputUtils.readInt("ID: ", 1, Integer.MAX_VALUE);
        System.out.println(clientService.findById(id));
    }

    private void add() {
        String name = InputUtils.readString("Имя: ");
        LocalDate birth = InputUtils.readLocalDate("Дата рождения (yyyy-MM-dd, пусто = null): ", false);
        String phone = InputUtils.readString("Телефон: ");
        String email = InputUtils.readString("Email (пусто = null): ");

        clientService.addClient(name, birth, phone, email.isEmpty() ? null : email);
        System.out.println("Клиент добавлен.");
    }

    private void update() {
        int id = InputUtils.readInt("ID клиента: ", 1, Integer.MAX_VALUE);
        System.out.println("Оставьте поле пустым, чтобы не менять.");

        String name = InputUtils.readString("Новое имя (Enter = оставить): ");
        LocalDate birth = InputUtils.readLocalDate("Новая дата рождения (Enter = оставить): ", false);
        String phone = InputUtils.readString("Новый телефон (Enter = оставить): ");
        String email = InputUtils.readString("Новый email (Enter = оставить): ");

        clientService.updateClient(
            id,
            name.isEmpty() ? null : name,
            birth,
            phone.isEmpty() ? null : phone,
            email.isEmpty() ? null : email
        );
        System.out.println("Клиент обновлён.");
    }

    private void delete() {
        int id = InputUtils.readInt("ID для удаления: ", 1, Integer.MAX_VALUE);
        clientService.deleteById(id);
        System.out.println("Клиент удалён.");
    }
}
