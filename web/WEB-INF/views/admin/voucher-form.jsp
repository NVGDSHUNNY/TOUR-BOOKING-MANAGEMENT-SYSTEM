<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="${action == 'edit' ? 'Chỉnh Sửa Voucher' : 'Tạo Voucher Mới'} - Admin Portal" />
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
                    <a href="${pageContext.request.contextPath}/admin-vouchers" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left"></i> Quay lại Danh sách Voucher
                    </a>
                    <h3 class="fw-bold mt-2">${action == 'edit' ? 'Chỉnh Sửa Mã Khuyến Mãi' : 'Tạo Mã Khuyến Mãi Mới'}</h3>
                </div>
            </div>

            <div class="card border-0 shadow-sm rounded-4 p-4 p-md-5 bg-white" style="max-width: 800px;">
                <form action="${pageContext.request.contextPath}/admin-vouchers" method="POST">
                    <input type="hidden" name="action" value="${action}">
                    <c:if test="${action == 'edit'}">
                        <input type="hidden" name="voucherId" value="${voucher.voucherId}">
                    </c:if>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold">Mã Voucher (In hoa) <span class="text-danger">*</span></label>
                            <input type="text" name="voucherCode" class="form-control text-uppercase fw-bold" placeholder="VD: TET2026, HE2026" value="${voucher.voucherCode}" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold">Loại Giảm Giá</label>
                            <input type="hidden" name="discountType" value="PERCENT">
                            <div class="input-group">
                                <span class="input-group-text bg-info-subtle text-info fw-bold"><i class="bi bi-percent"></i></span>
                                <input type="text" class="form-control bg-light" value="Giảm theo phần trăm (%)" readonly>
                            </div>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Mô tả chương trình ưu đãi</label>
                        <input type="text" name="description" class="form-control" placeholder="VD: Giảm 20% cho khách đặt tour mùa hè..." value="${voucher.description}">
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Mức giảm (%) <span class="text-danger">*</span></label>
                            <div class="input-group">
                                <input type="number" name="discountValue" class="form-control" min="1" max="100" step="1" placeholder="10" value="${voucher != null ? voucher.discountValue : 10}" required>
                                <span class="input-group-text fw-bold">%</span>
                            </div>
                            <div class="form-text small text-muted">Nhập tỷ lệ % (1% - 100%)</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Đơn hàng tối thiểu (VNĐ)</label>
                            <div class="input-group">
                                <input type="number" name="minOrderValue" class="form-control" step="10000" min="0" placeholder="1000000" value="${voucher != null ? voucher.minOrderValue : 1000000}">
                                <span class="input-group-text">đ</span>
                            </div>
                            <div class="form-text small text-muted">0 = áp dụng mọi đơn</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Giảm tối đa (VNĐ)</label>
                            <div class="input-group">
                                <input type="number" name="maxDiscountAmount" class="form-control" step="10000" min="0" placeholder="500000" value="${voucher != null ? voucher.maxDiscountAmount : 500000}">
                                <span class="input-group-text">đ</span>
                            </div>
                            <div class="form-text small text-muted">Số tiền giảm tối đa</div>
                        </div>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Ngày bắt đầu <span class="text-danger">*</span></label>
                            <input type="date" name="startDate" class="form-control" value="${voucher.startDate}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Ngày hết hạn <span class="text-danger">*</span></label>
                            <input type="date" name="endDate" class="form-control" value="${voucher.endDate}" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label small fw-semibold">Giới hạn số lượt dùng (0 = vô hạn)</label>
                            <input type="number" name="usageLimit" class="form-control" min="0" value="${voucher != null ? voucher.usageLimit : 100}">
                        </div>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary rounded-pill px-4 fw-semibold shadow-sm">
                            <i class="bi bi-check2 me-1"></i> ${action == 'edit' ? 'Lưu Cập Nhật Voucher' : 'Tạo Voucher Ngay'}
                        </button>
                        <a href="${pageContext.request.contextPath}/admin-vouchers" class="btn btn-outline-secondary rounded-pill px-4">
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
