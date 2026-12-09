package controller;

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

public class GuideScheduleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("account");

        if (acc == null || !acc.isTourGuide()) {
            response.sendError(403);
            return;
        }

        TourDAO tourDAO = new TourDAO();
        List<TourSchedule> schedules = tourDAO.getSchedulesByGuideId(acc.getAccountId());

        String action = request.getParameter("action");
        if ("bookings".equals(action)) {
            int scheduleId = Integer.parseInt(request.getParameter("id"));
            TourSchedule schedule = tourDAO.getScheduleById(scheduleId);
            if (schedule != null && schedule.getGuideId() != null
                    && schedule.getGuideId() == acc.getAccountId()) {
                dal.BookingDAO bookingDAO = new dal.BookingDAO();
                List<Booking> bookings = bookingDAO.getBookingsByScheduleId(scheduleId);
                request.setAttribute("schedule", schedule);
                request.setAttribute("bookings", bookings);
                RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/guide/schedule-bookings.jsp");
                rd.forward(request, response);
                return;
            }
        }

        request.setAttribute("schedules", schedules);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/guide/schedule-list.jsp");
        rd.forward(request, response);
    }
}
