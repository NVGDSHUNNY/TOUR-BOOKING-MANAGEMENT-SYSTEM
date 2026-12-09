<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản Lý Lịch Khởi Hành - Admin Portal" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="schedules" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1"><i class="bi bi-calendar-week-fill text-primary me-2"></i> Lịch Khởi Hành & Phân Công HDV</h3>
                    <p class="text-muted small mb-0">Quản lý các đợt khởi hành của tour, kiểm tra sức chứa và gán hướng dẫn viên</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin-schedules?action=add" class="btn btn-primary rounded-pill btn-sm px-3 shadow-sm">
                    <i class="bi bi-plus-lg me-1"></i> Mở Lịch Khởi Hành Mới
                </a>
            </div>

            <c:if test="${not empty sessionScope.successMsg}">
                <div class="alert alert-success alert-dismissible fade show rounded-4 shadow-sm mb-4" role="alert">
                    <i class="bi bi-check-circle-fill me-2"></i>${sessionScope.successMsg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="successMsg" scope="session" />
            </c:if>

            <c:if test="${not empty sessionScope.errorMsg}">
                <div class="alert alert-danger alert-dismissible fade show rounded-4 shadow-sm mb-4" role="alert">
                    <i class="bi bi-exclamation-octagon-fill me-2"></i>${sessionScope.errorMsg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="errorMsg" scope="session" />
            </c:if>

            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">Mã Lịch</th>
                                <th>Chuyến Tour</th>
                                <th>Khởi Hành</th>
                                <th>Ngày Về</th>
                                <th>Hướng Dẫn Viên</th>
                                <th>Chỗ (Đã đặt / Tổng)</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty schedules}">
                                    <tr>
                                        <td colspan="8" class="text-center py-5 text-muted">Chưa có lịch khởi hành nào được thiết lập.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${schedules}" var="s">
                                        <tr>
                                            <td class="ps-4 fw-bold text-muted">#${s.scheduleId}</td>
                                            <td>
                                                <div class="fw-bold text-dark text-truncate" style="max-width: 250px;" title="${s.tourTitle}">
                                                    ${s.tourTitle}
                                                </div>
                                                <span class="small text-muted">Mã tour: #${s.tourId}</span>
                                            </td>
                                            <td>
                                                <span class="badge bg-light text-dark border">
                                                    <i class="bi bi-calendar3 me-1"></i> ${s.departureDate}
                                                </span>
                                            </td>
                                            <td>
                                                <span class="small text-muted">${s.returnDate}</span>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty s.guideName}">
                                                        <span class="badge bg-info-subtle text-info fw-semibold">
                                                            <i class="bi bi-person-badge me-1"></i> ${s.guideName}
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-warning-subtle text-warning border border-warning-subtle">
                                                            <i class="bi bi-exclamation-triangle me-1"></i> Chưa gán HDV
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <div class="progress flex-grow-1" style="height: 6px; width: 60px;">
                                                        <div class="progress-bar ${s.bookedSlots >= s.maxSlots ? 'bg-danger' : 'bg-primary'}" 
                                                             style="width: ${(s.bookedSlots * 100) / (s.maxSlots > 0 ? s.maxSlots : 1)}%"></div>
                                                    </div>
                                                    <span class="small fw-semibold ${s.availableSlots <= 0 ? 'text-danger' : 'text-dark'}">
                                                        ${s.bookedSlots} / ${s.maxSlots}
                                                    </span>
                                                </div>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${s.tripStatus == 'NOT_STARTED'}">
                                                        <span class="badge bg-primary-subtle text-primary border border-primary-subtle">Chưa đi</span>
                                                    </c:when>
                                                    <c:when test="${s.tripStatus == 'IN_PROGRESS'}">
                                                        <span class="badge bg-warning-subtle text-warning border border-warning-subtle">Đang đi</span>
                                                    </c:when>
                                                    <c:when test="${s.tripStatus == 'COMPLETED'}">
                                                        <span class="badge bg-success-subtle text-success border border-success-subtle">Hoàn thành</span>
                                                    </c:when>
                                                    <c:when test="${s.tripStatus == 'CANCELLED'}">
                                                        <span class="badge bg-danger-subtle text-danger border border-danger-subtle">Đã hủy</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <my:statusBadge status="${s.tripStatus}" />
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end pe-4">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="${pageContext.request.contextPath}/admin-schedules?action=bookings&id=${s.scheduleId}" 
                                                       class="btn btn-outline-primary btn-sm rounded-pill px-2 py-1" title="Danh sách hành khách">
                                                        <i class="bi bi-people me-1"></i> Khách
                                                    </a>
                                                    <a href="${pageContext.request.contextPath}/admin-schedules?action=edit&id=${s.scheduleId}" 
                                                       class="btn btn-outline-secondary btn-sm rounded-pill px-2 py-1" title="Chỉnh sửa lịch / Gán lại HDV">
                                                        <i class="bi bi-pencil me-1"></i> Sửa
                                                    </a>
                                                    <c:if test="${s.tripStatus == 'NOT_STARTED'}">
                                                        <a href="${pageContext.request.contextPath}/admin-schedules?action=updateStatus&id=${s.scheduleId}&status=CANCELLED" 
                                                           class="btn btn-outline-danger btn-sm rounded-pill px-2 py-1" title="Hủy chuyến"
                                                           onclick="return confirm('Bạn có chắc muốn hủy lịch khởi hành #${s.scheduleId}?');">
                                                            <i class="bi bi-x-circle"></i>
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
