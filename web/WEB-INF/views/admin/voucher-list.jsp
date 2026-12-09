<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản Lý Mã Giảm Giá (Vouchers) - Admin Portal" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="vouchers" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1"><i class="bi bi-ticket-perforated-fill text-warning me-2"></i> Quản Lý Mã Giảm Giá & Voucher</h3>
                    <p class="text-muted small mb-0">Thiết lập các chương trình khuyến mãi, mã coupon giảm giá theo tỷ lệ phần trăm (%) cho tour</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin-vouchers?action=add" class="btn btn-primary rounded-pill btn-sm px-3 shadow-sm">
                    <i class="bi bi-plus-lg me-1"></i> Tạo Voucher Mới
                </a>
            </div>

            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">Mã Voucher</th>
                                <th>Loại Giảm Giá</th>
                                <th>Mức Giảm</th>
                                <th>Đơn Tối Thiểu</th>
                                <th>Hiệu Lực</th>
                                <th>Lượt Dùng</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty vouchers}">
                                    <tr>
                                        <td colspan="8" class="text-center py-5 text-muted">Chưa có mã giảm giá nào trong hệ thống.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${vouchers}" var="v">
                                        <tr>
                                            <td class="ps-4">
                                                <span class="badge bg-warning-subtle text-dark border border-warning fw-bold fs-6 px-2 py-1">
                                                    ${v.voucherCode}
                                                </span>
                                                <c:if test="${not empty v.description}">
                                                    <div class="small text-muted text-truncate mt-1" style="max-width: 200px;" title="${v.description}">
                                                        ${v.description}
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <span class="badge bg-info-subtle text-info fw-semibold">
                                                    <i class="bi bi-percent me-1"></i> Theo phần trăm (%)
                                                </span>
                                            </td>
                                            <td>
                                                <strong class="text-danger fs-6">
                                                    <fmt:formatNumber value="${v.discountValue}" pattern="#,##0.#" />%
                                                </strong>
                                                <c:if test="${not empty v.maxDiscountAmount and v.maxDiscountAmount > 0}">
                                                    <div class="small text-muted">
                                                        Tối đa: <my:currency value="${v.maxDiscountAmount}" />
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <my:currency value="${v.minOrderValue}" />
                                            </td>
                                            <td class="small text-muted">
                                                <div><i class="bi bi-clock me-1"></i> ${v.startDate}</div>
                                                <div>đến ${v.endDate}</div>
                                            </td>
                                            <td>
                                                <span class="fw-semibold">${v.usedCount}</span> / <span class="text-muted">${v.usageLimit > 0 ? v.usageLimit : '∞'}</span>
                                            </td>
                                            <td>
                                                <span class="badge ${v.active ? 'bg-success' : 'bg-secondary'}">
                                                    ${v.active ? 'Kích hoạt' : 'Tạm dừng'}
                                                </span>
                                            </td>
                                            <td class="text-end pe-4">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="${pageContext.request.contextPath}/admin-vouchers?action=edit&id=${v.voucherId}" 
                                                       class="btn btn-outline-primary btn-sm rounded-pill px-2 py-1" title="Chỉnh sửa">
                                                        <i class="bi bi-pencil"></i>
                                                    </a>
                                                    <a href="${pageContext.request.contextPath}/admin-vouchers?action=toggle&id=${v.voucherId}" 
                                                       class="btn ${v.active ? 'btn-outline-warning text-dark' : 'btn-outline-success'} btn-sm rounded-pill px-2 py-1"
                                                       title="${v.active ? 'Tạm dừng' : 'Kích hoạt lại'}"
                                                       onclick="return confirm('Bạn có chắc muốn đổi trạng thái voucher này?');">
                                                        <i class="bi ${v.active ? 'bi-pause-circle' : 'bi-play-circle'}"></i>
                                                    </a>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
