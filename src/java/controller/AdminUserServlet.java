package controller;

import dal.AccountDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import models.Account;

public class AdminUserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null || !acc.isAdmin()) {
            response.sendError(403);
            return;
        }

        String action = request.getParameter("action");
        AccountDAO accountDAO = new AccountDAO();

        if ("toggleStatus".equals(action)) {
            int userId = Integer.parseInt(request.getParameter("id"));
            accountDAO.toggleStatus(userId);
            response.sendRedirect(request.getContextPath() + "/admin-users");
            return;
        }

        if ("edit".equals(action)) {
            int userId = Integer.parseInt(request.getParameter("id"));
            Account editUser = accountDAO.getAccountById(userId);
            request.setAttribute("editUser", editUser);
        }

        List<Account> users = accountDAO.getAllAccounts();
        String filterRole = request.getParameter("role");
        if (filterRole != null && !filterRole.isEmpty()) {
            users = accountDAO.getAccountsByRole(filterRole);
        }

        request.setAttribute("users", users);
        request.setAttribute("filterRole", filterRole);

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/user-list.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null || !acc.isAdmin()) {
            response.sendError(403);
            return;
        }

        String action = request.getParameter("action");
        AccountDAO accountDAO = new AccountDAO();

        if ("add".equals(action)) {
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String password = request.getParameter("password");
            String role = request.getParameter("role");

            if (accountDAO.emailExists(email)) {
                request.getSession().setAttribute("errorMsg", "Email đã tồn tại trong hệ thống!");
            } else {
                boolean ok = accountDAO.createAccount(fullName, email, phone, password, role);
                if (ok) request.getSession().setAttribute("successMsg", "Thêm tài khoản thành công!");
                else request.getSession().setAttribute("errorMsg", "Thêm tài khoản thất bại!");
            }
        } else if ("edit".equals(action)) {
            int userId = Integer.parseInt(request.getParameter("userId"));
            String fullName = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            String role = request.getParameter("role");
            boolean isActive = "1".equals(request.getParameter("isActive"));

            boolean ok = accountDAO.updateAccount(userId, fullName, phone, role, isActive);
            if (ok) request.getSession().setAttribute("successMsg", "Cập nhật tài khoản thành công!");
            else request.getSession().setAttribute("errorMsg", "Cập nhật tài khoản thất bại!");
        }

        response.sendRedirect(request.getContextPath() + "/admin-users");
    }
}
