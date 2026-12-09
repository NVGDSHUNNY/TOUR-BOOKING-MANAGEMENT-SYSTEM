<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản Lý Đơn Đặt Tour - Admin Portal" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="bookings" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1"><i class="bi bi-receipt-cutoff text-primary me-2"></i> Quản Lý Đơn Đặt Tour</h3>
                    <p class="text-muted small mb-0">Theo dõi, duyệt xác nhận thanh toán và điều phối trạng thái đơn tour</p>
                </div>
            </div>

            <!-- Status Filter Tabs -->
            <div class="d-flex flex-wrap gap-2 mb-4">
                <a href="${pageContext.request.contextPath}/admin-bookings" 
                   class="btn btn-sm ${empty param.status ? 'btn-primary' : 'btn-outline-secondary'} rounded-pill px-3">
                    Tất cả (${bookings.size()})
                </a>
                <a href="${pageContext.request.contextPath}/admin-bookings?status=PENDING" 
                   class="btn btn-sm ${param.status == 'PENDING' ? 'btn-warning text-dark fw-bold' : 'btn-outline-warning text-dark'} rounded-pill px-3">
                    Chờ thanh toán (PENDING)
                </a>
                <a href="${pageContext.request.contextPath}/admin-bookings?status=PAID" 
                   class="btn btn-sm ${param.status == 'PAID' ? 'btn-success fw-bold' : 'btn-outline-success'} rounded-pill px-3">
                    Đã thanh toán (PAID)
                </a>
                <a href="${pageContext.request.contextPath}/admin-bookings?status=CONFIRMED" 
                   class="btn btn-sm ${param.status == 'CONFIRMED' ? 'btn-info text-dark fw-bold' : 'btn-outline-info text-dark'} rounded-pill px-3">
                    Đã xác nhận (CONFIRMED)
                </a>
                <a href="${pageContext.request.contextPath}/admin-bookings?status=COMPLETED" 
                   class="btn btn-sm ${param.status == 'COMPLETED' ? 'btn-secondary text-white' : 'btn-outline-secondary'} rounded-pill px-3">
                    Hoàn thành (COMPLETED)
                </a>
                <a href="${pageContext.request.contextPath}/admin-bookings?status=CANCELLED" 
                   class="btn btn-sm ${param.status == 'CANCELLED' ? 'btn-danger' : 'btn-outline-danger'} rounded-pill px-3">
                    Đã hủy (CANCELLED)
                </a>
            </div>

            <!-- Bookings Table -->
            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">Mã Đơn</th>
                                <th>Khách Hàng</th>
                                <th>Chuyến Tour</th>
                                <th>Ngày Đi</th>
                                <th>Vé (Lớn / Trẻ)</th>
                                <th>Tổng Tiền</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty bookings}">
                                    <tr>
                                        <td colspan="8" class="text-center py-5 text-muted">Không có đơn đặt tour nào theo bộ lọc này.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${bookings}" var="b">
                                        <tr>
                                            <td class="ps-4">
                                                <strong class="text-primary">${b.bookingCode}</strong>
                                                <div class="text-muted" style="font-size: 11px;">${b.bookingDate}</div>
                                            </td>
                                            <td>
                                                <div class="fw-bold text-dark">${b.contactName}</div>
                                                <div class="small text-muted">${b.contactPhone}</div>
                                            </td>
                                            <td>
                                                <div class="text-truncate" style="max-width: 200px;" title="${b.tourTitle}">
                                                    ${b.tourTitle}
                                                </div>
                                            </td>
                                            <td>
                                                <span class="small text-muted">${b.departureDate}</span>
                                            </td>
                                            <td>
                                                <span class="small">${b.adultCount} NL <c:if test="${b.childCount > 0}">+ ${b.childCount} TE</c:if></span>
                                            </td>
                                            <td>
                                                <span class="text-danger fw-bold"><my:currency value="${b.totalPrice}" /></span>
                                            </td>
                                            <td>
                                                <my:statusBadge status="${b.status}" />
                                            </td>
                                            <td class="text-end pe-4">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="${pageContext.request.contextPath}/admin-bookings?action=detail&code=${b.bookingCode}" 
                                                       class="btn btn-outline-primary btn-sm rounded-pill px-2 py-1" title="Xem chi tiết">
                                                        <i class="bi bi-eye"></i>
                                                    </a>
                                                    
                                                    <!-- Quick status actions -->
                                                    <c:if test="${b.status == 'PAID' || b.status == 'PENDING'}">
                                                        <a href="${pageContext.request.contextPath}/admin-bookings?action=updateStatus&code=${b.bookingCode}&status=CONFIRMED" 
                                                           class="btn btn-outline-success btn-sm rounded-pill px-2 py-1" title="Duyệt đơn đặt tour">
                                                            <i class="bi bi-check2"></i> Duyệt
                                                        </a>
                                                    </c:if>

                                                    <c:if test="${b.status == 'CONFIRMED'}">
                                                        <a href="${pageContext.request.contextPath}/admin-bookings?action=updateStatus&code=${b.bookingCode}&status=COMPLETED" 
                                                           class="btn btn-outline-primary btn-sm rounded-pill px-2 py-1" title="Hoàn thành tour">
                                                            <i class="bi bi-flag"></i> Xong
                                                        </a>
                                                    </c:if>

                                                    <c:if test="${b.status != 'CANCELLED' && b.status != 'COMPLETED'}">
                                                        <a href="${pageContext.request.contextPath}/admin-bookings?action=updateStatus&code=${b.bookingCode}&status=CANCELLED" 
                                                           class="btn btn-outline-danger btn-sm rounded-pill px-2 py-1" title="Hủy đơn"
                                                           onclick="return confirm('Bạn có chắc muốn hủy đơn tour này?');">
                                                            <i class="bi bi-x-lg"></i>
                                                        </a>
                                                    </c:if>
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
