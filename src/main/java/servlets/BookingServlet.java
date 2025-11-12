package servlets;

import entities.Booking;
import entities.Client;
import entities.HotelRoom;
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
import java.time.LocalDate;
import java.util.List;

@WebServlet("/bookings")
public class BookingServlet extends HttpServlet {

    private BookingService bookingService;
    private ClientService clientService;
    private HotelRoomService hotelRoomService;

    @Override
    public void init() throws ServletException {
        var bookingRepo = new BookingRepositoryImpl();
        var clientRepo = new ClientRepositoryImpl();
        var hotelRoomRepo = new HotelRoomRepositoryImpl();
        var scheduleRepo = new ProcedureScheduleRepositoryImpl();

        this.clientService = new ClientService(clientRepo, new BookingRepositoryImpl());
        this.hotelRoomService = new HotelRoomService(hotelRoomRepo, bookingRepo);
        this.bookingService = new BookingService(bookingRepo, clientService, hotelRoomService, scheduleRepo);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("save".equals(action)) {
            String clientIdStr = req.getParameter("clientId");
            String hotelRoomIdStr = req.getParameter("hotelRoomId");
            String dateInStr = req.getParameter("dateIn");
            String dateOutStr = req.getParameter("dateOut");
            String idParam = req.getParameter("id");

            // Временный объект для возврата в форму
            Booking tempBooking = new Booking();
            try {
                int clientId = Integer.parseInt(clientIdStr);
                int hotelRoomId = Integer.parseInt(hotelRoomIdStr);
                LocalDate dateIn = LocalDate.parse(dateInStr);
                LocalDate dateOut = LocalDate.parse(dateOutStr);

                Client client = clientService.findById(clientId);
                HotelRoom room = hotelRoomService.findById(hotelRoomId);
                tempBooking.setClient(client);
                tempBooking.setHotelRoom(room);
                tempBooking.setDateIn(java.sql.Date.valueOf(dateIn));
                tempBooking.setDateOut(java.sql.Date.valueOf(dateOut));

                try {
                    if (idParam == null || idParam.isEmpty()) {
                        // === ДОБАВЛЕНИЕ ===
                        bookingService.addBooking(clientId, hotelRoomId, dateIn, dateOut);
                        resp.sendRedirect("bookings");
                        return;
                    } else {
                        // === РЕДАКТИРОВАНИЕ ===
                        int id = Integer.parseInt(idParam);
                        bookingService.updateBooking(id, clientId, hotelRoomId, dateIn, dateOut);
                        resp.sendRedirect("bookings");
                        return;
                    }
                } catch (Exception e) {
                    if (idParam == null || idParam.isEmpty()) {
                        req.setAttribute("addError", e.getMessage());
                        req.setAttribute("tempAddBooking", tempBooking);
                    } else {
                        tempBooking.setBookingId(Integer.parseInt(idParam));
                        req.setAttribute("booking", tempBooking);
                        req.setAttribute("modalError", e.getMessage());
                        req.setAttribute("showEditModal", true);
                    }
                }
            } catch (Exception e) {
                req.setAttribute("addError", "Некорректные данные: " + e.getMessage());
                req.setAttribute("tempAddBooking", tempBooking);
            }
        }
//        loadBookingsAndForward(req, resp);
        loadBookingsWithPagination(req, resp);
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
                    bookingService.deleteById(id);
                    resp.sendRedirect("bookings");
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
                    Booking booking = bookingService.findById(id);
                    req.setAttribute("booking", booking);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Бронирование не найдено.");
                }
            }
        }
//        loadBookingsAndForward(req, resp);
        loadBookingsWithPagination(req, resp);
    }

    private void loadBookingsAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("bookings", bookingService.findAll());
        req.setAttribute("clients", clientService.findAll());
        req.setAttribute("rooms", hotelRoomService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/bookings.jsp").forward(req, resp);
    }
    
    private void loadBookingsWithPagination(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int page = 1;
        int size = 10;
        try {
            String pageStr = req.getParameter("page");
            String sizeStr = req.getParameter("size");
            if (pageStr != null && !pageStr.isEmpty()) page = Math.max(1, Integer.parseInt(pageStr));
            if (sizeStr != null && !sizeStr.isEmpty()) size = Math.max(1, Integer.parseInt(sizeStr));
        } catch (Exception ignored) {}

        PaginationResult<Booking> pagination = bookingService.findPaginated(page, size);

        req.setAttribute("pagination", pagination);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", size);
        
        req.setAttribute("bookings", bookingService.findAll());
        req.setAttribute("clients", clientService.findAll());
        req.setAttribute("rooms", hotelRoomService.findAll());

        req.getRequestDispatcher("/WEB-INF/views/bookings.jsp").forward(req, resp);
    }
}