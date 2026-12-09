# Hệ Thống Quản Lý & Đặt Tour Du Lịch (VietTravel) - PRJ301

Dự án Web Quản Lý và Đặt Tour Du Lịch trực tuyến chuẩn **Java Web Application truyền thống (Ant-based / Dynamic Web Project)**, tương thích hoàn toàn với **NetBeans (8.2, 12, 17, 20+)**, **IntelliJ IDEA**, **Eclipse** và máy chủ **Apache Tomcat 10+**:
- **Kiến trúc MVC**: Tách biệt rõ ràng Model, View, Controller, DAO, Filter, Custom Tags.
- **Jakarta EE 10**: Servlet 5.0+, JSP 3.0+, JSTL 2.0+.
- **Database**: Microsoft SQL Server (Chuẩn 3NF với 10 bảng quan hệ).
- **Phân quyền 4 vai trò**: `ADMIN`, `STAFF`, `TOUR_GUIDE`, `CUSTOMER`.
- **Cổng thanh toán Mock Sandbox**: Hỗ trợ VNPay Sandbox, VietQR 24/7 và thẻ quốc tế.
- **Voucher khuyến mãi**: Áp dụng mã giảm giá thời gian thực qua AJAX.
- **Đánh giá & xếp hạng**: Khách hàng đánh giá sao (1-5 sao) và nhận xét tour sau khi hoàn thành.
- **File WAR sẵn sàng**: Đã đóng gói sẵn tại `dist/TourManagementSystem.war`.

---

## 📁 Cấu Trúc Thư Mục Dự Án

```text
TourManagementSystem/
├── database.sql                               # Script tạo CSDL TourManagementDB và Seed Data đầy đủ
├── build.xml                                  # Ant build script chuẩn NetBeans
├── nbproject/                                 # Metadata project NetBeans
├── dist/
│   └── TourManagementSystem.war               # File WAR đóng gói hoàn chỉnh sẵn sàng deploy Tomcat
│
├── src/java/
│   ├── controller/                            # Các Servlet điều hướng nghiệp vụ
│   │   ├── EncodingFilter.java                # Filter mã hóa UTF-8 tiếng Việt
│   │   ├── AuthFilter.java                    # Filter bảo mật phân quyền 4 vai trò
│   │   ├── LoginServlet.java                  # Đăng nhập (Split-screen + Quick Demo fill)
│   │   ├── RegisterServlet.java               # Đăng ký tài khoản khách hàng mới
│   │   ├── LogoutServlet.java                 # Đăng xuất & xóa session
│   │   ├── ProfileServlet.java                # Xem & cập nhật thông tin, đổi mật khẩu
│   │   ├── HomeServlet.java                   # Trang chủ hiển thị tour hot, danh mục
│   │   ├── TourListServlet.java               # Tìm kiếm & lọc tour (danh mục, khoảng giá, sort)
│   │   ├── TourDetailServlet.java             # Chi tiết tour, lịch trình, reviews, lịch khởi hành
│   │   ├── BookingServlet.java                # Đặt tour + AJAX apply Voucher + Mock Payment
│   │   ├── PaymentResultServlet.java          # Xuất vé tour điện tử / kết quả thanh toán
│   │   ├── MyBookingServlet.java              # Lịch sử đặt tour, hủy đơn, gửi đánh giá
│   │   ├── AdminDashboardServlet.java         # Thống kê doanh thu, KPI, đơn gần đây
│   │   ├── AdminTourServlet.java              # Quản lý Tour (CRUD, ẩn/hiện tour)
│   │   ├── AdminScheduleServlet.java          # Quản lý Lịch khởi hành & Gán HDV
│   │   ├── AdminBookingServlet.java           # Quản lý & duyệt trạng thái đơn đặt tour
│   │   ├── AdminUserServlet.java              # Quản lý tài khoản người dùng & phân quyền
│   │   ├── AdminVoucherServlet.java           # Quản lý mã giảm giá coupon
│   │   ├── AdminReviewServlet.java            # Kiểm duyệt đánh giá khách hàng
│   │   └── GuideScheduleServlet.java          # Lịch dẫn tour & điểm danh hành khách của HDV
│   │
│   ├── dal/                                   # Data Access Layer (JDBC với SQL Server)
│   │   ├── DBContext.java                     # Kết nối CSDL SQL Server qua JDBC
│   │   ├── AccountDAO.java                    # Thao tác bảng USERS
│   │   ├── TourDAO.java                       # Thao tác TOURS, CATEGORIES, TOUR_SCHEDULES
│   │   ├── BookingDAO.java                    # Thao tác BOOKINGS, PASSENGERS
│   │   ├── VoucherDAO.java                    # Thao tác VOUCHERS, VOUCHER_USAGE
│   │   ├── ReviewDAO.java                     # Thao tác REVIEWS
│   │   └── PaymentDAO.java                    # Thao tác PAYMENTS
│   │
│   ├── models/                                # POJO Entities
│   │   ├── Account.java, Tour.java, Category.java, TourSchedule.java,
│   │   ├── Booking.java, Voucher.java, Review.java, Payment.java
│   │
│   └── customtag/                             # Custom JSP Tags
│       ├── CurrencyTag.java                   # Định dạng tiền tệ VNĐ (<my:currency value="..."/>)
│       ├── StarRatingTag.java                 # Hiển thị sao đánh giá 1-5 (<my:stars rating="..."/>)
│       └── StatusBadgeTag.java                # Hiển thị badge màu trạng thái (<my:statusBadge status="..."/>)
│
└── web/
    ├── WEB-INF/
    │   ├── web.xml                            # Mapping Servlet, Filter UTF-8, AuthFilter, Error Pages (403, 404, 500)
    │   ├── tlds/mytags.tld                    # Khai báo thư viện thẻ tùy chỉnh mytags
    │   ├── lib/                               # Thư viện JAR (JSTL 2.0, MSSQL JDBC driver)
    │   └── views/
    │       ├── common/                        # header.jsp, footer.jsp, navbar.jsp, admin-sidebar.jsp, error pages
    │       ├── auth/                          # login.jsp, register.jsp
    │       ├── client/                        # home.jsp, tour-list.jsp, tour-detail.jsp, booking.jsp, payment.jsp, payment-result.jsp, booking-history.jsp, profile.jsp
    │       ├── admin/                         # dashboard.jsp, tour-list.jsp, tour-form.jsp, schedule-list.jsp, schedule-form.jsp, schedule-bookings.jsp, booking-list.jsp, booking-detail.jsp, user-list.jsp, voucher-list.jsp, voucher-form.jsp, review-list.jsp
    │       └── guide/                         # schedule-list.jsp, schedule-bookings.jsp (Điểm danh đoàn)
    │
    └── assets/
        ├── css/style.css                      # Design CSS hiện đại chuẩn UI/UX cao cấp
        └── js/main.js                         # JavaScript tiện ích, tooltips, fallback ảnh
```

---

## 🔑 Tài Khoản Thử Nghiệm Mẫu (Seed Data)

*(Màn hình đăng nhập đã tích hợp sẵn nút bấm **1-click tự động điền** tài khoản thử nghiệm)*:

| Vai trò | Email đăng nhập | Mật khẩu | Quyền hạn |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `admin@travel.com` | `Admin@123` | Toàn quyền quản trị Dashboard, Tour, Lịch, Đơn, Voucher, User |
| **Nhân viên (Staff)** | `staff1@travel.com` | `Staff@123` | Quản trị Tour, Lịch khởi hành, Đơn đặt tour |
| **Hướng dẫn viên (Guide)**| `guide1@travel.com` | `Guide@123` | Xem lịch tour được phân công, xem danh sách đoàn & điểm danh khách |
| **Khách hàng (Customer)** | `customer1@travel.com`| `Cust@123` | Đặt tour, áp mã giảm giá, thanh toán, xem vé, đánh giá sau chuyến đi |

---

## 🚀 Hướng Dẫn Cài Đặt & Chạy Dự Án

### Bước 1: Khởi tạo Cơ Sở Dữ Liệu SQL Server
1. Mở **SQL Server Management Studio (SSMS)**.
2. Mở file [database.sql](file:///c:/Users/datde/.gemini/antigravity-ide/scratch/TourManagementSystem/database.sql) và nhấn **Execute (F5)** để tạo database `TourManagementDB` cùng dữ liệu mẫu.
3. Mở file [DBContext.java](file:///c:/Users/datde/.gemini/antigravity-ide/scratch/TourManagementSystem/src/java/dal/DBContext.java) và kiểm tra thông tin kết nối (user `sa`, password SQL Server trên máy bạn).

### Bước 2: Chạy trực tiếp trên NetBeans / Eclipse
1. Mở NetBeans -> **File** -> **Open Project** -> Chọn thư mục `TourManagementSystem`.
2. Kiểm tra Libraries: Các file JAR trong `web/WEB-INF/lib/` đã được add sẵn.
3. Chuột phải vào Project `TourManagementSystem` -> Chọn **Run** (Chạy trên Apache Tomcat 10+).

### Bước 3: Hoặc triển khai trực tiếp file WAR trên Apache Tomcat
1. Copy file `dist/TourManagementSystem.war` vào thư mục `webapps/` của Apache Tomcat.
2. Khởi động Tomcat (`bin/startup.bat`).
3. Truy cập trình duyệt: `http://localhost:8080/TourManagementSystem/`

---

## ✨ Tính Năng Nổi Bật Đã Hoàn Thiện

1. **Khách hàng (Client Portal)**:
   - Trang chủ hiện đại với thanh tìm kiếm thông minh, danh mục tour 3 miền, top tour bán chạy.
   - Tìm kiếm & lọc đa tiêu chí: theo từ khóa, danh mục, khoảng giá linh hoạt, sắp xếp giá/thời lượng.
   - Chi tiết tour đầy đủ lịch trình chi tiết, dịch vụ bao gồm/không bao gồm, đánh giá sao của khách trước.
   - Đặt tour với bộ đếm hành khách tự động tính giá, áp dụng mã voucher qua AJAX (`HE2026`, `VIETTRAVEL50K`).
   - Cổng thanh toán Sandbox Mock (VNPay Sandbox, VietQR, thẻ ATM nội địa) và xuất vé tour điện tử.
   - Lịch sử đặt tour, hủy đơn tour khi chưa thanh toán, viết đánh giá sao kèm nhận xét khi tour hoàn thành.
   - Quản lý hồ sơ cá nhân và đổi mật khẩu an toàn.

2. **Quản trị viên (Admin Portal)**:
   - Dashboard phân tích KPI: Tổng doanh thu, số đơn, số tour mở bán, biểu đồ trạng thái đơn.
   - Quản lý Tour: Thêm mới, chỉnh sửa chi tiết, bật/tắt hiển thị tour.
   - Quản lý Lịch khởi hành: Mở đợt khởi hành theo ngày, phân công Hướng dẫn viên, theo dõi số chỗ còn trống.
   - Quản lý Đơn tour: Bộ lọc theo 5 trạng thái (Chờ thanh toán, Đã thanh toán, Đã xác nhận, Hoàn thành, Đã hủy).
   - Quản lý Người dùng: Phân quyền vai trò (Admin, Staff, Guide, Customer), khóa/mở khóa tài khoản.
   - Quản lý Voucher: Tạo mã coupon giảm theo % hoặc số tiền cố định, giới hạn lượt dùng, thời hạn áp dụng.
   - Kiểm duyệt Đánh giá: Ẩn/hiện nhận xét của khách hàng trên trang chi tiết tour.

3. **Hướng dẫn viên (Guide Portal)**:
   - Giao diện thân thiện tối ưu cho thiết bị di động.
   - Xem các chuyến tour phụ trách theo ngày khởi hành.
   - Xem danh sách hành khách đoàn và tính năng tích chọn điểm danh (Check-in) trực tiếp tại điểm đón.
