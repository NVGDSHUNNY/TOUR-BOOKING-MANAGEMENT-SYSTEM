package controller;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import models.Account;

/**
 * AuthFilter - Bộ lọc phân quyền theo nghiệp vụ
 * Áp dụng cho tất cả URL patterns được khai báo trong web.xml
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        Account acc = (session != null) ? (Account) session.getAttribute("account") : null;
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();

        // Chống lưu bộ nhớ đệm (Browser Caching) cho tất cả các trang bảo mật
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Nếu chưa đăng nhập hoặc Session đã hết hạn -> redirect về login với thông báo bảo mật
        if (acc == null) {
            String query = request.getQueryString();
            String fullTarget = uri + (query != null ? "?" + query : "");
            
            boolean isExpired = (request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid());
            String reason = isExpired ? "session_expired" : "unauthorized";

            response.sendRedirect(contextPath + "/login?message=" + reason + "&redirect=" +
                java.net.URLEncoder.encode(fullTarget, "UTF-8"));
            return;
        }

        // Phân quyền Admin Dashboard & Admin CRUD: chỉ ADMIN & STAFF
        if (uri.contains("/admin-") || uri.contains("/admin-dashboard")) {
            if (!acc.isAdminOrStaff()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Bạn không có quyền truy cập khu vực quản trị!");
                return;
            }
        }

        // Phân quyền Admin User Management: chỉ ADMIN (không phải STAFF)
        if (uri.contains("/admin-users")) {
            if (!acc.isAdmin()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Chỉ Quản trị viên mới được phép quản lý người dùng!");
                return;
            }
        }

        // Phân quyền Hướng dẫn viên
        if (uri.contains("/guide-schedule")) {
            if (!acc.isTourGuide()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Khu vực chỉ dành cho Hướng dẫn viên!");
                return;
            }
        }

        // Các trang cần đăng nhập (đặt tour, hồ sơ, lịch sử)
        if (uri.contains("/booking") || uri.contains("/my-bookings") || uri.contains("/profile")) {
            // Đã check acc != null bên trên, tiếp tục
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}
