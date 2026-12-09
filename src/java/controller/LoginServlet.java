package controller;

import dal.AccountDAO;
import dal.TourDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import models.Account;
import models.Tour;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TourDAO tourDAO = new TourDAO();
        // Lấy danh sách tour nổi bật cho nửa bên phải của màn hình Split-screen Login
        List<Tour> featuredTours = tourDAO.getTopFeaturedTours(4);
        request.setAttribute("featuredTours", featuredTours);

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/auth/login.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        AccountDAO accountDAO = new AccountDAO();
        Account acc = accountDAO.checkLogin(email, password);

        if (acc == null) {
            request.setAttribute("errorMessage", "Email hoặc mật khẩu không chính xác!");
            doGet(request, response);
            return;
        }

        if (!acc.isActive()) {
            request.setAttribute("errorMessage", "Tài khoản của bạn đã bị khóa!");
            doGet(request, response);
            return;
        }

        // Lưu thông tin vào Session
        HttpSession session = request.getSession();
        session.setAttribute("account", acc);
        session.setAttribute("currentUser", acc); // Giữ tương thích với JSP header

        // Kiểm tra chuyển hướng an toàn (Safe Redirect) nếu người dùng vừa bị timeout hoặc chưa login
        String redirect = request.getParameter("redirect");
        if (redirect != null && !redirect.trim().isEmpty()) {
            // Đảm bảo chỉ redirect nội bộ tránh lỗ hổng Open Redirect
            if (redirect.startsWith("/") || redirect.startsWith(request.getContextPath())) {
                boolean isAdminDest = redirect.contains("/admin-");
                if (!isAdminDest || acc.isAdminOrStaff()) {
                    response.sendRedirect(redirect);
                    return;
                }
            }
        }

        // Phân quyền điều hướng mặc định theo vai trò (Role Routing)
        String role = acc.getRole();
        if ("ADMIN".equalsIgnoreCase(role)) {
            response.sendRedirect(request.getContextPath() + "/admin-dashboard");
        } else if ("TOUR_GUIDE".equalsIgnoreCase(role)) {
            response.sendRedirect(request.getContextPath() + "/guide-schedule");
        } else {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }
}
