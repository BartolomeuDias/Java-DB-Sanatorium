package servlets;

import entities.HotelRoom;
import services.HotelRoomService;
import implementations.*;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/hotel-rooms")
public class HotelRoomServlet extends HttpServlet {

    private HotelRoomService hotelRoomService;

    @Override
    public void init() throws ServletException {
        var hotelRoomRepo = new HotelRoomRepositoryImpl();
        var bookingRepo = new BookingRepositoryImpl();
        hotelRoomService = new HotelRoomService(hotelRoomRepo, bookingRepo);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("save".equals(action)) {
            String roomNumber = req.getParameter("roomNumber");
            String capacityStr = req.getParameter("capacity");
            String idParam = req.getParameter("id");

            HotelRoom tempRoom = new HotelRoom();
            tempRoom.setRoomNumber(roomNumber);
            tempRoom.setCapacity(capacityStr != null && !capacityStr.isEmpty() ? Integer.parseInt(capacityStr) : 0);

            try {
                if (idParam == null || idParam.isEmpty()) {
                    hotelRoomService.addHotelRoom(roomNumber, Integer.parseInt(capacityStr));
                    resp.sendRedirect("hotel-rooms");
                    return;
                } else {
                    int id = Integer.parseInt(idParam);
                    Integer capacity = capacityStr != null && !capacityStr.isEmpty() ? Integer.parseInt(capacityStr) : null;
                    tempRoom.setHotelRoomId(id);
                    hotelRoomService.updateHotelRoom(id, roomNumber, capacity);
                    resp.sendRedirect("hotel-rooms");
                    return;
                }
            } catch (Exception e) {
                if (idParam == null || idParam.isEmpty()) {
                    req.setAttribute("addError", e.getMessage());
                    req.setAttribute("tempAddRoom", tempRoom);
                } else {
                    tempRoom.setHotelRoomId(Integer.parseInt(idParam));
                    req.setAttribute("room", tempRoom);
                    req.setAttribute("modalError", e.getMessage());
                    req.setAttribute("showEditModal", true);
                }
            }
        }

        loadRoomsAndForward(req, resp);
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
                    hotelRoomService.deleteById(id);
                    resp.sendRedirect("hotel-rooms");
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
                    HotelRoom room = hotelRoomService.findById(id);
                    req.setAttribute("room", room);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Номер не найден.");
                }
            }
        }

        loadRoomsAndForward(req, resp);
    }

    private void loadRoomsAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("rooms", hotelRoomService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/hotel-rooms.jsp").forward(req, resp);
    }
}