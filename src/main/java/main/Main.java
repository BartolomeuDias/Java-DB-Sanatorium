package main;

import implementations.*;
import orm.EntityManagerFactory;
import repositories.*;
import services.*;

import ui.*;

public class Main {
	
	public static void main(String[] args) {

        // === ШАГ 1: ВЫБОР РЕЖИМА ===
        System.out.println("Выберите режим работы:");
        System.out.println("1. In-Memory");
        System.out.println("2. PostgreSQL (JDBC)");
        int choice = InputUtils.readInt(">> ", 1, 2);

        if (choice == 1) {
            EntityManagerFactory.initInMemory();
            System.out.println("Запущен In-Memory режим.");
        } else {
            String url = "jdbc:postgresql://localhost/Sanatorium(java)"; // ← ИСПРАВЛЕНО
            String user = "postgres";
            String pass = "qazwsxedcasd";
            EntityManagerFactory.initJdbc(url, user, pass);
            System.out.println("Подключено к PostgreSQL.");
        }

        // === ШАГ 2: СОЗДАНИЕ РЕПОЗИТОРИЕВ (ПОСЛЕ инициализации!) ===
        ClientRepository clientRepo = new ClientRepositoryImpl();
        StaffRepository staffRepo = new StaffRepositoryImpl();
        ProcedureRepository procedureRepo = new ProcedureRepositoryImpl();
        RoomProcedureRepository roomProcRepo = new RoomProcedureRepositoryImpl();
        ProcedureScheduleRepository scheduleRepo = new ProcedureScheduleRepositoryImpl();
        HotelRoomRepository hotelRoomRepo = new HotelRoomRepositoryImpl();
        BookingRepository bookingRepo = new BookingRepositoryImpl();

        // === ШАГ 3: СЕРВИСЫ ===
        ClientService clientService = new ClientService(clientRepo, bookingRepo);
        StaffService staffService = new StaffService(staffRepo, scheduleRepo);
        ProcedureService procedureService = new ProcedureService(procedureRepo, scheduleRepo);
        RoomProcedureService roomProcService = new RoomProcedureService(roomProcRepo, scheduleRepo);
        HotelRoomService hotelRoomService = new HotelRoomService(hotelRoomRepo, bookingRepo);

        BookingService bookingService = new BookingService(
                bookingRepo, clientService, hotelRoomService, scheduleRepo
        );

        ProcedureScheduleService scheduleService = new ProcedureScheduleService(
                scheduleRepo, procedureService, roomProcService, staffService, bookingService
        );

        // === ШАГ 4: UI ===
        MainMenu mainMenu = new MainMenu(
                clientService,
                staffService,
                procedureService,
                roomProcService,
                hotelRoomService,
                bookingService,
                scheduleService
        );

        // === ШАГ 5: ЗАПУСК ===
        mainMenu.show();
    }
}
