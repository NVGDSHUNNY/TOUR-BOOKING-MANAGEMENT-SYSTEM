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

public class TourListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TourDAO tourDAO = new TourDAO();

        String keyword = request.getParameter("keyword");
        String categoryIdStr = request.getParameter("categoryId");
        String priceRange = request.getParameter("priceRange");
        String minPriceStr = request.getParameter("minPrice");
        String maxPriceStr = request.getParameter("maxPrice");
        String sortBy = request.getParameter("sortBy");

        int categoryId = 0;
        try {
            if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
                categoryId = Integer.parseInt(categoryIdStr);
            }
        } catch (NumberFormatException ignored) {}

        Double minPrice = null;
        try {
            if (minPriceStr != null && !minPriceStr.trim().isEmpty()) {
                minPrice = Double.parseDouble(minPriceStr.trim().replaceAll("[,.\\s]", ""));
            }
        } catch (NumberFormatException ignored) {}

        Double maxPrice = null;
        try {
            if (maxPriceStr != null && !maxPriceStr.trim().isEmpty()) {
                maxPrice = Double.parseDouble(maxPriceStr.trim().replaceAll("[,.\\s]", ""));
            }
        } catch (NumberFormatException ignored) {}

        List<Tour> tours = tourDAO.searchTours(keyword, categoryId, priceRange, minPrice, maxPrice, sortBy);
        List<Category> categories = tourDAO.getAllCategories();

        request.setAttribute("tours", tours);
        request.setAttribute("categories", categories);
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedPriceRange", priceRange);
        request.setAttribute("minPrice", minPriceStr);
        request.setAttribute("maxPrice", maxPriceStr);
        request.setAttribute("selectedSortBy", sortBy);
        request.setAttribute("totalTours", tours.size());

        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/client/tour-list.jsp");
        rd.forward(request, response);
    }
}
