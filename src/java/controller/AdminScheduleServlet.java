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
import java.util.List;
import models.Account;
import models.Booking;
import models.Tour;
import models.TourSchedule;

public class AdminScheduleServlet extends HttpServlet {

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
        TourDAO tourDAO = new TourDAO();
        AccountDAO accountDAO = new AccountDAO();

        // AJAX API kiểm tra danh sách HDV rảnh / bận theo khoảng ngày
        if ("checkGuides".equals(action)) {
            String departureDate = request.getParameter("departureDate");
            String returnDate = request.getParameter("returnDate");
            String excludeIdStr = request.getParameter("excludeId");
            Integer excludeId = (excludeIdStr != null && !excludeIdStr.isEmpty()) ? Integer.parseInt(excludeIdStr) : null;

            List<Account> guides = accountDAO.getAccountsByRole("TOUR_GUIDE");
            response.setContentType("application/json;charset=UTF-8");

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < guides.size(); i++) {
                Account g = guides.get(i);
                TourSchedule conflict = null;
                if (departureDate != null && !departureDate.isEmpty() && returnDate != null && !returnDate.isEmpty()) {
                    conflict = tourDAO.getGuideConflictSchedule(g.getAccountId(), departureDate, returnDate, excludeId);
                }
                boolean isBusy = (conflict != null);
                String safeTourTitle = conflict != null ? conflict.getTourTitle().replace("\"", "\\\"") : "";
                String busyInfo = isBusy ? ("Đang bận tour '" + safeTourTitle + "' từ " + conflict.getDepartureDate() + " đến " + conflict.getReturnDate()) : "";

                if (i > 0) sb.append(",");
                sb.append(String.format("{\"id\":%d,\"name\":\"%s\",\"phone\":\"%s\",\"isBusy\":%b,\"busyInfo\":\"%s\"}",
                        g.getAccountId(),
                        g.getFullName().replace("\"", "\\\""),
                        g.getPhone() != null ? g.getPhone() : "",
                        isBusy,
                        busyInfo.replace("\"", "\\\"")));
            }
            sb.append("]");
            response.getWriter().write(sb.toString());
            return;
        }

        if ("bookings".equals(action)) {
            int scheduleId = Integer.parseInt(request.getParameter("id"));
            TourSchedule schedule = tourDAO.getScheduleById(scheduleId);
            BookingDAO bookingDAO = new BookingDAO();
            List<Booking> bookings = bookingDAO.getBookingsByScheduleId(scheduleId);
            request.setAttribute("schedule", schedule);
            request.setAttribute("bookings", bookings);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/schedule-bookings.jsp");
            rd.forward(request, response);
            return;
        }

        if ("updateStatus".equals(action)) {
            int scheduleId = Integer.parseInt(request.getParameter("id"));
            String newStatus = request.getParameter("status");
            tourDAO.updateScheduleStatus(scheduleId, newStatus);
            session.setAttribute("successMsg", "Đã cập nhật trạng thái chuyến đi #" + scheduleId + " thành " + newStatus);
            response.sendRedirect(request.getContextPath() + "/admin-schedules");
            return;
        }

        if ("edit".equals(action)) {
            int scheduleId = Integer.parseInt(request.getParameter("id"));
            TourSchedule schedule = tourDAO.getScheduleById(scheduleId);
            List<Tour> tours = tourDAO.getAllToursForAdmin();
            List<Account> guides = accountDAO.getAccountsByRole("TOUR_GUIDE");

            // Đánh dấu trạng thái bận cho từng HDV nếu schedule đã có ngày
            if (schedule != null && schedule.getDepartureDate() != null && schedule.getReturnDate() != null) {
                String dep = schedule.getDepartureDate().toString();
                String ret = schedule.getReturnDate().toString();
                for (Account g : guides) {
                    TourSchedule conflict = tourDAO.getGuideConflictSchedule(g.getAccountId(), dep, ret, schedule.getScheduleId());
                    if (conflict != null) {
                        g.setBusy(true);
                        g.setBusyInfo("Bận tour '" + conflict.getTourTitle() + "' (" + conflict.getDepartureDate() + " - " + conflict.getReturnDate() + ")");
                    } else {
                        g.setBusy(false);
                    }
                }
            }

            request.setAttribute("schedule", schedule);
            request.setAttribute("tours", tours);
            request.setAttribute("guides", guides);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/schedule-form.jsp");
            rd.forward(request, response);
            return;
        }

        if ("add".equals(action)) {
            List<Tour> tours = tourDAO.getAllToursForAdmin();
            List<Account> guides = accountDAO.getAccountsByRole("TOUR_GUIDE");
            request.setAttribute("tours", tours);
            request.setAttribute("guides", guides);
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/schedule-form.jsp");
            rd.forward(request, response);
            return;
        }

        List<TourSchedule> schedules = tourDAO.getAllSchedules();
        request.setAttribute("schedules", schedules);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/schedule-list.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");
        if (acc == null || !acc.isAdminOrStaff()) {
            response.sendError(403);
            return;
        }

        TourDAO tourDAO = new TourDAO();
        AccountDAO accountDAO = new AccountDAO();

        String scheduleIdStr = request.getParameter("scheduleId");
        Integer scheduleId = (scheduleIdStr != null && !scheduleIdStr.isEmpty()) ? Integer.parseInt(scheduleIdStr) : null;

        int tourId = Integer.parseInt(request.getParameter("tourId"));
        String guideIdStr = request.getParameter("guideId");
        Integer guideId = (guideIdStr != null && !guideIdStr.trim().isEmpty() && !guideIdStr.equals("0")) ? Integer.parseInt(guideIdStr) : null;
        String departureDate = request.getParameter("departureDate");
        String returnDate = request.getParameter("returnDate");
        String tripStatus = request.getParameter("tripStatus");

        // Xử lý maxSlots tương thích cả maxSlots và maxParticipants từ form
        int maxSlots = 30;
        String maxSlotsStr = request.getParameter("maxSlots");
        if (maxSlotsStr == null || maxSlotsStr.trim().isEmpty()) {
            maxSlotsStr = request.getParameter("maxParticipants");
        }
        if (maxSlotsStr != null && !maxSlotsStr.trim().isEmpty()) {
            try {
                maxSlots = Integer.parseInt(maxSlotsStr.trim());
            } catch (NumberFormatException ignored) {}
        }

        // 1. Kiểm tra tính hợp lệ của ngày
        if (departureDate == null || returnDate == null || departureDate.compareTo(returnDate) > 0) {
            forwardWithError(request, response, "Ngày kết thúc / về không được trước ngày khởi hành!", tourId, guideId, departureDate, returnDate, maxSlots, scheduleId, tripStatus);
            return;
        }

        // 2. Kiểm tra xung đột lịch của Hướng dẫn viên (HDV BẬN)
        if (guideId != null && guideId > 0) {
            TourSchedule conflict = tourDAO.getGuideConflictSchedule(guideId, departureDate, returnDate, scheduleId);
            if (conflict != null) {
                Account g = accountDAO.getAccountById(guideId);
                String gName = g != null ? g.getFullName() : ("Mã #" + guideId);
                String errorMsg = "Không thể xếp lịch! Hướng dẫn viên " + gName + " đã BẬN dẫn tour '" 
                        + conflict.getTourTitle() + "' từ " + conflict.getDepartureDate() + " đến " + conflict.getReturnDate() 
                        + " (Mã lịch #" + conflict.getScheduleId() + "). Vui lòng chọn HDV khác hoặc để trống gán sau!";
                forwardWithError(request, response, errorMsg, tourId, guideId, departureDate, returnDate, maxSlots, scheduleId, tripStatus);
                return;
            }
        }

        // 3. Thực hiện Thêm mới hoặc Cập nhật
        boolean ok;
        if (scheduleId != null && scheduleId > 0) {
            ok = tourDAO.updateSchedule(scheduleId, tourId, guideId, departureDate, returnDate, maxSlots, tripStatus);
            if (ok) session.setAttribute("successMsg", "Cập nhật lịch khởi hành #" + scheduleId + " thành công!");
            else session.setAttribute("errorMsg", "Cập nhật lịch khởi hành thất bại!");
        } else {
            ok = tourDAO.createSchedule(tourId, guideId, departureDate, returnDate, maxSlots);
            if (ok) session.setAttribute("successMsg", "Mở bán đợt khởi hành mới thành công!");
            else session.setAttribute("errorMsg", "Mở đợt khởi hành thất bại!");
        }

        response.sendRedirect(request.getContextPath() + "/admin-schedules");
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response,
                                  String errorMsg, int tourId, Integer guideId,
                                  String departureDate, String returnDate, int maxSlots,
                                  Integer scheduleId, String tripStatus) throws ServletException, IOException {
        TourDAO tourDAO = new TourDAO();
        AccountDAO accountDAO = new AccountDAO();

        request.setAttribute("errorMsg", errorMsg);
        request.setAttribute("formTourId", tourId);
        request.setAttribute("formGuideId", guideId);
        request.setAttribute("formDepartureDate", departureDate);
        request.setAttribute("formReturnDate", returnDate);
        request.setAttribute("formMaxSlots", maxSlots);
        request.setAttribute("formTripStatus", tripStatus);

        if (scheduleId != null && scheduleId > 0) {
            TourSchedule s = tourDAO.getScheduleById(scheduleId);
            request.setAttribute("schedule", s);
        }

        List<Tour> tours = tourDAO.getAllToursForAdmin();
        List<Account> guides = accountDAO.getAccountsByRole("TOUR_GUIDE");
        if (departureDate != null && returnDate != null && !departureDate.isEmpty() && !returnDate.isEmpty()) {
            for (Account g : guides) {
                TourSchedule conf = tourDAO.getGuideConflictSchedule(g.getAccountId(), departureDate, returnDate, scheduleId);
                if (conf != null) {
                    g.setBusy(true);
                    g.setBusyInfo("Bận tour '" + conf.getTourTitle() + "' (" + conf.getDepartureDate() + " - " + conf.getReturnDate() + ")");
                } else {
                    g.setBusy(false);
                }
            }
        }

        request.setAttribute("tours", tours);
        request.setAttribute("guides", guides);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/schedule-form.jsp");
        rd.forward(request, response);
    }
}
