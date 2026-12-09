<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Quản Lý Người Dùng & Phân Quyền - Admin Portal" />
</jsp:include>

<div class="container-fluid p-0">
    <div class="row g-0">
        <!-- Sidebar -->
        <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp">
            <jsp:param name="active" value="users" />
        </jsp:include>

        <!-- Main Content -->
        <div class="col-md-9 col-lg-10 p-4 bg-light min-vh-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1"><i class="bi bi-people-fill text-primary me-2"></i> Quản Lý Tài Khoản & Phân Quyền</h3>
                    <p class="text-muted small mb-0">Quản lý tài khoản Admin, Nhân viên, Hướng dẫn viên và Khách hàng</p>
                </div>
                <button type="button" class="btn btn-primary rounded-pill btn-sm px-3 shadow-sm" data-bs-toggle="modal" data-bs-target="#addUserModal">
                    <i class="bi bi-person-plus-fill me-1"></i> Tạo Tài Khoản Mới
                </button>
            </div>

            <!-- Role Filter Pills -->
            <div class="d-flex flex-wrap gap-2 mb-4">
                <a href="${pageContext.request.contextPath}/admin-users" 
                   class="btn btn-sm ${empty filterRole ? 'btn-primary' : 'btn-outline-secondary'} rounded-pill px-3">
                    Tất cả người dùng
                </a>
                <a href="${pageContext.request.contextPath}/admin-users?role=ADMIN" 
                   class="btn btn-sm ${filterRole == 'ADMIN' ? 'btn-danger' : 'btn-outline-danger'} rounded-pill px-3">
                    Admin
                </a>
                <a href="${pageContext.request.contextPath}/admin-users?role=STAFF" 
                   class="btn btn-sm ${filterRole == 'STAFF' ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">
                    Nhân viên (Staff)
                </a>
                <a href="${pageContext.request.contextPath}/admin-users?role=TOUR_GUIDE" 
                   class="btn btn-sm ${filterRole == 'TOUR_GUIDE' ? 'btn-info text-dark fw-bold' : 'btn-outline-info text-dark'} rounded-pill px-3">
                    Hướng dẫn viên (Guide)
                </a>
                <a href="${pageContext.request.contextPath}/admin-users?role=CUSTOMER" 
                   class="btn btn-sm ${filterRole == 'CUSTOMER' ? 'btn-secondary text-white' : 'btn-outline-secondary'} rounded-pill px-3">
                    Khách hàng
                </a>
            </div>

            <!-- Users Table -->
            <div class="card border-0 shadow-sm rounded-4 overflow-hidden bg-white">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light text-secondary small text-uppercase">
                            <tr>
                                <th class="ps-4">ID</th>
                                <th>Người Dùng</th>
                                <th>Email</th>
                                <th>Số Điện Thoại</th>
                                <th>Vai Trò</th>
                                <th>Trạng Thái</th>
                                <th class="text-end pe-4">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty users}">
                                    <tr>
                                        <td colspan="7" class="text-center py-5 text-muted">Không tìm thấy tài khoản nào.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${users}" var="u">
                                        <tr>
                                            <td class="ps-4 fw-bold text-muted">#${u.accountId}</td>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center" style="width: 34px; height: 34px; font-size: 13px;">
                                                        ${u.firstInitial}
                                                    </div>
                                                    <div>
                                                        <div class="fw-bold text-dark">${u.fullName}</div>
                                                        <div class="small text-muted">${not empty u.address ? u.address : 'Chưa có địa chỉ'}</div>
                                                    </div>
                                                </div>
                                            </td>
                                            <td>${u.email}</td>
                                            <td>${not empty u.phone ? u.phone : '-'}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${u.role == 'ADMIN'}"><span class="badge bg-danger">ADMIN</span></c:when>
                                                    <c:when test="${u.role == 'STAFF'}"><span class="badge bg-primary">STAFF</span></c:when>
                                                    <c:when test="${u.role == 'TOUR_GUIDE'}"><span class="badge bg-info text-dark">TOUR_GUIDE</span></c:when>
                                                    <c:otherwise><span class="badge bg-secondary">CUSTOMER</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <span class="badge ${u.active ? 'bg-success' : 'bg-danger'}">
                                                    ${u.active ? 'Hoạt động' : 'Bị khóa'}
                                                </span>
                                            </td>
                                            <td class="text-end pe-4">
                                                <div class="d-inline-flex gap-1">
                                                    <button type="button" class="btn btn-outline-primary btn-sm rounded-pill px-2 py-1" 
                                                            onclick="openEditUserModal('${u.accountId}', '${u.fullName}', '${u.phone}', '${u.role}')" title="Sửa vai trò/SĐT">
                                                        <i class="bi bi-pencil"></i>
                                                    </button>
                                                    
                                                    <c:if test="${u.accountId != sessionScope.account.accountId}">
                                                        <a href="${pageContext.request.contextPath}/admin-users?action=toggleStatus&id=${u.accountId}" 
                                                           class="btn ${u.active ? 'btn-outline-danger' : 'btn-outline-success'} btn-sm rounded-pill px-2 py-1"
                                                           title="${u.active ? 'Khóa tài khoản' : 'Mở khóa'}"
                                                           onclick="return confirm('Bạn có chắc muốn đổi trạng thái tài khoản #${u.accountId}?');">
                                                            <i class="bi ${u.active ? 'bi-lock' : 'bi-unlock'}"></i>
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

<!-- Modal Thêm Người Dùng -->
<div class="modal fade" id="addUserModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom">
                <h5 class="modal-title fw-bold"><i class="bi bi-person-plus-fill text-primary me-2"></i> Tạo Tài Khoản Mới</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin-users" method="POST">
                <input type="hidden" name="action" value="add">
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Họ và tên <span class="text-danger">*</span></label>
                        <input type="text" name="fullName" class="form-control" placeholder="Nguyễn Văn A" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Email đăng nhập <span class="text-danger">*</span></label>
                        <input type="email" name="email" class="form-control" placeholder="user@travel.com" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Số điện thoại <span class="text-danger">*</span></label>
                        <input type="tel" name="phone" class="form-control" placeholder="0912345678" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Mật khẩu khởi tạo <span class="text-danger">*</span></label>
                        <input type="password" name="password" class="form-control" placeholder="Tối thiểu 6 ký tự" minlength="6" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Phân quyền vai trò <span class="text-danger">*</span></label>
                        <select name="role" class="form-select" required>
                            <option value="CUSTOMER">CUSTOMER - Khách hàng</option>
                            <option value="TOUR_GUIDE">TOUR_GUIDE - Hướng dẫn viên</option>
                            <option value="STAFF">STAFF - Nhân viên vận hành</option>
                            <option value="ADMIN">ADMIN - Quản trị viên tối cao</option>
                        </select>
                    </div>
                </div>
                <div class="modal-footer border-top">
                    <button type="button" class="btn btn-secondary rounded-pill btn-sm px-3" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-primary rounded-pill btn-sm px-4 fw-semibold">Tạo Tài Khoản</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal Sửa Người Dùng -->
<div class="modal fade" id="editUserModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom">
                <h5 class="modal-title fw-bold"><i class="bi bi-pencil-square text-primary me-2"></i> Chỉnh Sửa Tài Khoản</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin-users" method="POST">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="userId" id="editUserId">
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Họ và tên</label>
                        <input type="text" name="fullName" id="editFullName" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Số điện thoại</label>
                        <input type="tel" name="phone" id="editPhone" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Vai trò</label>
                        <select name="role" id="editRole" class="form-select" required>
                            <option value="CUSTOMER">CUSTOMER - Khách hàng</option>
                            <option value="TOUR_GUIDE">TOUR_GUIDE - Hướng dẫn viên</option>
                            <option value="STAFF">STAFF - Nhân viên vận hành</option>
                            <option value="ADMIN">ADMIN - Quản trị viên</option>
                        </select>
                    </div>
                </div>
                <div class="modal-footer border-top">
                    <button type="button" class="btn btn-secondary rounded-pill btn-sm px-3" data-bs-dismiss="modal">Đóng</button>
                    <button type="submit" class="btn btn-primary rounded-pill btn-sm px-4 fw-semibold">Cập Nhật</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function openEditUserModal(id, name, phone, role) {
    document.getElementById('editUserId').value = id;
    document.getElementById('editFullName').value = name;
    document.getElementById('editPhone').value = phone;
    document.getElementById('editRole').value = role;
    new bootstrap.Modal(document.getElementById('editUserModal')).show();
}
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
