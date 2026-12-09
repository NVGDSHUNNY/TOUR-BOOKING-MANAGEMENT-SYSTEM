package controller;

import dal.VoucherDAO;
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
import models.Voucher;

public class AdminVoucherServlet extends HttpServlet {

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
        VoucherDAO voucherDAO = new VoucherDAO();

        if ("edit".equals(action)) {
            int voucherId = Integer.parseInt(request.getParameter("id"));
            Voucher voucher = voucherDAO.getVoucherById(voucherId);
            request.setAttribute("voucher", voucher);
            request.setAttribute("action", "edit");
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/voucher-form.jsp");
            rd.forward(request, response);
            return;
        }

        if ("add".equals(action)) {
            request.setAttribute("action", "add");
            RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/voucher-form.jsp");
            rd.forward(request, response);
            return;
        }

        if ("toggle".equals(action)) {
            int voucherId = Integer.parseInt(request.getParameter("id"));
            voucherDAO.toggleVoucherStatus(voucherId);
            response.sendRedirect(request.getContextPath() + "/admin-vouchers");
            return;
        }

        List<Voucher> vouchers = voucherDAO.getAllVouchers();
        request.setAttribute("vouchers", vouchers);
        RequestDispatcher rd = request.getRequestDispatcher("WEB-INF/views/admin/voucher-list.jsp");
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
        VoucherDAO voucherDAO = new VoucherDAO();

        Voucher v = new Voucher();
        String voucherIdStr = request.getParameter("voucherId");
        if (voucherIdStr != null && !voucherIdStr.isEmpty()) {
            v.setVoucherId(Integer.parseInt(voucherIdStr));
        }

        String code = request.getParameter("voucherCode");
        if (code == null || code.trim().isEmpty()) {
            code = request.getParameter("code");
        }
        v.setCode(code != null ? code.trim().toUpperCase() : "");

        String desc = request.getParameter("description");
        v.setDescription(desc != null ? desc.trim() : "");

        // Luôn luôn là PERCENT (%)
        v.setDiscountType("PERCENT");

        String discValStr = request.getParameter("discountValue");
        v.setDiscountValue(discValStr != null && !discValStr.trim().isEmpty() ? new BigDecimal(discValStr.trim()) : BigDecimal.TEN);

        String minOrderStr = request.getParameter("minOrderValue");
        v.setMinOrderValue(minOrderStr != null && !minOrderStr.trim().isEmpty() ? new BigDecimal(minOrderStr.trim()) : BigDecimal.ZERO);

        String maxDiscountStr = request.getParameter("maxDiscountAmount");
        if (maxDiscountStr == null || maxDiscountStr.trim().isEmpty()) {
            maxDiscountStr = request.getParameter("maxDiscount");
        }
        if (maxDiscountStr != null && !maxDiscountStr.trim().isEmpty()) {
            v.setMaxDiscount(new BigDecimal(maxDiscountStr.trim()));
        } else {
            v.setMaxDiscount(null);
        }

        String usageLimitStr = request.getParameter("usageLimit");
        v.setUsageLimit(usageLimitStr != null && !usageLimitStr.trim().isEmpty() ? Integer.parseInt(usageLimitStr.trim()) : 100);

        v.setStartDate(request.getParameter("startDate"));
        v.setEndDate(request.getParameter("endDate"));
        v.setActive(true);

        if ("add".equals(action)) {
            boolean ok = voucherDAO.createVoucher(v);
            if (ok) request.getSession().setAttribute("successMsg", "Thêm voucher thành công!");
            else request.getSession().setAttribute("errorMsg", "Thêm voucher thất bại! (Mã có thể đã tồn tại)");
        } else if ("edit".equals(action)) {
            boolean ok = voucherDAO.updateVoucher(v);
            if (ok) request.getSession().setAttribute("successMsg", "Cập nhật voucher thành công!");
            else request.getSession().setAttribute("errorMsg", "Cập nhật voucher thất bại!");
        }

        response.sendRedirect(request.getContextPath() + "/admin-vouchers");
    }
}
