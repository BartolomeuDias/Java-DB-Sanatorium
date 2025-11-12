package servlets;

import entities.Client;
import services.ClientService;
import implementations.*;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dto.PaginationResult;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    private ClientService clientService;

    @Override
    public void init() throws ServletException {
        var clientRepo = new ClientRepositoryImpl();
        var bookingRepo = new BookingRepositoryImpl();
        clientService = new ClientService(clientRepo, bookingRepo);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("save".equals(action)) {
            String fullName = req.getParameter("fullName");
            String birthDateStr = req.getParameter("birthDate");
            String phone = req.getParameter("phone");
            String email = req.getParameter("email");
            String idParam = req.getParameter("id");

            LocalDate localDate = (birthDateStr != null && !birthDateStr.isEmpty())
                    ? LocalDate.parse(birthDateStr) : null;
            Date sqlDate = localDate != null ? Date.valueOf(localDate) : null;

            // Создаём объект для возврата в форму
            Client tempClient = new Client();
            tempClient.setFullName(fullName);
            tempClient.setBirthDate(sqlDate);
            tempClient.setPhone(phone);
            tempClient.setEmail(email);
            
            if (email != null && email.trim().isEmpty()) {
                email = null;
            }

            try {
                if (idParam == null || idParam.isEmpty()) {
                    // === ДОБАВЛЕНИЕ ===
                    clientService.addClient(fullName, localDate, phone, email);
                    resp.sendRedirect("clients");
                    return;
                } else {
                    // === РЕДАКТИРОВАНИЕ ===
                    int id = Integer.parseInt(idParam);
                    tempClient.setClientId(id);
                    clientService.updateClient(id, fullName, localDate, phone, email);
                    resp.sendRedirect("clients");
                    return;
                }
            } catch (Exception e) {
                // === ОШИБКА ===
                if (idParam == null || idParam.isEmpty()) {
                    // Ошибка при ДОБАВЛЕНИИ → показываем вверху
                    req.setAttribute("addError", e.getMessage());
                    req.setAttribute("tempAddClient", tempClient); // Сохраняем данные
                } else {
                    // Ошибка при РЕДАКТИРОВАНИИ → в модалке
                    tempClient.setClientId(Integer.parseInt(idParam));
                    req.setAttribute("client", tempClient);
                    req.setAttribute("modalError", e.getMessage());
                    req.setAttribute("showEditModal", true);
                }
            }
        }

//        loadClientsAndForward(req, resp);
        loadClientsWithPagination(req, resp);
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
                    clientService.deleteById(id);
                    // Успешно — redirect
                    resp.sendRedirect("clients");
                    return;
                } catch (Exception e) {
                    // ОШИБКА — НЕ redirect, а forward!
                    req.setAttribute("deleteError", e.getMessage());
                }
            }
        }

        if ("edit".equals(action)) {
            String idParam = req.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                try {
                    int id = Integer.parseInt(idParam);
                    Client client = clientService.findById(id);
                    req.setAttribute("client", client);
                    req.setAttribute("showEditModal", true);
                } catch (Exception e) {
                    req.setAttribute("error", "Клиент не найден.");
                }
            }
        }

        // ВСЕГДА forward — чтобы сохранить атрибуты
//        loadClientsAndForward(req, resp);
        loadClientsWithPagination(req, resp);
    }

    private void loadClientsAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("clients", clientService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/clients.jsp").forward(req, resp);
    }
    
    private void loadClientsWithPagination(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int page = 1;
        int size = 10;
        try {
            String pageStr = req.getParameter("page");
            String sizeStr = req.getParameter("size");
            if (pageStr != null && !pageStr.isEmpty()) page = Math.max(1, Integer.parseInt(pageStr));
            if (sizeStr != null && !sizeStr.isEmpty()) size = Math.max(1, Integer.parseInt(sizeStr));
        } catch (Exception ignored) {}

        PaginationResult<Client> pagination = clientService.findPaginated(page, size);

        req.setAttribute("pagination", pagination);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", size);

        req.getRequestDispatcher("/WEB-INF/views/clients.jsp").forward(req, resp);
    }
}