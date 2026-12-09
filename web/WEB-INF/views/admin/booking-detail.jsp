<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Chi Tiết Đơn Đặt Tour #${booking.bookingCode} - Admin Portal" />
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
                    <a href="${pageContext.request.contextPath}/admin-bookings" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left"></i> Quay lại Danh sách Đơn tour
                    </a>
                    <h3 class="fw-bold mt-2">Chi Tiết Đơn Tour: <span class="text-primary">${booking.bookingCode}</span></h3>
                </div>
                <div>
                    <my:statusBadge status="${booking.status}" />
                </div>
            </div>

            <div class="row g-4">
                <!-- Thông tin khách hàng & Chuyến đi -->
                <div class="col-lg-7">
                    <!-- Tour Info Card -->
                    <div class="card border-0 shadow-sm rounded-4 p-4 mb-4 bg-white">
                        <h5 class="fw-bold text-dark mb-3 pb-2 border-bottom">
                            <i class="bi bi-geo-alt-fill text-danger me-2"></i> Thông Tin Chuyến Tour
                        </h5>
                        <div class="mb-3">
                            <span class="small text-muted d-block">Tên tour du lịch:</span>
                            <h6 class="fw-bold text-dark mb-0">${booking.tourTitle}</h6>
                        </div>
                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <span class="small text-muted d-block">Ngày khởi hành:</span>
                                <strong class="text-primary"><i class="bi bi-calendar3"></i> ${booking.departureDate}</strong>
                            </div>
                            <div class="col-6">
                                <span class="small text-muted d-block">Ngày đặt vé:</span>
                                <strong class="text-dark">${booking.bookingDate}</strong>
                            </div>
                        </div>
                        <div class="row g-2">
                            <div class="col-6">
                                <span class="small text-muted d-block">Số lượng vé:</span>
                                <strong class="text-dark">${booking.adultCount} Người lớn <c:if test="${booking.childCount > 0}">, ${booking.childCount} Trẻ em</c:if></strong>
                            </div>
                            <div class="col-6">
                                <span class="small text-muted d-block">Mã lịch trình:</span>
                                <strong class="text-dark">#${booking.scheduleId}</strong>
                            </div>
                        </div>
                    </div>

                    <!-- Contact & Notes Card -->
                    <div class="card border-0 shadow-sm rounded-4 p-4 bg-white">
                        <h5 class="fw-bold text-dark mb-3 pb-2 border-bottom">
                            <i class="bi bi-person-lines-fill text-primary me-2"></i> Người Đặt / Liên Hệ
                        </h5>
                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <span class="small text-muted d-block">Họ và tên:</span>
                                <strong class="text-dark">${booking.contactName}</strong>
                            </div>
                            <div class="col-md-6">
                                <span class="small text-muted d-block">Số điện thoại:</span>
                                <strong class="text-dark">${booking.contactPhone}</strong>
                            </div>
                            <div class="col-12">
                                <span class="small text-muted d-block">Email liên hệ:</span>
                                <strong class="text-dark">${booking.contactEmail}</strong>
                            </div>
                        </div>
                        <div class="p-3 bg-light rounded-3">
                            <span class="small text-muted d-block fw-semibold mb-1">Yêu cầu đặc biệt từ khách:</span>
                            <p class="mb-0 small text-dark">${not empty booking.specialNotes ? booking.specialNotes : 'Không có yêu cầu đặc biệt nào.'}</p>
                        </div>
                    </div>
                </div>

                <!-- Thanh toán & Cập nhật trạng thái -->
                <div class="col-lg-5">
                    <!-- Billing Summary Card -->
                    <div class="card border-0 shadow-sm rounded-4 p-4 mb-4 bg-white">
                        <h5 class="fw-bold text-dark mb-3 pb-2 border-bottom">
                            <i class="bi bi-cash-stack text-success me-2"></i> Thanh Toán & Doanh Thu
                        </h5>

                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted">Giá gốc tạm tính:</span>
                            <span class="fw-semibold text-dark"><my:currency value="${booking.originalPrice}" /></span>
                        </div>

                        <c:if test="${booking.discountAmount > 0}">
                            <div class="d-flex justify-content-between mb-2 text-success">
                                <span>Giảm giá voucher:</span>
                                <span class="fw-semibold">-<my:currency value="${booking.discountAmount}" /></span>
                            </div>
                        </c:if>

                        <hr>

                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <span class="fs-6 fw-bold">Tổng Giá Trị Đơn:</span>
                            <span class="fs-4 fw-bold text-danger"><my:currency value="${booking.totalPrice}" /></span>
                        </div>
                    </div>

                    <!-- Update Status Box -->
                    <div class="card border-0 shadow-sm rounded-4 p-4 bg-white">
                        <h5 class="fw-bold text-dark mb-3 pb-2 border-bottom">
                            <i class="bi bi-toggles text-warning me-2"></i> Chuyển Đổi Trạng Thái
                        </h5>

                        <form action="${pageContext.request.contextPath}/admin-bookings" method="GET">
                            <input type="hidden" name="action" value="updateStatus">
                            <input type="hidden" name="code" value="${booking.bookingCode}">

                            <div class="mb-3">
                                <label class="form-label small fw-semibold">Chọn trạng thái mới</label>
                                <select name="status" class="form-select">
                                    <option value="PENDING" ${booking.status == 'PENDING' ? 'selected' : ''}>PENDING - Chờ duyệt / Chờ thanh toán</option>
                                    <option value="PAID" ${booking.status == 'PAID' ? 'selected' : ''}>PAID - Đã thanh toán</option>
                                    <option value="CONFIRMED" ${booking.status == 'CONFIRMED' ? 'selected' : ''}>CONFIRMED - Đã duyệt (Xác nhận giữ chỗ)</option>
                                    <option value="COMPLETED" ${booking.status == 'COMPLETED' ? 'selected' : ''}>COMPLETED - Chuyến đi hoàn tất</option>
                                    <option value="CANCELLED" ${booking.status == 'CANCELLED' ? 'selected' : ''}>CANCELLED - Đã hủy</option>
                                </select>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 rounded-pill fw-semibold shadow-sm"
                                    onclick="return confirm('Bạn có chắc muốn cập nhật trạng thái đơn này?');">
                                <i class="bi bi-arrow-repeat me-1"></i> Cập Nhật Trạng Thái
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
