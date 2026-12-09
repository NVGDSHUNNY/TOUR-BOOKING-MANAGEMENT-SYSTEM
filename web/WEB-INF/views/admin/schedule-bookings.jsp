<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Danh Sách Hành Khách Lịch #${schedule.scheduleId} - Admin Portal" />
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
                    <a href="${pageContext.request.contextPath}/admin-schedules" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left"></i> Quay lại Danh sách Lịch khởi hành
                    </a>
                    <h3 class="fw-bold mt-2">Danh Sách Hành Khách Đoàn - Chuyến #${schedule.scheduleId}</h3>
                </div>
            </div>

            <!-- Schedule Info Banner -->
            <div class="card border-0 shadow-sm rounded-4 p-4 mb-4 bg-white">
                <div class="row g-3">
                    <div class="col-md-4">
                        <span class="text-muted small d-block">Tên Tour:</span>
                        <h6 class="fw-bold text-dark mb-0">${schedule.tourTitle}</h6>
                    </div>
                    <div class="col-md-3">
                        <span class="text-muted small d-block">Lịch trình:</span>
                        <strong class="text-primary"><i class="bi bi-calendar3"></i> ${schedule.departureDate}</strong> đến <strong>${schedule.returnDate}</strong>
                    </div>
                    <div class="col-md-3">
                        <span class="text-muted small d-block">Hướng dẫn viên:</span>
                        <strong class="text-dark">${not empty schedule.guideName ? schedule.guideName : 'Chưa phân công'}</strong>
                    </div>
                    <div class="col-md-2">
                        <span class="text-muted small d-block">Sĩ số:</span>
                        <span class="badge bg-primary fs-6">${schedule.bookedSlots} / ${schedule.maxParticipants} Chỗ</span>
                    </div>
                </div>
            </div>

            <!-- Bookings List Table -->
            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="card-header bg-white py-3 px-4 border-bottom">
                    <h5 class="fw-bold mb-0 text-dark">
                        <i class="bi bi-people-fill text-primary me-2"></i> Các Đơn Đặt Chỗ Thuộc Đoàn Này
                    </h5>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">Mã Đơn</th>
                                <th>Người Liên Hệ</th>
                                <th>Số Điện Thoại</th>
                                <th>Email</th>
                                <th>Hành Khách</th>
                                <th>Số Tiền</th>
                                <th>Trạng Thái</th>
                                <th class="pe-4">Ghi Chú</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty bookings}">
                                    <tr>
                                        <td colspan="8" class="text-center py-5 text-muted">Chưa có khách nào đặt chỗ cho chuyến này.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${bookings}" var="b">
                                        <tr>
                                            <td class="ps-4">
                                                <strong class="text-primary">${b.bookingCode}</strong>
                                            </td>
                                            <td class="fw-bold text-dark">${b.contactName}</td>
                                            <td>${b.contactPhone}</td>
                                            <td>${b.contactEmail}</td>
                                            <td>
                                                <span class="badge bg-light text-dark border">
                                                    ${b.adultCount} Lớn <c:if test="${b.childCount > 0}">, ${b.childCount} Trẻ</c:if>
                                                </span>
                                            </td>
                                            <td>
                                                <span class="text-danger fw-bold"><my:currency value="${b.totalPrice}" /></span>
                                            </td>
                                            <td>
                                                <my:statusBadge status="${b.status}" />
                                            </td>
                                            <td class="pe-4 small text-muted">
                                                ${not empty b.specialNotes ? b.specialNotes : '-'}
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
