package servlets;

import entities.Staff;
import services.StaffService;
import implementations.*;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/staff")
public class StaffServlet extends HttpServlet {

    private StaffService staffService;

    @Override
    public void init() throws ServletException {
        var staffRepo = new StaffRepositoryImpl();
        var scheduleRepo = new ProcedureScheduleRepositoryImpl();
        staffService = new StaffService(staffRepo, scheduleRepo);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("save".equals(action)) {
            String fullName = req.getParameter("fullName");
            String position = req.getParameter("position");
            String phone = req.getParameter("phone");
            String idParam = req.getParameter("id");

            Staff tempStaff = new Staff();
            tempStaff.setFullName(fullName);
            tempStaff.setPosition(position);
            tempStaff.setPhone(phone);

            try {
                if (idParam == null || idParam.isEmpty()) {
                    // === ДОБАВЛЕНИЕ ===
                    staffService.addStaff(fullName, position, phone);
                    resp.sendRedirect("staff");
                    return;
                } else {
                    // === РЕДАКТИРОВАНИЕ ===
                    int id = Integer.parseInt(idParam);
                    tempStaff.setStaffId(id);
                    staffService.updateStaff(id, fullName, position, phone);
                    resp.sendRedirect("staff");
                    return;
                }
            } catch (Exception e) {
                if (idParam == null || idParam.isEmpty()) {
                    req.setAttribute("addError", e.getMessage());
                    req.setAttribute("tempAddStaff", tempStaff);
                } else {
                    tempStaff.setStaffId(Integer.parseInt(idParam));
                    req.setAttribute("staff", tempStaff);
                    req.setAttribute("modalError", e.getMessage());
                    req.setAttribute("showEditModal", true);
                }
            }
        }

        loadStaffAndForward(req, resp);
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
                    staffService.deleteById(id);
                    resp.sendRedirect("staff");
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
                    Staff staff = staffService.findById(id);
                    req.setAttribute("staff", staff);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Сотрудник не найден.");
                }
            }
        }

        loadStaffAndForward(req, resp);
    }

    private void loadStaffAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("staffList", staffService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/staff.jsp").forward(req, resp);
    }
}