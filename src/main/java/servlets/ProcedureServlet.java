package servlets;

import entities.HotelRoom;
import entities.ProcedureEntity;
import services.ProcedureService;
import implementations.*;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dto.PaginationResult;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/procedures")
public class ProcedureServlet extends HttpServlet {

    private ProcedureService procedureService;

    @Override
    public void init() throws ServletException {
        var procedureRepo = new ProcedureRepositoryImpl();
        var scheduleRepo = new ProcedureScheduleRepositoryImpl();
        procedureService = new ProcedureService(procedureRepo, scheduleRepo);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("save".equals(action)) {
            String name = req.getParameter("name");
            String durationStr = req.getParameter("duration");
            String priceStr = req.getParameter("price");
            String idParam = req.getParameter("id");

            ProcedureEntity tempProc = new ProcedureEntity();
            tempProc.setName(name);
            tempProc.setDuration(durationStr != null && !durationStr.isEmpty() ? Integer.parseInt(durationStr) : 0);
            tempProc.setPrice(priceStr != null && !priceStr.isEmpty() ? new BigDecimal(priceStr) : BigDecimal.ZERO);

            try {
                int duration = Integer.parseInt(durationStr);
                BigDecimal price = new BigDecimal(priceStr);

                if (idParam == null || idParam.isEmpty()) {
                    // === ДОБАВЛЕНИЕ ===
                    procedureService.addProcedure(name, duration, price);
                    resp.sendRedirect("procedures");
                    return;
                } else {
                    // === РЕДАКТИРОВАНИЕ ===
                    int id = Integer.parseInt(idParam);
                    tempProc.setProcedureId(id);
                    procedureService.updateProcedure(id, name, duration, price);
                    resp.sendRedirect("procedures");
                    return;
                }
            } catch (Exception e) {
                if (idParam == null || idParam.isEmpty()) {
                    req.setAttribute("addError", e.getMessage());
                    req.setAttribute("tempAddProcedure", tempProc);
                } else {
                    tempProc.setProcedureId(Integer.parseInt(idParam));
                    req.setAttribute("procedure", tempProc);
                    req.setAttribute("modalError", e.getMessage());
                    req.setAttribute("showEditModal", true);
                }
            }
        }

        loadProceduresWithPagination(req, resp);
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
                    procedureService.deleteById(id);
                    resp.sendRedirect("procedures");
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
                    ProcedureEntity proc = procedureService.findById(id);
                    req.setAttribute("procedure", proc);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Процедура не найдена.");
                }
            }
        }
        
        loadProceduresWithPagination(req, resp);
    }

    private void loadProceduresAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("procedures", procedureService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/procedures.jsp").forward(req, resp);
    }
    
    private void loadProceduresWithPagination(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int page = 1;
        int size = 10;
        try {
            String pageStr = req.getParameter("page");
            String sizeStr = req.getParameter("size");
            if (pageStr != null && !pageStr.isEmpty()) page = Math.max(1, Integer.parseInt(pageStr));
            if (sizeStr != null && !sizeStr.isEmpty()) size = Math.max(1, Integer.parseInt(sizeStr));
        } catch (Exception ignored) {}

        PaginationResult<ProcedureEntity> pagination = procedureService.findPaginated(page, size);

        req.setAttribute("pagination", pagination);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", size);

        req.getRequestDispatcher("/WEB-INF/views/procedures.jsp").forward(req, resp);
    }
}