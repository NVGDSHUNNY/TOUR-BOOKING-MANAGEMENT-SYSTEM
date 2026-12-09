<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Bảng Điều Khiển Quản Trị - VietTravel" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="dashboard" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1">Tổng Quan Hệ Thống</h3>
                    <p class="text-muted small mb-0">Thống kê doanh thu, đơn đặt tour và hoạt động kinh doanh trực tuyến</p>
                </div>
                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/admin-tours?action=add" class="btn btn-primary btn-sm rounded-pill px-3 shadow-sm">
                        <i class="bi bi-plus-lg me-1"></i> Thêm Tour Mới
                    </a>
                    <a href="${pageContext.request.contextPath}/admin-schedules?action=add" class="btn btn-warning btn-sm rounded-pill px-3 fw-semibold shadow-sm">
                        <i class="bi bi-calendar-plus me-1"></i> Mở Lịch Khởi Hành
                    </a>
                </div>
            </div>

            <!-- KPI Metric Cards -->
            <div class="row g-3 mb-4">
                <!-- Revenue -->
                <div class="col-sm-6 col-xl-3">
                    <div class="card border-0 shadow-sm rounded-4 p-3 bg-white h-100">
                        <div class="d-flex align-items-center">
                            <div class="rounded-circle bg-success-subtle text-success p-3 me-3">
                                <i class="bi bi-cash-stack fs-3"></i>
                            </div>
                            <div>
                                <span class="text-muted small d-block">Tổng Doanh Thu</span>
                                <h4 class="fw-bold text-success mb-0">
                                    <my:currency value="${revenue}" />
                                </h4>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Bookings -->
                <div class="col-sm-6 col-xl-3">
                    <div class="card border-0 shadow-sm rounded-4 p-3 bg-white h-100">
                        <div class="d-flex align-items-center">
                            <div class="rounded-circle bg-primary-subtle text-primary p-3 me-3">
                                <i class="bi bi-receipt-cutoff fs-3"></i>
                            </div>
                            <div>
                                <span class="text-muted small d-block">Tổng Đơn Đặt Tour</span>
                                <h4 class="fw-bold text-dark mb-0">${totalBookings}</h4>
                                <div class="small text-muted" style="font-size: 11px;">
                                    <span class="text-success fw-bold">${paidBookings} Đã thanh toán</span> | <span class="text-warning fw-bold">${pendingBookings} Chờ</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Tours -->
                <div class="col-sm-6 col-xl-3">
                    <div class="card border-0 shadow-sm rounded-4 p-3 bg-white h-100">
                        <div class="d-flex align-items-center">
                            <div class="rounded-circle bg-info-subtle text-info p-3 me-3">
                                <i class="bi bi-geo-alt-fill fs-3"></i>
                            </div>
                            <div>
                                <span class="text-muted small d-block">Tour Đang Mở Bán</span>
                                <h4 class="fw-bold text-dark mb-0">${totalTours}</h4>
                                <div class="small text-muted" style="font-size: 11px;">Khắp 3 miền Việt Nam</div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Customers & Guides -->
                <div class="col-sm-6 col-xl-3">
                    <div class="card border-0 shadow-sm rounded-4 p-3 bg-white h-100">
                        <div class="d-flex align-items-center">
                            <div class="rounded-circle bg-warning-subtle text-warning p-3 me-3">
                                <i class="bi bi-people-fill fs-3"></i>
                            </div>
                            <div>
                                <span class="text-muted small d-block">Khách Hàng & HDV</span>
                                <h4 class="fw-bold text-dark mb-0">${totalCustomers}</h4>
                                <div class="small text-muted" style="font-size: 11px;">${totalGuides} Hướng dẫn viên</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Recent Bookings Table -->
            <div class="card border-0 shadow-sm rounded-4 overflow-hidden mb-4 bg-white">
                <div class="card-header bg-white py-3 px-4 d-flex justify-content-between align-items-center border-bottom">
                    <h5 class="fw-bold mb-0 text-dark">
                        <i class="bi bi-clock-history text-primary me-2"></i> Đơn Đặt Tour Gần Đây
                    </h5>
                    <a href="${pageContext.request.contextPath}/admin-bookings" class="btn btn-outline-primary btn-sm rounded-pill px-3">
                        Xem tất cả đơn <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">Mã Đơn</th>
                                <th>Khách Hàng</th>
                                <th>Chuyến Tour</th>
                                <th>Khởi Hành</th>
                                <th>Số Tiền</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty recentBookings}">
                                    <tr>
                                        <td colspan="7" class="text-center py-4 text-muted">Chưa có dữ liệu đặt tour nào.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${recentBookings}" var="b">
                                        <tr>
                                            <td class="ps-4">
                                                <strong class="text-primary">${b.bookingCode}</strong>
                                                <div class="text-muted" style="font-size: 11px;">${b.bookingDate}</div>
                                            </td>
                                            <td>
                                                <div class="fw-semibold text-dark">${b.contactName}</div>
                                                <div class="small text-muted">${b.contactPhone}</div>
                                            </td>
                                            <td>
                                                <div class="text-truncate" style="max-width: 220px;" title="${b.tourTitle}">
                                                    ${b.tourTitle}
                                                </div>
                                            </td>
                                            <td>
                                                <span class="small text-muted"><i class="bi bi-calendar3"></i> ${b.departureDate}</span>
                                            </td>
                                            <td>
                                                <span class="fw-bold text-danger"><my:currency value="${b.totalPrice}" /></span>
                                            </td>
                                            <td>
                                                <my:statusBadge status="${b.status}" />
                                            </td>
                                            <td class="text-end pe-4">
                                                <a href="${pageContext.request.contextPath}/admin-bookings?action=detail&code=${b.bookingCode}" 
                                                   class="btn btn-outline-secondary btn-sm rounded-pill px-2 py-1" title="Chi tiết đơn">
                                                    <i class="bi bi-eye"></i>
                                                </a>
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
