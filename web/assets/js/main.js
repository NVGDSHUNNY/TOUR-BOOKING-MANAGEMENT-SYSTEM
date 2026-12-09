/**
 * Tour Management System - Main JavaScript
 * Handles dynamic interactions, image fallback, auto dismiss alerts, and formatting
 */

document.addEventListener('DOMContentLoaded', function () {
    // 1. Khởi tạo Bootstrap Tooltips nếu có
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // 2. Tự động ẩn các Alert thông báo thành công sau 6 giây
    const autoAlerts = document.querySelectorAll('.alert-dismissible');
    autoAlerts.forEach(alert => {
        setTimeout(() => {
            const bsAlert = bootstrap.Alert.getInstance(alert);
            if (bsAlert) {
                bsAlert.close();
            }
        }, 6000);
    });

    // 3. Fallback xử lý ảnh hỏng / 404
    const images = document.querySelectorAll('img');
    images.forEach(img => {
        img.addEventListener('error', function () {
            if (!this.getAttribute('data-failed')) {
                this.setAttribute('data-failed', 'true');
                this.src = 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800&auto=format&fit=crop';
            }
        });
    });

    // 4. Smooth scrolling cho các anchor link
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            const href = this.getAttribute('href');
            if (href !== '#' && href.length > 1) {
                const target = document.querySelector(href);
                if (target) {
                    e.preventDefault();
                    target.scrollIntoView({ behavior: 'smooth' });
                }
            }
        });
    });

    console.log("VietTravel Application Initialized.");
});

/**
 * Format số thành tiền tệ Việt Nam (VNĐ)
 */
function formatVND(number) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(number);
}
