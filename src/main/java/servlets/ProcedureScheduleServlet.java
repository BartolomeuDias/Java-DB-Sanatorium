package servlets;

import entities.ProcedureSchedule;
import entities.Staff;
import entities.RoomProcedure;
import entities.ProcedureEntity;
import entities.Booking;
import entities.HotelRoom;
import services.ProcedureScheduleService;
import services.StaffService;
import services.RoomProcedureService;
import services.ProcedureService;
import services.BookingService;
import services.ClientService;
import services.HotelRoomService;
import implementations.*;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dto.PaginationResult;

import java.io.IOException;
import java.time.LocalDateTime;

@WebServlet("/procedure-schedule")
public class ProcedureScheduleServlet extends HttpServlet {

    private ProcedureScheduleService scheduleService;
    private StaffService staffService;
    private RoomProcedureService roomProcedureService;
    private ProcedureService procedureService;
    private BookingService bookingService;

    @Override
    public void init() throws ServletException {
        var scheduleRepo = new ProcedureScheduleRepositoryImpl();
        var staffRepo = new StaffRepositoryImpl();
        var roomProcRepo = new RoomProcedureRepositoryImpl();
        var procedureRepo = new ProcedureRepositoryImpl();
        var bookingRepo = new BookingRepositoryImpl();

        this.staffService = new StaffService(staffRepo, scheduleRepo);
        this.roomProcedureService = new RoomProcedureService(roomProcRepo, scheduleRepo);
        this.procedureService = new ProcedureService(procedureRepo, scheduleRepo);
        this.bookingService = new BookingService(bookingRepo, new ClientService(new ClientRepositoryImpl(), bookingRepo), 
                                                new HotelRoomService(new HotelRoomRepositoryImpl(), bookingRepo), scheduleRepo);
        this.scheduleService = new ProcedureScheduleService(scheduleRepo, procedureService, roomProcedureService, staffService, bookingService);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("save".equals(action)) {
            String procedureIdStr = req.getParameter("procedureId");
            String roomIdStr = req.getParameter("roomProcedureId");
            String staffIdStr = req.getParameter("staffId");
            String bookingIdStr = req.getParameter("bookingId");
            String dateTimeStr = req.getParameter("dateTime");
            String idParam = req.getParameter("id");

            ProcedureSchedule tempSched = new ProcedureSchedule();
            try {
                int procedureId = Integer.parseInt(procedureIdStr);
                int roomId = Integer.parseInt(roomIdStr);
                int staffId = Integer.parseInt(staffIdStr);
                int bookingId = Integer.parseInt(bookingIdStr);
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr);

                // Загружаем объекты для temp
                ProcedureEntity proc = procedureService.findById(procedureId);
                RoomProcedure room = roomProcedureService.findById(roomId);
                Staff staff = staffService.findById(staffId);
                Booking booking = bookingService.findById(bookingId);

                tempSched.setProcedure(proc);
                tempSched.setRoom(room);
                tempSched.setStaff(staff);
                tempSched.setBooking(booking);
                tempSched.setDateTime(java.sql.Timestamp.valueOf(dateTime));

                try {
                    if (idParam == null || idParam.isEmpty()) {
                        // === ДОБАВЛЕНИЕ ===
                        scheduleService.addSchedule(procedureId, roomId, staffId, bookingId, dateTime);
                        resp.sendRedirect("procedure-schedule");
                        return;
                    } else {
                        // === РЕДАКТИРОВАНИЕ ===
                        int id = Integer.parseInt(idParam);
                        tempSched.setScheduleId(id);
                        scheduleService.updateSchedule(id, procedureId, roomId, staffId, bookingId, dateTime);
                        resp.sendRedirect("procedure-schedule");
                        return;
                    }
                } catch (Exception e) {
                    if (idParam == null || idParam.isEmpty()) {
                        req.setAttribute("addError", e.getMessage());
                        req.setAttribute("tempAddSchedule", tempSched);
                    } else {
                        tempSched.setScheduleId(Integer.parseInt(idParam));
                        req.setAttribute("schedule", tempSched);
                        req.setAttribute("modalError", e.getMessage());
                        req.setAttribute("showEditModal", true);
                    }
                }
            } catch (Exception e) {
                req.setAttribute("addError", "Некорректные данные: " + e.getMessage());
                req.setAttribute("tempAddSchedule", tempSched);
            }
        }

        loadProcedureSchedulesWithPagination(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            String idParam = req.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                try {
                    int id = Integer.parseInt(idParam);
                    scheduleService.deleteById(id);
                    resp.sendRedirect("procedure-schedule");
                    return;
                } catch (Exception e) {
                    req.setAttribute("deleteError", e.getMessage());
                }
            }
        }

        if ("edit".equals(action)) {
            String idParam = req.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                try {
                    int id = Integer.parseInt(idParam);
                    ProcedureSchedule sched = scheduleService.findById(id);
                    req.setAttribute("schedule", sched);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Запись не найдена.");
                }
            }
        }
        
        loadProcedureSchedulesWithPagination(req, resp);
    }

    private void loadAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("schedules", scheduleService.findAll());
        req.setAttribute("staffList", staffService.findAll());
        req.setAttribute("rooms", roomProcedureService.findAll());
        req.setAttribute("procedures", procedureService.findAll());
        req.setAttribute("bookings", bookingService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/procedure-schedule.jsp").forward(req, resp);
    }
    
    private void loadProcedureSchedulesWithPagination(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int page = 1;
        int size = 10;
        try {
            String pageStr = req.getParameter("page");
            String sizeStr = req.getParameter("size");
            if (pageStr != null && !pageStr.isEmpty()) page = Math.max(1, Integer.parseInt(pageStr));
            if (sizeStr != null && !sizeStr.isEmpty()) size = Math.max(1, Integer.parseInt(sizeStr));
        } catch (Exception ignored) {}

        PaginationResult<ProcedureSchedule> pagination = scheduleService.findPaginated(page, size);

        req.setAttribute("pagination", pagination);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", size);
        
        req.setAttribute("schedules", scheduleService.findAll());
        req.setAttribute("staffList", staffService.findAll());
        req.setAttribute("rooms", roomProcedureService.findAll());
        req.setAttribute("procedures", procedureService.findAll());
        req.setAttribute("bookings", bookingService.findAll());

        req.getRequestDispatcher("/WEB-INF/views/procedure-schedule.jsp").forward(req, resp);
    }
}