package controller;

import dal.BookingDAO;
import dal.PaymentDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import models.Account;
import models.Booking;
import models.Payment;

public class PaymentResultServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String bookingCode = request.getParameter("code");
        String status = request.getParameter("status");

        if (bookingCode == null) {
            response.sendRedirect(request.getContextPath() + "/my-bookings");
            return;
        }

        BookingDAO bookingDAO = new BookingDAO();
        Booking booking = bookingDAO.getBookingByCode(bookingCode);

        if (booking == null || booking.getAccountId() != acc.getAccountId()) {
            response.sendRedirect(request.getContextPath() + "/my-bookings");
            return;
        }

        PaymentDAO paymentDAO = new PaymentDAO();
        Payment payment = paymentDAO.getPaymentByBookingId(booking.getBookingId());

        request.setAttribute("booking", booking);
        request.setAttribute("payment", payment);
        request.setAttribute("paymentStatus", status);

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/payment-result.jsp");
        rd.forward(request, response);
    }
}
