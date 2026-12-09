package controller;

import dal.AccountDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import models.Account;

public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        // Reload fresh data from DB
        AccountDAO accountDAO = new AccountDAO();
        Account freshAcc = accountDAO.getAccountById(acc.getAccountId());
        request.setAttribute("account", freshAcc);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/profile.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        AccountDAO accountDAO = new AccountDAO();

        if ("updateProfile".equals(action)) {
            String fullName = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");
            boolean ok = accountDAO.updateProfile(acc.getAccountId(), fullName, phone, address);
            if (ok) {
                // Update session
                acc.setFullName(fullName);
                acc.setPhone(phone);
                acc.setAddress(address);
                session.setAttribute("account", acc);
                session.setAttribute("currentUser", acc);
                request.setAttribute("successMessage", "Cập nhật thông tin thành công!");
            } else {
                request.setAttribute("errorMessage", "Cập nhật thất bại!");
            }
        } else if ("changePassword".equals(action)) {
            String oldPassword = request.getParameter("oldPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");
            if (!newPassword.equals(confirmPassword)) {
                request.setAttribute("errorMessage", "Mật khẩu mới không khớp!");
            } else if (newPassword.length() < 6) {
                request.setAttribute("errorMessage", "Mật khẩu mới phải có ít nhất 6 ký tự!");
            } else {
                boolean ok = accountDAO.changePassword(acc.getAccountId(), oldPassword, newPassword);
                if (ok) request.setAttribute("successMessage", "Đổi mật khẩu thành công!");
                else request.setAttribute("errorMessage", "Mật khẩu cũ không đúng!");
            }
        }

        Account freshAcc = accountDAO.getAccountById(acc.getAccountId());
        request.setAttribute("account", freshAcc);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/profile.jsp");
        rd.forward(request, response);
    }
}
