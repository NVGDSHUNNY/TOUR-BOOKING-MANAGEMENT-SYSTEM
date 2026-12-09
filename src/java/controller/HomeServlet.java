package controller;

import dal.TourDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import models.Category;
import models.Tour;

public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TourDAO tourDAO = new TourDAO();
        List<Category> categories = tourDAO.getAllCategories();
        List<Tour> featuredTours = tourDAO.getTopFeaturedTours(6);

        request.setAttribute("categories", categories);
        request.setAttribute("featuredTours", featuredTours);

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/home.jsp");
        rd.forward(request, response);
    }
}
