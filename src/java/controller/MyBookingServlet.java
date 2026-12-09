package controller;

import dal.BookingDAO;
import dal.ReviewDAO;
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

public class MyBookingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        BookingDAO bookingDAO = new BookingDAO();
        List<Booking> bookings = bookingDAO.getBookingsByAccountId(acc.getAccountId());

        request.setAttribute("bookings", bookings);
        request.setAttribute("account", acc);

        if ("true".equals(request.getParameter("booked"))) {
            request.setAttribute("successMessage", "Đặt tour thành công! Vui lòng thanh toán để xác nhận.");
        }

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/booking-history.jsp");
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

        if ("cancel".equals(action)) {
            String bookingCode = request.getParameter("bookingCode");
            BookingDAO bookingDAO = new BookingDAO();
            boolean success = bookingDAO.cancelBooking(bookingCode, acc.getAccountId());
            if (success) {
                request.setAttribute("successMessage", "Đã hủy đặt tour thành công!");
            } else {
                request.setAttribute("errorMessage", "Không thể hủy đặt tour này (chỉ hủy được khi chưa thanh toán).");
            }

            List<Booking> bookings = bookingDAO.getBookingsByAccountId(acc.getAccountId());
            request.setAttribute("bookings", bookings);
            request.setAttribute("account", acc);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/booking-history.jsp");
            rd.forward(request, response);
            return;
        }

        if ("review".equals(action)) {
            String bookingIdStr = request.getParameter("bookingId");
            String tourIdStr = request.getParameter("tourId");
            String ratingStr = request.getParameter("rating");
            String guideRatingStr = request.getParameter("guideRating");
            String comment = request.getParameter("comment");

            try {
                int bookingId = Integer.parseInt(bookingIdStr);
                int tourId = Integer.parseInt(tourIdStr);
                int rating = Integer.parseInt(ratingStr);
                Integer guideRating = (guideRatingStr != null && !guideRatingStr.isEmpty())
                    ? Integer.parseInt(guideRatingStr) : null;

                ReviewDAO reviewDAO = new ReviewDAO();
                if (!reviewDAO.hasUserReviewedBooking(bookingId, acc.getAccountId())) {
                    reviewDAO.createReview(bookingId, tourId, acc.getAccountId(), rating, guideRating, comment);
                    request.setAttribute("successMessage", "Cảm ơn bạn đã đánh giá tour!");
                } else {
                    request.setAttribute("errorMessage", "Bạn đã đánh giá tour này rồi!");
                }
            } catch (Exception e) {
                request.setAttribute("errorMessage", "Có lỗi xảy ra khi gửi đánh giá!");
                e.printStackTrace();
            }

            BookingDAO bookingDAO = new BookingDAO();
            List<Booking> bookings = bookingDAO.getBookingsByAccountId(acc.getAccountId());
            request.setAttribute("bookings", bookings);
            request.setAttribute("account", acc);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/booking-history.jsp");
            rd.forward(request, response);
        }
    }
}
