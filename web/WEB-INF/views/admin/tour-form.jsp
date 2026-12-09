<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="${action == 'edit' ? 'Chỉnh Sửa Tour' : 'Thêm Tour Mới'} - Admin Portal" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="tours" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <a href="${pageContext.request.contextPath}/admin-tours" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left"></i> Quay lại Danh sách Tour
                    </a>
                    <h3 class="fw-bold mt-2">${action == 'edit' ? 'Chỉnh Sửa Thông Tin Tour' : 'Thêm Chuyến Tour Mới'}</h3>
                </div>
            </div>

            <div class="card border-0 shadow-sm rounded-4 p-4 p-md-5 bg-white" style="max-width: 900px;">
                <form action="${pageContext.request.contextPath}/admin-tours" method="POST">
                    <input type="hidden" name="action" value="${action}">
                    <c:if test="${action == 'edit'}">
                        <input type="hidden" name="tourId" value="${tour.tourId}">
                    </c:if>

                    <div class="row g-3 mb-3">
                        <div class="col-md-8">
                            <label class="form-label small fw-semibold">Tên Tour Du Lịch <span class="text-danger">*</span></label>
                            <input type="text" name="title" class="form-control" placeholder="VD: Tour Đà Nẵng - Bà Nà Hills 3N2Đ" value="${tour.title}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Danh Mục <span class="text-danger">*</span></label>
                            <select name="categoryId" class="form-select" required>
                                <c:forEach items="${categories}" var="c">
                                    <option value="${c.categoryId}" ${tour != null && tour.categoryId == c.categoryId ? 'selected' : ''}>
                                        ${c.categoryName}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Nơi khởi hành <span class="text-danger">*</span></label>
                            <input type="text" name="departureLocation" class="form-control" placeholder="Hà Nội, TP.HCM..." value="${tour.departureLocation}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Điểm đến <span class="text-danger">*</span></label>
                            <input type="text" name="destination" class="form-control" placeholder="Đà Nẵng, Phú Quốc..." value="${tour.destination}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Thời lượng (Số ngày) <span class="text-danger">*</span></label>
                            <input type="number" name="durationDays" class="form-control" min="1" max="30" value="${tour != null ? tour.durationDays : 3}" required>
                        </div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Giá người lớn (VNĐ) <span class="text-danger">*</span></label>
                            <input type="number" name="priceAdult" class="form-control" step="10000" min="0" value="${tour != null ? tour.priceAdult : 3000000}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Giá trẻ em (VNĐ) <span class="text-danger">*</span></label>
                            <input type="number" name="priceChild" class="form-control" step="10000" min="0" value="${tour != null ? tour.priceChild : 2000000}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Số khách tối đa mỗi chuyến</label>
                            <input type="number" name="maxParticipants" class="form-control" min="1" max="100" value="${tour != null ? tour.maxParticipants : 30}">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small fw-semibold">URL Hình Ảnh Đại Diện <span class="text-danger">*</span></label>
                        <input type="url" name="mainImage" class="form-control" placeholder="https://images.unsplash.com/photo-..." value="${tour.mainImage}" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Mô Tả Ngắn (Highlights) <span class="text-danger">*</span></label>
                        <textarea name="shortDesc" class="form-control" rows="2" placeholder="Tóm tắt điểm nhấn đặc sắc của chuyến đi..." required>${tour.shortDesc}</textarea>
                    </div>

                    <div class="mb-4">
                        <label class="form-label small fw-semibold">Lịch Trình Chi Tiết</label>
                        <textarea name="itineraryDetail" class="form-control" rows="6" placeholder="Ngày 1: ...&#10;Ngày 2: ...&#10;Ngày 3: ...">${tour.itineraryDetail}</textarea>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary rounded-pill px-4 fw-semibold shadow-sm">
                            <i class="bi bi-check2 me-1"></i> ${action == 'edit' ? 'Lưu Cập Nhật Tour' : 'Thêm Tour Mới'}
                        </button>
                        <a href="${pageContext.request.contextPath}/admin-tours" class="btn btn-outline-secondary rounded-pill px-4">
                            Hủy bỏ
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
