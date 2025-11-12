package servlets;

import entities.ProcedureEntity;
import entities.RoomProcedure;
import services.RoomProcedureService;
import implementations.*;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dto.PaginationResult;

import java.io.IOException;

@WebServlet("/room-procedures")
public class RoomProcedureServlet extends HttpServlet {

    private RoomProcedureService roomProcedureService;

    @Override
    public void init() throws ServletException {
        var roomProcRepo = new RoomProcedureRepositoryImpl();
        var scheduleRepo = new ProcedureScheduleRepositoryImpl();
        roomProcedureService = new RoomProcedureService(roomProcRepo, scheduleRepo);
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

            RoomProcedure tempRoom = new RoomProcedure();
            tempRoom.setRoomNumber(roomNumber);
            tempRoom.setCapacity(capacityStr != null && !capacityStr.isEmpty() ? Integer.parseInt(capacityStr) : 0);

            try {
                int capacity = Integer.parseInt(capacityStr);

                if (idParam == null || idParam.isEmpty()) {
                    roomProcedureService.addRoom(roomNumber, capacity);
                    resp.sendRedirect("room-procedures");
                    return;
                } else {
                    int id = Integer.parseInt(idParam);
                    tempRoom.setRoomId(id);
                    roomProcedureService.updateRoom(id, roomNumber, null);
                    resp.sendRedirect("room-procedures");
                    return;
                }
            } catch (Exception e) {
                if (idParam == null || idParam.isEmpty()) {
                    req.setAttribute("addError", e.getMessage());
                    req.setAttribute("tempAddRoom", tempRoom);
                } else {
                    tempRoom.setRoomId(Integer.parseInt(idParam));
                    req.setAttribute("room", tempRoom);
                    req.setAttribute("modalError", e.getMessage());
                    req.setAttribute("showEditModal", true);
                }
            }
        }

        loadRoomProceduresWithPagination(req, resp);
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
                    roomProcedureService.deleteById(id);
                    resp.sendRedirect("room-procedures");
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
                    RoomProcedure room = roomProcedureService.findById(id);
                    req.setAttribute("room", room);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Комната не найдена.");
                }
            }
        }
        
        loadRoomProceduresWithPagination(req, resp);
    }

    private void loadAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("rooms", roomProcedureService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/room-procedures.jsp").forward(req, resp);
    }
    
    private void loadRoomProceduresWithPagination(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int page = 1;
        int size = 10;
        try {
            String pageStr = req.getParameter("page");
            String sizeStr = req.getParameter("size");
            if (pageStr != null && !pageStr.isEmpty()) page = Math.max(1, Integer.parseInt(pageStr));
            if (sizeStr != null && !sizeStr.isEmpty()) size = Math.max(1, Integer.parseInt(sizeStr));
        } catch (Exception ignored) {}

        PaginationResult<RoomProcedure> pagination = roomProcedureService.findPaginated(page, size);

        req.setAttribute("pagination", pagination);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", size);

        req.getRequestDispatcher("/WEB-INF/views/room-procedures.jsp").forward(req, resp);
    }
}