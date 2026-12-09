package controller;

import dal.AccountDAO;
import dal.BookingDAO;
import dal.TourDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import models.Account;

public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");

        if (acc == null || !acc.isAdminOrStaff()) {
            response.sendError(403);
            return;
        }

        AccountDAO accountDAO = new AccountDAO();
        TourDAO tourDAO = new TourDAO();
        BookingDAO bookingDAO = new BookingDAO();

        // Thống kê tổng quan
        int totalCustomers = accountDAO.countByRole("CUSTOMER");
        int totalGuides    = accountDAO.countByRole("TOUR_GUIDE");
        int totalStaff     = accountDAO.countByRole("STAFF");
        int totalTours     = tourDAO.countActiveTours();
        int totalBookings  = bookingDAO.getAllBookings().size();
        int paidBookings   = bookingDAO.countBookingsByStatus("PAID");
        int pendingBookings= bookingDAO.countBookingsByStatus("PENDING");
        BigDecimal revenue = bookingDAO.getTotalRevenue();

        // Đặt vào request
        request.setAttribute("totalCustomers", totalCustomers);
        request.setAttribute("totalGuides",    totalGuides);
        request.setAttribute("totalStaff",     totalStaff);
        request.setAttribute("totalTours",     totalTours);
        request.setAttribute("totalBookings",  totalBookings);
        request.setAttribute("paidBookings",   paidBookings);
        request.setAttribute("pendingBookings",pendingBookings);
        request.setAttribute("revenue",        revenue);

        // Danh sách đặt tour mới nhất (10)
        java.util.List<models.Booking> recentBookings = bookingDAO.getAllBookings();
        if (recentBookings.size() > 10) recentBookings = recentBookings.subList(0, 10);
        request.setAttribute("recentBookings", recentBookings);

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/dashboard.jsp");
        rd.forward(request, response);
    }
}
