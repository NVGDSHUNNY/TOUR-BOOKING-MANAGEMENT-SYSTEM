<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản Lý Tour Du Lịch - Admin Portal" />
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
                    <h3 class="fw-bold mb-1"><i class="bi bi-geo-alt-fill text-primary me-2"></i> Quản Lý Danh Sách Tour</h3>
                    <p class="text-muted small mb-0">Quản lý các chương trình tour, danh mục, giá vé và trạng thái hiển thị</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin-tours?action=add" class="btn btn-primary rounded-pill btn-sm px-3 shadow-sm">
                    <i class="bi bi-plus-lg me-1"></i> Thêm Chuyến Tour Mới
                </a>
            </div>

            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">ID</th>
                                <th>Hình Ảnh</th>
                                <th>Tên Tour Du Lịch</th>
                                <th>Điểm Đến</th>
                                <th>Thời Lượng</th>
                                <th>Giá Người Lớn</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty tours}">
                                    <tr>
                                        <td colspan="8" class="text-center py-5 text-muted">Chưa có chuyến tour nào trong hệ thống.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${tours}" var="t">
                                        <tr>
                                            <td class="ps-4 fw-bold text-muted">#${t.tourId}</td>
                                            <td>
                                                <img src="${t.mainImage}" class="rounded-3 shadow-xs" style="width: 70px; height: 48px; object-fit: cover;" alt="${t.title}" onerror="this.src='https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=200';">
                                            </td>
                                            <td>
                                                <div class="fw-bold text-dark text-truncate" style="max-width: 280px;" title="${t.title}">
                                                    ${t.title}
                                                </div>
                                                <div class="small text-muted">Khởi hành: ${t.departureLocation}</div>
                                            </td>
                                            <td>
                                                <span class="badge bg-light text-dark border"><i class="bi bi-pin-map text-danger"></i> ${t.destination}</span>
                                            </td>
                                            <td>${t.durationDays} Ngày</td>
                                            <td>
                                                <span class="text-danger fw-bold"><my:currency value="${t.priceAdult}" /></span>
                                            </td>
                                            <td>
                                                <span class="badge ${t.active ? 'bg-success' : 'bg-secondary'}">
                                                    ${t.active ? 'Đang mở' : 'Tạm ẩn'}
                                                </span>
                                            </td>
                                            <td class="text-end pe-4">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="${pageContext.request.contextPath}/admin-tours?action=edit&id=${t.tourId}" 
                                                       class="btn btn-outline-primary btn-sm rounded-pill px-2 py-1" title="Chỉnh sửa">
                                                        <i class="bi bi-pencil"></i>
                                                    </a>
                                                    <a href="${pageContext.request.contextPath}/admin-tours?action=toggleStatus&id=${t.tourId}" 
                                                       class="btn ${t.active ? 'btn-outline-warning text-dark' : 'btn-outline-success'} btn-sm rounded-pill px-2 py-1" 
                                                       title="${t.active ? 'Tạm ẩn' : 'Mở lại'}"
                                                       onclick="return confirm('Bạn có chắc muốn đổi trạng thái tour này?');">
                                                        <i class="bi ${t.active ? 'bi-eye-slash' : 'bi-eye'}"></i>
                                                    </a>
                                                    <a href="${pageContext.request.contextPath}/tour-detail?id=${t.tourId}" target="_blank"
                                                       class="btn btn-outline-secondary btn-sm rounded-pill px-2 py-1" title="Xem trên web">
                                                        <i class="bi bi-box-arrow-up-right"></i>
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
