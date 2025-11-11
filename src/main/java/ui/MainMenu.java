package ui;

import java.util.List;

import services.*;

public class MainMenu {
	private final ClientMenu clientMenu;
    private final StaffMenu staffMenu;
    private final ProcedureMenu procedureMenu;
    private final RoomProcedureMenu roomProcedureMenu;
    private final HotelRoomMenu hotelRoomMenu;
    private final BookingMenu bookingMenu;
    private final ProcedureScheduleMenu scheduleMenu;

    private final ClientService clientService;
    private final BookingService bookingService;
    private final ProcedureScheduleService scheduleService;

    public MainMenu(
            ClientService clientService,
            StaffService staffService,
            ProcedureService procedureService,
            RoomProcedureService roomProcedureService,
            HotelRoomService hotelRoomService,
            BookingService bookingService,
            ProcedureScheduleService scheduleService
    ) {
        this.clientService = clientService;
        this.bookingService = bookingService;
        this.scheduleService = scheduleService;

        this.clientMenu = new ClientMenu(clientService);
        this.staffMenu = new StaffMenu(staffService);
        this.procedureMenu = new ProcedureMenu(procedureService);
        this.roomProcedureMenu = new RoomProcedureMenu(roomProcedureService);
        this.hotelRoomMenu = new HotelRoomMenu(hotelRoomService);
        this.bookingMenu = new BookingMenu(bookingService);
        this.scheduleMenu = new ProcedureScheduleMenu(scheduleService);
    }

    public void show() {
        while (true) {
            printMainMenu();
            int choice = InputUtils.readInt("Выберите опцию: ", 0, 12);
            if (choice == 0) break;

            try {
                switch (choice) {
                    case 1 -> clientMenu.show();
                    case 2 -> staffMenu.show();
                    case 3 -> procedureMenu.show();
                    case 4 -> roomProcedureMenu.show();
                    case 5 -> scheduleMenu.show();
                    case 6 -> hotelRoomMenu.show();
                    case 7 -> bookingMenu.show();
                    case 8 -> showClientBookings();
                    case 9 -> showClientProcedureSchedules();
                    case 10 -> showStaffProcedureSchedules();
                    case 11 -> showRoomProcedureSchedules();
                    case 12 -> showProcedureTypeSchedules();
                }
            } catch (Exception e) {
                System.out.println("Неожиданная ошибка: " + e.getMessage());
            }
        }
        System.out.println("Программа завершена.");
    }

    private void printMainMenu() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("           ГЛАВНОЕ МЕНЮ");
        System.out.println("=".repeat(40));
        System.out.println("1. Клиенты");
        System.out.println("2. Сотрудники");
        System.out.println("3. Процедуры");
        System.out.println("4. Комнаты для процедур");
        System.out.println("5. Расписание процедур");
        System.out.println("6. Номера отеля");
        System.out.println("7. Бронирования");
        System.out.println("8. Показать бронирования клиента");
        System.out.println("9. Показать процедуры клиента");
        System.out.println("10. Показать процедуры сотрудника");
        System.out.println("11. Показать процедуры в комнате");
        System.out.println("12. Показать расписание по типу процедуры");
        System.out.println("0. Выход");
        System.out.println("=".repeat(40));
    }

    private void showClientBookings() {
        int clientId = InputUtils.readInt("Введите ID клиента: ", 1, Integer.MAX_VALUE);
        var client = clientService.findById(clientId);
        if (client == null) {
            System.out.println("Клиент не найден.");
            return;
        }
        List<?> bookings = bookingService.findByClientId(clientId);
        printListOrEmpty(bookings, "Бронирования клиента: " + client.getFullName());
    }

    private void showClientProcedureSchedules() {
        int clientId = InputUtils.readInt("Введите ID клиента: ", 1, Integer.MAX_VALUE);
        var client = clientService.findById(clientId);
        if (client == null) {
            System.out.println("Клиент не найден.");
            return;
        }
        List<?> schedules = scheduleService.findByClientId(clientId);
        printListOrEmpty(schedules, "Процедуры клиента: " + client.getFullName());
    }

    private void showStaffProcedureSchedules() {
        int staffId = InputUtils.readInt("Введите ID сотрудника: ", 1, Integer.MAX_VALUE);
//        var staff = new StaffService(null).findById(staffId); 
        List<?> schedules = scheduleService.findByStaffId(staffId);
//        String name = schedules.isEmpty() ? "Сотрудник" : schedules.get(0).toString().split("Name=")[1].split(",")[0];
        printListOrEmpty(schedules, "Процедуры сотрудника ID=" + staffId);
    }

    private void showRoomProcedureSchedules() {
        int roomId = InputUtils.readInt("Введите ID комнаты: ", 1, Integer.MAX_VALUE);
        List<?> schedules = scheduleService.findByRoomId(roomId);
//        String roomNumber = schedules.isEmpty() ? "Комната" : schedules.get(0).toString().split("Number=")[1].split(",")[0];
        printListOrEmpty(schedules, "Процедуры в комнате ID=" + roomId);
    }

    private void showProcedureTypeSchedules() {
        int procId = InputUtils.readInt("Введите ID процедуры: ", 1, Integer.MAX_VALUE);
        List<?> schedules = scheduleService.findByProcedureId(procId);
//        String procName = schedules.isEmpty() ? "Процедура" : schedules.get(0).toString().split("Name=")[1].split(",")[0];
        printListOrEmpty(schedules, "Расписание процедуры ID=" + procId);
    }

    private void printListOrEmpty(List<?> list, String title) {
        System.out.println("\n" + title + ":");
        if (list.isEmpty()) {
            System.out.println("  → Нет записей.");
        } else {
            list.forEach(obj -> System.out.println("  • " + obj));
        }
    }
}
