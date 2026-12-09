package controller;

import dal.BookingDAO;
import dal.TourDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import models.Account;
import models.Tour;
import models.TourSchedule;

public class TourDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/tours");
            return;
        }

        try {
            int tourId = Integer.parseInt(idStr);
            TourDAO tourDAO = new TourDAO();
            Tour tour = tourDAO.getTourById(tourId);

            if (tour == null) {
                response.sendRedirect(request.getContextPath() + "/tours");
                return;
            }

            // Lấy lịch khởi hành còn slot
            java.util.List<TourSchedule> schedules = tourDAO.getSchedulesByTourId(tourId);

            // Lấy đánh giá của tour
            dal.ReviewDAO reviewDAO = new dal.ReviewDAO();
            java.util.List<models.Review> reviews = reviewDAO.getReviewsByTourId(tourId);
            models.RatingSummary ratingSummary = reviewDAO.getRatingSummaryByTour(tourId);

            // Lấy tour liên quan (cùng danh mục)
            java.util.List<Tour> relatedTours = tourDAO.searchTours(null, tour.getCategoryId(), null, null);
            relatedTours.removeIf(t -> t.getTourId() == tourId);
            if (relatedTours.size() > 3) relatedTours = relatedTours.subList(0, 3);

            request.setAttribute("tour", tour);
            request.setAttribute("schedules", schedules);
            request.setAttribute("reviews", reviews);
            request.setAttribute("ratingSummary", ratingSummary);
            request.setAttribute("relatedTours", relatedTours);

            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/tour-detail.jsp");
            rd.forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/tours");
        }
    }
}
