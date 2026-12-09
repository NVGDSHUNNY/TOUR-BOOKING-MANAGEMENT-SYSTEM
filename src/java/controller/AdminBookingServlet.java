package controller;

import dal.BookingDAO;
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
import models.Booking;
import models.TourSchedule;

public class AdminBookingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null || !acc.isAdminOrStaff()) {
            response.sendError(403);
            return;
        }

        String action = request.getParameter("action");
        BookingDAO bookingDAO = new BookingDAO();

        if ("updateStatus".equals(action)) {
            String bookingCode = request.getParameter("code");
            String status = request.getParameter("status");
            bookingDAO.updateStatus(bookingCode, status);
            response.sendRedirect(request.getContextPath() + "/admin-bookings");
            return;
        }

        if ("detail".equals(action)) {
            String bookingCode = request.getParameter("code");
            Booking booking = bookingDAO.getBookingByCode(bookingCode);
            request.setAttribute("booking", booking);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/booking-detail.jsp");
            rd.forward(request, response);
            return;
        }

        // Filter by status
        String filterStatus = request.getParameter("status");
        List<Booking> bookings;
        if (filterStatus != null && !filterStatus.isEmpty()) {
            bookings = new java.util.ArrayList<>();
            for (Booking b : bookingDAO.getAllBookings()) {
                if (filterStatus.equalsIgnoreCase(b.getStatus())) bookings.add(b);
            }
        } else {
            bookings = bookingDAO.getAllBookings();
        }

        request.setAttribute("bookings", bookings);
        request.setAttribute("filterStatus", filterStatus);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/booking-list.jsp");
        rd.forward(request, response);
    }
}
