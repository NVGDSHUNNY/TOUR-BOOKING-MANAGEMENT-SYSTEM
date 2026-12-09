package controller;

import dal.AccountDAO;
import dal.TourDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import models.Account;
import models.Category;
import models.Tour;

public class AdminTourServlet extends HttpServlet {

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

        if ("edit".equals(action)) {
            int tourId = Integer.parseInt(request.getParameter("id"));
            Tour tour = tourDAO.getTourById(tourId);
            List<Category> categories = tourDAO.getAllCategories();
            request.setAttribute("tour", tour);
            request.setAttribute("categories", categories);
            request.setAttribute("action", "edit");
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/tour-form.jsp");
            rd.forward(request, response);
            return;
        }

        if ("add".equals(action)) {
            List<Category> categories = tourDAO.getAllCategories();
            request.setAttribute("categories", categories);
            request.setAttribute("action", "add");
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/tour-form.jsp");
            rd.forward(request, response);
            return;
        }

        if ("toggleStatus".equals(action)) {
            int tourId = Integer.parseInt(request.getParameter("id"));
            tourDAO.toggleTourStatus(tourId);
            response.sendRedirect(request.getContextPath() + "/admin-tours");
            return;
        }

        // Hiển thị danh sách
        List<Tour> tours = tourDAO.getAllToursForAdmin();
        request.setAttribute("tours", tours);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/tour-list.jsp");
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

        String action = request.getParameter("action");
        TourDAO tourDAO = new TourDAO();

        Tour t = new Tour();
        String tourIdStr = request.getParameter("tourId");
        if (tourIdStr != null && !tourIdStr.isEmpty()) {
            t.setTourId(Integer.parseInt(tourIdStr));
        }
        t.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));
        t.setTitle(request.getParameter("title"));
        t.setShortDesc(request.getParameter("shortDesc"));
        t.setItineraryDetail(request.getParameter("itineraryDetail"));
        t.setDepartureLocation(request.getParameter("departureLocation"));
        t.setDestination(request.getParameter("destination"));
        t.setDurationDays(Integer.parseInt(request.getParameter("durationDays")));
        t.setPriceAdult(new BigDecimal(request.getParameter("priceAdult")));
        t.setPriceChild(new BigDecimal(request.getParameter("priceChild")));
        t.setMainImage(request.getParameter("mainImage"));
        t.setHighlights(request.getParameter("highlights"));
        t.setIncludesServices(request.getParameter("includesServices"));
        t.setExcludesServices(request.getParameter("excludesServices"));
        t.setActive(true);

        if ("add".equals(action)) {
            int newId = tourDAO.createTour(t);
            if (newId > 0) {
                request.getSession().setAttribute("successMsg", "Thêm tour thành công!");
            } else {
                request.getSession().setAttribute("errorMsg", "Thêm tour thất bại!");
            }
        } else if ("edit".equals(action)) {
            boolean ok = tourDAO.updateTour(t);
            if (ok) {
                request.getSession().setAttribute("successMsg", "Cập nhật tour thành công!");
            } else {
                request.getSession().setAttribute("errorMsg", "Cập nhật tour thất bại!");
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin-tours");
    }
}
