package controller;

import dal.ReviewDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import models.Account;
import models.Review;

public class AdminReviewServlet extends HttpServlet {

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
        ReviewDAO reviewDAO = new ReviewDAO();

        if ("toggle".equals(action)) {
            int reviewId = Integer.parseInt(request.getParameter("id"));
            reviewDAO.toggleReviewVisibility(reviewId);
            response.sendRedirect(request.getContextPath() + "/admin-reviews");
            return;
        }

        List<Review> reviews = reviewDAO.getAllReviews();
        request.setAttribute("reviews", reviews);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/review-list.jsp");
        rd.forward(request, response);
    }
}
