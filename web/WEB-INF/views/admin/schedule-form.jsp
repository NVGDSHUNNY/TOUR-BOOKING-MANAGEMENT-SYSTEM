<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="${not empty schedule ? 'Chỉnh Sửa Lịch Khởi Hành' : 'Mở Lịch Khởi Hành Mới'} - Admin Portal" />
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
                    <h3 class="fw-bold mt-2">
                        <c:choose>
                            <c:when test="${not empty schedule}">
                                <i class="bi bi-pencil-square text-primary me-2"></i>Chỉnh Sửa Lịch Khởi Hành #${schedule.scheduleId}
                            </c:when>
                            <c:otherwise>
                                <i class="bi bi-calendar-plus text-primary me-2"></i>Mở Đợt Khởi Hành Mới & Phân Công HDV
                            </c:otherwise>
                        </c:choose>
                    </h3>
                </div>
            </div>

            <c:if test="${not empty errorMsg}">
                <div class="alert alert-danger alert-dismissible fade show rounded-4 shadow-sm mb-4" role="alert">
                    <div class="d-flex align-items-center">
                        <i class="bi bi-exclamation-octagon-fill fs-4 me-2"></i>
                        <div>
                            <strong>Không thể thực hiện!</strong> ${errorMsg}
                        </div>
                    </div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>

            <c:if test="${not empty sessionScope.errorMsg}">
                <div class="alert alert-danger alert-dismissible fade show rounded-4 shadow-sm mb-4" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.errorMsg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <c:remove var="errorMsg" scope="session" />
            </c:if>

            <div class="card border-0 shadow-sm rounded-4 p-4 p-md-5 bg-white" style="max-width: 850px;">
                <form action="${pageContext.request.contextPath}/admin-schedules" method="POST" id="scheduleForm">
                    <c:if test="${not empty schedule}">
                        <input type="hidden" name="scheduleId" id="scheduleId" value="${schedule.scheduleId}">
                    </c:if>

                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Chọn Chuyến Tour <span class="text-danger">*</span></label>
                        <select name="tourId" class="form-select" required>
                            <option value="">-- Chọn chuyến tour du lịch --</option>
                            <c:set var="curTourId" value="${not empty formTourId ? formTourId : (not empty schedule ? schedule.tourId : '')}" />
                            <c:forEach items="${tours}" var="t">
                                <option value="${t.tourId}" ${curTourId == t.tourId ? 'selected' : ''}>
                                    [#${t.tourId}] ${t.title} (${t.durationDays} Ngày - Điểm đến: ${t.destination})
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold">Ngày khởi hành <span class="text-danger">*</span></label>
                            <c:set var="curDep" value="${not empty formDepartureDate ? formDepartureDate : schedule.departureDate}" />
                            <input type="date" name="departureDate" id="departureDate" class="form-control" value="${curDep}" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold">Ngày kết thúc / về <span class="text-danger">*</span></label>
                            <c:set var="curRet" value="${not empty formReturnDate ? formReturnDate : schedule.returnDate}" />
                            <input type="date" name="returnDate" id="returnDate" class="form-control" value="${curRet}" required>
                        </div>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-md-7">
                            <div class="d-flex justify-content-between align-items-center mb-1">
                                <label class="form-label small fw-semibold mb-0">Phân công Hướng Dẫn Viên</label>
                                <span id="guideCheckBadge" class="badge bg-light text-muted border">Chờ chọn ngày</span>
                            </div>
                            <c:set var="curGuideId" value="${not empty formGuideId ? formGuideId : schedule.guideId}" />
                            <select name="guideId" id="guideSelect" class="form-select">
                                <option value="">-- Chưa gán HDV (Gán sau) --</option>
                                <c:forEach items="${guides}" var="g">
                                    <c:choose>
                                        <c:when test="${g.busy}">
                                            <option value="${g.accountId}" disabled class="text-danger bg-light" style="color: #dc3545;">
                                                🔴 [BẬN] ${g.fullName} - ${g.busyInfo}
                                            </option>
                                        </c:when>
                                        <c:otherwise>
                                            <option value="${g.accountId}" ${curGuideId == g.accountId ? 'selected' : ''}>
                                                🟢 [RẢNH] ${g.fullName} (SĐT: ${g.phone})
                                            </option>
                                        </c:otherwise>
                                    </c:choose>
                                </c:forEach>
                            </select>
                            <div id="guideHelpBlock" class="form-text small mt-1">
                                <i class="bi bi-info-circle me-1"></i>Hệ thống tự động kiểm tra trùng lịch. HDV đang bận tour khác sẽ bị khóa không thể xếp lịch.
                            </div>
                        </div>

                        <div class="col-md-5">
                            <label class="form-label small fw-semibold">Số chỗ tối đa (Sức chứa đoàn) <span class="text-danger">*</span></label>
                            <c:set var="curSlots" value="${not empty formMaxSlots ? formMaxSlots : (not empty schedule ? schedule.maxSlots : 30)}" />
                            <input type="number" name="maxSlots" class="form-control" min="1" max="100" value="${curSlots}" required>
                            <div class="form-text small">Số vé tối đa được phép bán cho đợt này.</div>
                        </div>
                    </div>

                    <c:if test="${not empty schedule}">
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">Trạng thái chuyến tour</label>
                                <select name="tripStatus" class="form-select">
                                    <option value="NOT_STARTED" ${schedule.tripStatus == 'NOT_STARTED' ? 'selected' : ''}>Chưa khởi hành (NOT_STARTED)</option>
                                    <option value="IN_PROGRESS" ${schedule.tripStatus == 'IN_PROGRESS' ? 'selected' : ''}>Đang diễn ra (IN_PROGRESS)</option>
                                    <option value="COMPLETED" ${schedule.tripStatus == 'COMPLETED' ? 'selected' : ''}>Đã hoàn thành (COMPLETED)</option>
                                    <option value="CANCELLED" ${schedule.tripStatus == 'CANCELLED' ? 'selected' : ''}>Đã hủy (CANCELLED)</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">Số chỗ đã bán hiện tại</label>
                                <input type="text" class="form-control bg-light" value="${schedule.bookedSlots} chỗ" readonly disabled>
                            </div>
                        </div>
                    </c:if>

                    <div class="d-flex gap-2 pt-2 border-top">
                        <button type="submit" class="btn btn-primary rounded-pill px-4 fw-semibold shadow-sm">
                            <i class="bi bi-calendar-check me-1"></i>
                            <c:choose>
                                <c:when test="${not empty schedule}">Cập Nhật Lịch Khởi Hành</c:when>
                                <c:otherwise>Lưu & Mở Bán Lịch Khởi Hành</c:otherwise>
                            </c:choose>
                        </button>
                        <a href="${pageContext.request.contextPath}/admin-schedules" class="btn btn-outline-secondary rounded-pill px-4">
                            Hủy bỏ
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
document.addEventListener("DOMContentLoaded", function () {
    var depInput = document.getElementById("departureDate");
    var retInput = document.getElementById("returnDate");
    var guideSelect = document.getElementById("guideSelect");
    var badge = document.getElementById("guideCheckBadge");
    var scheduleIdInput = document.getElementById("scheduleId");
    var excludeId = scheduleIdInput ? scheduleIdInput.value : "";
    var contextPath = "<%= request.getContextPath() %>";

    function checkGuideAvailability() {
        var dep = depInput.value;
        var ret = retInput.value;

        if (!dep || !ret) {
            badge.className = "badge bg-light text-muted border";
            badge.textContent = "Chờ chọn ngày";
            return;
        }

        if (dep > ret) {
            badge.className = "badge bg-danger text-white";
            badge.textContent = "Ngày về phải sau ngày khởi hành!";
            return;
        }

        badge.className = "badge bg-warning text-dark";
        badge.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Đang kiểm tra lịch HDV...';

        var currentSelectedId = guideSelect.value;
        var url = contextPath + "/admin-schedules?action=checkGuides&departureDate=" + encodeURIComponent(dep) +
                  "&returnDate=" + encodeURIComponent(ret) +
                  (excludeId ? ("&excludeId=" + encodeURIComponent(excludeId)) : "");

        fetch(url)
            .then(function(res) { return res.json(); })
            .then(function(data) {
                var busyCount = 0;
                var availableCount = 0;
                var optionsHtml = '<option value="">-- Chưa gán HDV (Gán sau) --</option>';

                data.forEach(function(g) {
                    if (g.isBusy) {
                        busyCount++;
                        optionsHtml += '<option value="' + g.id + '" disabled class="text-danger bg-light" style="color: #dc3545;">🔴 [BẬN] ' + g.name + ' - ' + g.busyInfo + '</option>';
                    } else {
                        availableCount++;
                        var isSelected = (currentSelectedId == g.id) ? "selected" : "";
                        optionsHtml += '<option value="' + g.id + '" ' + isSelected + '>🟢 [RẢNH] ' + g.name + ' (SĐT: ' + g.phone + ')</option>';
                    }
                });

                guideSelect.innerHTML = optionsHtml;
                badge.className = "badge bg-success text-white";
                badge.textContent = availableCount + " HDV Rảnh, " + busyCount + " HDV Bận";

                var selectedOption = guideSelect.options[guideSelect.selectedIndex];
                if (selectedOption && selectedOption.disabled) {
                    guideSelect.value = "";
                    alert("Cảnh báo: Hướng dẫn viên bạn vừa chọn đã BẬN dẫn tour khác trong khoảng thời gian này! Vui lòng chọn HDV khác.");
                }
            })
            .catch(function(err) {
                console.error("Lỗi kiểm tra HDV:", err);
                badge.className = "badge bg-secondary text-white";
                badge.textContent = "Không tải được trạng thái";
            });
    }

    depInput.addEventListener("change", checkGuideAvailability);
    retInput.addEventListener("change", checkGuideAvailability);

    if (depInput.value && retInput.value) {
        checkGuideAvailability();
    }
});
</script>
</body>
</html>
