package controller;

import dal.BookingDAO;
import dal.PaymentDAO;
import dal.TourDAO;
import dal.VoucherDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import models.Account;
import models.Booking;
import models.Payment;
import models.Tour;
import models.TourSchedule;
import models.Voucher;

public class BookingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        // Hiển thị trang thanh toán mock sau khi đặt
        if ("payment".equals(action)) {
            String bookingCode = request.getParameter("bookingCode");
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
            request.setAttribute("booking", booking);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/payment.jsp");
            rd.forward(request, response);
            return;
        }

        // Hiển thị form đặt tour
        String scheduleIdStr = request.getParameter("scheduleId");
        String tourIdStr = request.getParameter("tourId");

        if (scheduleIdStr == null || tourIdStr == null) {
            response.sendRedirect(request.getContextPath() + "/tours");
            return;
        }

        try {
            int scheduleId = Integer.parseInt(scheduleIdStr);
            int tourId = Integer.parseInt(tourIdStr);

            TourDAO tourDAO = new TourDAO();
            Tour tour = tourDAO.getTourById(tourId);
            TourSchedule schedule = tourDAO.getScheduleById(scheduleId);

            if (tour == null || schedule == null) {
                response.sendRedirect(request.getContextPath() + "/tours");
                return;
            }

            request.setAttribute("tour", tour);
            request.setAttribute("schedule", schedule);
            request.setAttribute("account", acc);

            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/booking.jsp");
            rd.forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/tours");
        }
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

        // Xử lý Apply Voucher (AJAX)
        if ("applyVoucher".equals(action)) {
            applyVoucherAjax(request, response, acc);
            return;
        }

        // Xử lý thanh toán mock
        if ("processPayment".equals(action)) {
            processPayment(request, response, acc);
            return;
        }

        // Xử lý đặt tour
        submitBooking(request, response, acc);
    }

    private void applyVoucherAjax(HttpServletRequest request, HttpServletResponse response,
                                   Account acc) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        String code = request.getParameter("voucherCode");
        String amountStr = request.getParameter("amount");

        if (code == null || amountStr == null) {
            response.getWriter().write("{\"success\":false,\"message\":\"Thiếu thông tin\"}");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountStr);
            VoucherDAO voucherDAO = new VoucherDAO();
            Voucher voucher = voucherDAO.findByCode(code.trim());

            if (voucher == null) {
                response.getWriter().write("{\"success\":false,\"message\":\"Mã giảm giá không hợp lệ hoặc đã hết hạn!\"}");
                return;
            }
            if (!voucher.isUsable()) {
                response.getWriter().write("{\"success\":false,\"message\":\"Mã giảm giá đã hết lượt sử dụng!\"}");
                return;
            }
            if (voucherDAO.isVoucherUsedByUser(voucher.getVoucherId(), acc.getAccountId())) {
                response.getWriter().write("{\"success\":false,\"message\":\"Bạn đã sử dụng mã giảm giá này rồi!\"}");
                return;
            }

            BigDecimal discount = voucher.calculateDiscount(amount);
            if (discount.compareTo(BigDecimal.ZERO) == 0) {
                response.getWriter().write("{\"success\":false,\"message\":\"Đơn hàng chưa đủ giá trị tối thiểu " + 
                    formatCurrency(voucher.getMinOrderValue()) + "đ để áp dụng mã này!\"}");
                return;
            }

            BigDecimal finalPrice = amount.subtract(discount);
            response.getWriter().write(String.format(
                "{\"success\":true,\"voucherId\":%d,\"discount\":%s,\"finalPrice\":%s,\"message\":\"Áp dụng thành công! Giảm %s đ\"}",
                voucher.getVoucherId(), discount.toPlainString(), finalPrice.toPlainString(),
                formatCurrency(discount)));
        } catch (NumberFormatException e) {
            response.getWriter().write("{\"success\":false,\"message\":\"Dữ liệu không hợp lệ\"}");
        }
    }

    private void submitBooking(HttpServletRequest request, HttpServletResponse response,
                                Account acc) throws ServletException, IOException {
        try {
            int scheduleId = Integer.parseInt(request.getParameter("scheduleId"));
            int adultCount = Integer.parseInt(request.getParameter("adultCount"));
            int childCount = Integer.parseInt(request.getParameter("childCount"));
            BigDecimal originalPrice = new BigDecimal(request.getParameter("originalPrice"));
            BigDecimal discountAmount = BigDecimal.ZERO;
            Integer voucherId = null;

            String voucherIdStr = request.getParameter("voucherId");
            String discountAmountStr = request.getParameter("discountAmount");
            if (voucherIdStr != null && !voucherIdStr.isEmpty()) {
                voucherId = Integer.parseInt(voucherIdStr);
                if (discountAmountStr != null && !discountAmountStr.isEmpty()) {
                    discountAmount = new BigDecimal(discountAmountStr);
                }
            }
            BigDecimal totalPrice = originalPrice.subtract(discountAmount);

            String contactName = request.getParameter("contactName");
            String contactPhone = request.getParameter("contactPhone");
            String contactEmail = request.getParameter("contactEmail");
            String specialNotes = request.getParameter("specialNotes");

            String bookingCode = "TOUR-" + System.currentTimeMillis();

            Booking b = new Booking();
            b.setBookingCode(bookingCode);
            b.setAccountId(acc.getAccountId());
            b.setScheduleId(scheduleId);
            b.setVoucherId(voucherId);
            b.setAdultCount(adultCount);
            b.setChildCount(childCount);
            b.setOriginalPrice(originalPrice);
            b.setDiscountAmount(discountAmount);
            b.setTotalPrice(totalPrice);
            b.setContactName(contactName);
            b.setContactPhone(contactPhone);
            b.setContactEmail(contactEmail);
            b.setSpecialNotes(specialNotes);

            BookingDAO bookingDAO = new BookingDAO();
            boolean success = bookingDAO.createBooking(b);

            if (success) {
                // Chuyển đến trang thanh toán
                response.sendRedirect(request.getContextPath() + "/booking?action=payment&bookingCode=" + bookingCode);
            } else {
                TourDAO tourDAO = new TourDAO();
                TourSchedule schedule = tourDAO.getScheduleById(scheduleId);
                // Get tourId from schedule
                Tour tour = tourDAO.getTourById(schedule.getTourId());
                request.setAttribute("tour", tour);
                request.setAttribute("schedule", schedule);
                request.setAttribute("account", acc);
                request.setAttribute("errorMessage", "Không thể đặt tour - chuyến đã hết chỗ hoặc có lỗi xảy ra!");
                RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/booking.jsp");
                rd.forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/tours");
        }
    }

    private void processPayment(HttpServletRequest request, HttpServletResponse response,
                                 Account acc) throws IOException {
        String bookingCode = request.getParameter("bookingCode");
        String bankCode = request.getParameter("bankCode");

        BookingDAO bookingDAO = new BookingDAO();
        Booking booking = bookingDAO.getBookingByCode(bookingCode);

        if (booking == null || booking.getAccountId() != acc.getAccountId()) {
            response.sendRedirect(request.getContextPath() + "/my-bookings");
            return;
        }

        // Tạo giao dịch thanh toán Mock
        String txnRef = "TXN-" + System.currentTimeMillis();
        Payment payment = new Payment();
        payment.setBookingId(booking.getBookingId());
        payment.setTxnRef(txnRef);
        payment.setTransactionNo("MOCK-" + System.currentTimeMillis());
        payment.setAmount(booking.getTotalPrice());
        payment.setPaymentMethod("MOCK_PAYMENT");
        payment.setPaymentStatus("SUCCESS");
        payment.setBankCode(bankCode != null ? bankCode : "MOCK_BANK");
        payment.setNotes("Thanh toán thành công (Mock Sandbox)");

        PaymentDAO paymentDAO = new PaymentDAO();
        boolean paymentSaved = paymentDAO.createPayment(payment);

        if (paymentSaved) {
            // Cập nhật trạng thái booking thành PAID
            bookingDAO.updateStatus(bookingCode, "PAID");
            response.sendRedirect(request.getContextPath() + "/payment-result?code=" + bookingCode + "&status=success");
        } else {
            response.sendRedirect(request.getContextPath() + "/payment-result?code=" + bookingCode + "&status=failed");
        }
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0";
        return String.format("%,.0f", amount.setScale(0, RoundingMode.HALF_UP));
    }
}
