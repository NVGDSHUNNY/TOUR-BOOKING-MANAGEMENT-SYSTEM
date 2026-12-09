<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="my" uri="/WEB-INF/tlds/mytags" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản Lý Đánh Giá Khách Hàng - Admin Portal" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="reviews" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1"><i class="bi bi-star-half text-warning me-2"></i> Kiểm Duyệt & Quản Lý Đánh Giá</h3>
                    <p class="text-muted small mb-0">Xem phản hồi thực tế từ khách hàng sau chuyến đi và kiểm soát hiển thị công khai</p>
                </div>
            </div>

            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">ID</th>
                                <th>Chuyến Tour</th>
                                <th>Khách Hàng</th>
                                <th>Đánh Giá Tour</th>
                                <th>Đánh Giá HDV</th>
                                <th>Nội Dung Nhận Xét</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty reviews}">
                                    <tr>
                                        <td colspan="8" class="text-center py-5 text-muted">Chưa có đánh giá nào từ khách hàng.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${reviews}" var="r">
                                        <tr>
                                            <td class="ps-4 fw-bold text-muted">#${r.reviewId}</td>
                                            <td>
                                                <div class="fw-bold text-dark text-truncate" style="max-width: 220px;" title="${r.tourTitle}">
                                                    ${r.tourTitle}
                                                </div>
                                            </td>
                                            <td>
                                                <div class="fw-semibold text-dark">${r.userName}</div>
                                            </td>
                                            <td>
                                                <my:stars rating="${r.rating}" />
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.guideRating != null}">
                                                        <span class="badge bg-info-subtle text-info fw-bold">${r.guideRating} / 5</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-muted small">-</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="small text-secondary" style="max-width: 280px;">
                                                    "${r.comment}"
                                                </div>
                                            </td>
                                            <td>
                                                <span class="badge ${r.visible ? 'bg-success' : 'bg-secondary'}">
                                                    ${r.visible ? 'Hiển thị' : 'Đã ẩn'}
                                                </span>
                                            </td>
                                            <td class="text-end pe-4">
                                                <a href="${pageContext.request.contextPath}/admin-reviews?action=toggle&id=${r.reviewId}" 
                                                   class="btn ${r.visible ? 'btn-outline-warning text-dark' : 'btn-outline-success'} btn-sm rounded-pill px-3 py-1"
                                                   onclick="return confirm('Bạn có chắc muốn đổi hiển thị đánh giá này?');">
                                                    <i class="bi ${r.visible ? 'bi-eye-slash' : 'bi-eye'} me-1"></i> ${r.visible ? 'Ẩn' : 'Hiện'}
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
