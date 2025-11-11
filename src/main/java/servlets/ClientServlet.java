// servlets/ClientServlet.java
package servlets;

import entities.Client;
import services.ClientService;
import orm.EntityManagerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    private ClientService clientService;

    @Override
    public void init() {
        var clientRepo = new implementations.ClientRepositoryImpl();
        var bookingRepo = new implementations.BookingRepositoryImpl();
        clientService = new ClientService(clientRepo, bookingRepo);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if ("edit".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            Client client = clientService.findById(id);
            req.setAttribute("client", client);
            req.getRequestDispatcher("/WEB-INF/views/client/form.jsp").forward(req, resp);
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            try {
                clientService.deleteById(id);
            } catch (Exception e) {
                req.setAttribute("error", e.getMessage());
            }
            resp.sendRedirect("clients");
        } else {
            List<Client> clients = clientService.findAll();
            req.setAttribute("clients", clients);
            req.getRequestDispatcher("/WEB-INF/views/client/list.jsp").forward(req, resp);
        }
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

            LocalDate birthDate = birthDateStr != null && !birthDateStr.isEmpty()
                    ? LocalDate.parse(birthDateStr) : null;

            try {
                Integer id = req.getParameter("id") != null && !req.getParameter("id").isEmpty()
                        ? Integer.valueOf(req.getParameter("id")) : null;

                if (id == null) {
                    clientService.addClient(fullName, birthDate, phone, email);
                } else {
                    clientService.updateClient(id, fullName, birthDate, phone, email);
                }
                resp.sendRedirect("clients");
            } catch (Exception e) {
                req.setAttribute("error", e.getMessage());
                req.setAttribute("client", new Client());
                req.getRequestDispatcher("/WEB-INF/views/client/form.jsp").forward(req, resp);
            }
        }
    }
}