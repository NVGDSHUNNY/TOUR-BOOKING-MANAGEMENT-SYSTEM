-- ========================================================
-- PROJECT: HỆ THỐNG QUẢN LÝ VÀ ĐẶT TOUR DU LỊCH (PRJ301)
-- RDBMS: MICROSOFT SQL SERVER
-- Version: 2.0 Full - 4 Roles, Voucher, Payment Mock, Review
-- ========================================================

IF NOT EXISTS (SELECT name FROM master.sys.databases WHERE name = 'TourManagementDB')
BEGIN
    CREATE DATABASE TourManagementDB;
END
GO
USE TourManagementDB;
GO

-- =============================================
-- XÓA BẢNG CŨ (Xóa toàn bộ Foreign Key trước, sau đó xóa bảng theo đúng thứ tự)
-- =============================================
DECLARE @drop_fks NVARCHAR(MAX) = N'';
SELECT @drop_fks += N'ALTER TABLE ' + QUOTENAME(OBJECT_SCHEMA_NAME(parent_object_id)) + '.' + QUOTENAME(OBJECT_NAME(parent_object_id)) + 
                    N' DROP CONSTRAINT ' + QUOTENAME(name) + ';' + CHAR(13)
FROM sys.foreign_keys;
IF LEN(@drop_fks) > 0 EXEC sp_executesql @drop_fks;
GO

IF OBJECT_ID('REVIEWS', 'U') IS NOT NULL DROP TABLE REVIEWS;
IF OBJECT_ID('VOUCHER_USAGE', 'U') IS NOT NULL DROP TABLE VOUCHER_USAGE;
IF OBJECT_ID('PAYMENTS', 'U') IS NOT NULL DROP TABLE PAYMENTS;
IF OBJECT_ID('PASSENGERS', 'U') IS NOT NULL DROP TABLE PASSENGERS;
IF OBJECT_ID('BOOKINGS', 'U') IS NOT NULL DROP TABLE BOOKINGS;
IF OBJECT_ID('VOUCHERS', 'U') IS NOT NULL DROP TABLE VOUCHERS;
IF OBJECT_ID('TOUR_SCHEDULES', 'U') IS NOT NULL DROP TABLE TOUR_SCHEDULES;
IF OBJECT_ID('TOURS', 'U') IS NOT NULL DROP TABLE TOURS;
IF OBJECT_ID('CATEGORIES', 'U') IS NOT NULL DROP TABLE CATEGORIES;
IF OBJECT_ID('USERS', 'U') IS NOT NULL DROP TABLE USERS;
GO

-- =============================================
-- 1. Bảng USERS (4 vai trò: ADMIN, STAFF, TOUR_GUIDE, CUSTOMER)
-- =============================================
CREATE TABLE USERS (
    user_id         INT IDENTITY(1,1) PRIMARY KEY,
    full_name       NVARCHAR(100) NOT NULL,
    email           VARCHAR(100)  NOT NULL UNIQUE,
    phone           VARCHAR(20)   NOT NULL,
    password_hash   VARCHAR(255)  NOT NULL,
    role            VARCHAR(20)   NOT NULL DEFAULT 'CUSTOMER'
                    CHECK (role IN ('ADMIN', 'STAFF', 'TOUR_GUIDE', 'CUSTOMER')),
    is_active       BIT           NOT NULL DEFAULT 1,
    avatar          VARCHAR(500)  DEFAULT NULL,
    address         NVARCHAR(200) NULL,
    created_at      DATETIME      DEFAULT GETDATE()
);
GO

-- =============================================
-- 2. Bảng CATEGORIES (Danh mục tour)
-- =============================================
CREATE TABLE CATEGORIES (
    category_id     INT IDENTITY(1,1) PRIMARY KEY,
    category_name   NVARCHAR(100) NOT NULL,
    description     NVARCHAR(500) NULL,
    icon_class      VARCHAR(50)   DEFAULT 'bi-compass',
    is_active       BIT           NOT NULL DEFAULT 1
);
GO

-- =============================================
-- 3. Bảng TOURS (Thông tin tour du lịch)
-- =============================================
CREATE TABLE TOURS (
    tour_id             INT IDENTITY(1,1) PRIMARY KEY,
    category_id         INT           NOT NULL FOREIGN KEY REFERENCES CATEGORIES(category_id),
    title               NVARCHAR(200) NOT NULL,
    short_desc          NVARCHAR(500) NULL,
    itinerary_detail    NVARCHAR(MAX) NULL,
    departure_location  NVARCHAR(100) NOT NULL,
    destination         NVARCHAR(100) NOT NULL,
    duration_days       INT           NOT NULL DEFAULT 1,
    price_adult         DECIMAL(18,2) NOT NULL,
    price_child         DECIMAL(18,2) NOT NULL,
    main_image          VARCHAR(500)  NOT NULL,
    highlights          NVARCHAR(MAX) NULL,
    includes_services   NVARCHAR(MAX) NULL,
    excludes_services   NVARCHAR(MAX) NULL,
    is_active           BIT           NOT NULL DEFAULT 1,
    created_at          DATETIME      DEFAULT GETDATE(),
    updated_at          DATETIME      DEFAULT GETDATE()
);
GO

-- =============================================
-- 4. Bảng TOUR_SCHEDULES (Lịch khởi hành & Gán HDV)
-- =============================================
CREATE TABLE TOUR_SCHEDULES (
    schedule_id     INT IDENTITY(1,1) PRIMARY KEY,
    tour_id         INT          NOT NULL FOREIGN KEY REFERENCES TOURS(tour_id),
    guide_id        INT          NULL     FOREIGN KEY REFERENCES USERS(user_id),
    departure_date  DATE         NOT NULL,
    return_date     DATE         NOT NULL,
    max_slots       INT          NOT NULL,
    booked_slots    INT          NOT NULL DEFAULT 0,
    trip_status     VARCHAR(20)  NOT NULL DEFAULT 'NOT_STARTED'
                    CHECK (trip_status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT CHK_Slots CHECK (booked_slots <= max_slots)
);
GO

-- =============================================
-- 5. Bảng VOUCHERS (Mã giảm giá / khuyến mãi)
-- =============================================
CREATE TABLE VOUCHERS (
    voucher_id      INT IDENTITY(1,1) PRIMARY KEY,
    code            VARCHAR(50)   NOT NULL UNIQUE,
    description     NVARCHAR(200) NULL,
    discount_type   VARCHAR(20)   NOT NULL DEFAULT 'PERCENT'
                    CHECK (discount_type IN ('PERCENT', 'FIXED')),
    discount_value  DECIMAL(18,2) NOT NULL,  -- % hoặc số tiền cố định
    min_order_value DECIMAL(18,2) NOT NULL DEFAULT 0,
    max_discount    DECIMAL(18,2) NULL,      -- Giới hạn tối đa khi type = PERCENT
    usage_limit     INT           NOT NULL DEFAULT 1,
    used_count      INT           NOT NULL DEFAULT 0,
    start_date      DATE          NOT NULL,
    end_date        DATE          NOT NULL,
    is_active       BIT           NOT NULL DEFAULT 1
);
GO

-- =============================================
-- 6. Bảng BOOKINGS (Đơn đặt tour)
-- =============================================
CREATE TABLE BOOKINGS (
    booking_id      INT IDENTITY(1,1) PRIMARY KEY,
    booking_code    VARCHAR(30)   NOT NULL UNIQUE,
    user_id         INT           NOT NULL FOREIGN KEY REFERENCES USERS(user_id),
    schedule_id     INT           NOT NULL FOREIGN KEY REFERENCES TOUR_SCHEDULES(schedule_id),
    voucher_id      INT           NULL     FOREIGN KEY REFERENCES VOUCHERS(voucher_id),
    booking_date    DATETIME      DEFAULT GETDATE(),
    adult_count     INT           NOT NULL DEFAULT 1,
    child_count     INT           NOT NULL DEFAULT 0,
    original_price  DECIMAL(18,2) NOT NULL,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    total_price     DECIMAL(18,2) NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING', 'PAID', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'REFUNDED')),
    contact_name    NVARCHAR(100) NOT NULL,
    contact_phone   VARCHAR(20)   NOT NULL,
    contact_email   VARCHAR(100)  NOT NULL,
    special_notes   NVARCHAR(500) NULL
);
GO

-- =============================================
-- 7. Bảng PASSENGERS (Danh sách hành khách)
-- =============================================
CREATE TABLE PASSENGERS (
    passenger_id    INT IDENTITY(1,1) PRIMARY KEY,
    booking_id      INT           NOT NULL FOREIGN KEY REFERENCES BOOKINGS(booking_id) ON DELETE CASCADE,
    full_name       NVARCHAR(100) NOT NULL,
    date_of_birth   DATE          NULL,
    id_card         VARCHAR(20)   NULL,
    passenger_type  VARCHAR(10)   NOT NULL CHECK (passenger_type IN ('ADULT', 'CHILD')),
    is_checked_in   BIT           NOT NULL DEFAULT 0,
    checkin_time    DATETIME      NULL
);
GO

-- =============================================
-- 8. Bảng PAYMENTS (Thanh toán Mock / VNPay Sandbox)
-- =============================================
CREATE TABLE PAYMENTS (
    payment_id      INT IDENTITY(1,1) PRIMARY KEY,
    booking_id      INT           NOT NULL FOREIGN KEY REFERENCES BOOKINGS(booking_id),
    txn_ref         VARCHAR(100)  NOT NULL UNIQUE,
    transaction_no  VARCHAR(100)  NULL,
    amount          DECIMAL(18,2) NOT NULL,
    payment_method  VARCHAR(30)   DEFAULT 'MOCK_PAYMENT',
    payment_status  VARCHAR(20)   NOT NULL CHECK (payment_status IN ('SUCCESS', 'FAILED', 'PENDING')),
    payment_time    DATETIME      DEFAULT GETDATE(),
    response_code   VARCHAR(10)   NULL,
    bank_code       VARCHAR(20)   NULL,
    notes           NVARCHAR(200) NULL
);
GO

-- =============================================
-- 9. Bảng REVIEWS (Đánh giá tour)
-- =============================================
CREATE TABLE REVIEWS (
    review_id       INT IDENTITY(1,1) PRIMARY KEY,
    booking_id      INT           NOT NULL FOREIGN KEY REFERENCES BOOKINGS(booking_id),
    tour_id         INT           NOT NULL FOREIGN KEY REFERENCES TOURS(tour_id),
    user_id         INT           NOT NULL FOREIGN KEY REFERENCES USERS(user_id),
    rating          INT           NOT NULL CHECK (rating BETWEEN 1 AND 5),
    guide_rating    INT           NULL CHECK (guide_rating BETWEEN 1 AND 5),
    comment         NVARCHAR(1000) NULL,
    is_visible      BIT           NOT NULL DEFAULT 1,
    created_at      DATETIME      DEFAULT GETDATE()
);
GO

-- =============================================
-- 10. Bảng VOUCHER_USAGE (Theo dõi sử dụng voucher)
-- =============================================
CREATE TABLE VOUCHER_USAGE (
    usage_id        INT IDENTITY(1,1) PRIMARY KEY,
    voucher_id      INT           NOT NULL FOREIGN KEY REFERENCES VOUCHERS(voucher_id),
    user_id         INT           NOT NULL FOREIGN KEY REFERENCES USERS(user_id),
    booking_id      INT           NOT NULL FOREIGN KEY REFERENCES BOOKINGS(booking_id),
    used_at         DATETIME      DEFAULT GETDATE()
);
GO

-- =============================================
-- DỮ LIỆU MẪU (SEED DATA)
-- =============================================

-- Tài khoản người dùng (mật khẩu là plain text để test - thực tế cần hash)
INSERT INTO USERS (full_name, email, phone, password_hash, role) VALUES
(N'Quản Trị Viên',      'admin@travel.com',     '0901234567', 'Admin@123',   'ADMIN'),
(N'Nguyễn Văn Minh (Staff)', 'staff1@travel.com', '0912345678', 'Staff@123', 'STAFF'),
(N'Trần Thị Lan (HDV)', 'guide1@travel.com',    '0923456789', 'Guide@123',   'TOUR_GUIDE'),
(N'Lê Quang Đức (HDV)', 'guide2@travel.com',    '0934567890', 'Guide@123',   'TOUR_GUIDE'),
(N'Phạm Thị Hoa',       'customer1@travel.com', '0945678901', 'Cust@123',    'CUSTOMER'),
(N'Nguyễn Văn Bình',    'customer2@travel.com', '0956789012', 'Cust@123',    'CUSTOMER'),
(N'Lê Thị Mai',         'customer3@travel.com', '0967890123', 'Cust@123',    'CUSTOMER'),
(N'Nguyễn Văn Gia Đạt', 'datdep8281@gmail.com', '0987654321', 'Dat@123',     'CUSTOMER');
GO

-- Danh mục tour
INSERT INTO CATEGORIES (category_name, description, icon_class) VALUES
(N'Tour Biển Đảo',      N'Khám phá các bãi biển đẹp nhất Việt Nam',       'bi-water'),
(N'Tour Miền Núi',      N'Trekking, săn mây Tây Bắc & Đông Bắc',          'bi-triangle'),
(N'Tour Văn Hóa',       N'Thăm quan phố cổ, di tích lịch sử',             'bi-building'),
(N'Tour Nước Ngoài',    N'Khám phá thế giới - Thái Lan, Singapore, Nhật', 'bi-globe'),
(N'Tour Sinh Thái',     N'Du lịch xanh, bền vững với thiên nhiên',         'bi-tree');
GO

-- Tour du lịch
INSERT INTO TOURS (category_id, title, short_desc, itinerary_detail, departure_location, destination, duration_days, price_adult, price_child, main_image, highlights, includes_services, excludes_services) VALUES
(1, N'Tour Đà Nẵng - Hội An - Bà Nà Hills 3N2Đ',
   N'Khám phá thành phố đáng sống và phố cổ lung linh đèn lồng',
   N'Ngày 1: Hà Nội - Đà Nẵng. Bay vào Đà Nẵng, check-in khách sạn, tham quan bãi biển Mỹ Khê. Buổi tối dạo Phố cổ Hội An ngắm đèn lồng.||Ngày 2: Bà Nà Hills. Tham quan khu du lịch Bà Nà Hills, đi cáp treo, thăm Làng Pháp, cầu Vàng nổi tiếng thế giới.||Ngày 3: Thành phố Đà Nẵng. Tham quan Ngũ Hành Sơn, chùa Linh Ứng, mua sắm và bay về Hà Nội.',
   N'Hà Nội', N'Đà Nẵng', 3, 3490000, 2400000,
   'https://images.unsplash.com/photo-1559592413-7cec4d0cae2b?w=800',
   N'Cầu Vàng Bà Nà Hills||Phố cổ Hội An về đêm||Bãi biển Mỹ Khê||Ngũ Hành Sơn',
   N'Vé máy bay khứ hồi||Khách sạn 3 sao (2 đêm)||Xe đưa đón||Hướng dẫn viên||Vé tham quan||Ăn sáng hàng ngày',
   N'Chi phí cá nhân||Đồ uống trong bữa ăn||Vé cáp treo Bà Nà Hills||Tip cho HDV'),

(2, N'Tour Sapa Săn Mây Fansipan 2N1Đ',
   N'Chinh phục nóc nhà Đông Dương và bản Cát Cát mộng mơ',
   N'Ngày 1: Hà Nội - Sapa. Đi tàu đêm lên Lào Cai, xe đón về Sapa. Thăm bản Cát Cát, ngắm ruộng bậc thang. Buổi tối dạo thị trấn Sapa.||Ngày 2: Fansipan. Lên đỉnh Fansipan bằng cáp treo, chinh phục nóc nhà Đông Dương 3143m. Chiều về Hà Nội.',
   N'Hà Nội', N'Lào Cai - Sapa', 2, 2190000, 1500000,
   'https://images.unsplash.com/photo-1528127269322-539801943592?w=800',
   N'Đỉnh Fansipan 3143m||Ruộng bậc thang mùa vàng||Bản Cát Cát người H''Mông||Chợ đêm Sapa',
   N'Tàu khứ hồi Hà Nội - Lào Cai (ghế nằm)|| Xe đưa đón||HDV địa phương||Khách sạn 1 đêm||Ăn sáng, trưa ngày 2',
   N'Vé cáp treo Fansipan||Vé tham quan bản Cát Cát||Bữa tối||Chi phí cá nhân'),

(1, N'Tour Phú Quốc Thiên Đường Nghỉ Dưỡng 4N3Đ',
   N'Lặn ngắm san hô tại hòn Móng Tay, cáp treo Hòn Thơm dài nhất thế giới',
   N'Ngày 1: TP.HCM - Phú Quốc. Bay ra Phú Quốc, check-in resort 4 sao, tự do khám phá.||Ngày 2: Cáp treo Hòn Thơm. Tham quan Nam Đảo, đi cáp treo Hòn Thơm, tắm biển, snorkeling ngắm san hô.||Ngày 3: Khám phá Bắc Đảo. Chùa Hộ Quốc, Vườn tiêu Phú Quốc, làng chài Hàm Ninh, mua sắm hải sản.||Ngày 4: Về TP.HCM. Sáng tự do, check-out, bay về.',
   N'TP.HCM', N'Kiên Giang - Phú Quốc', 4, 4990000, 3500000,
   'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800',
   N'Cáp treo Hòn Thơm dài nhất TG||Lặn ngắm san hô||Resort 4 sao bãi biển||Vườn tiêu Phú Quốc',
   N'Vé máy bay khứ hồi||Resort 4 sao (3 đêm)||Xe đưa đón||HDV||Vé tham quan||Ăn sáng, 2 bữa',
   N'Vé cáp treo Hòn Thơm||Các tour lặn snorkeling||Chi phí cá nhân||Tip HDV'),

(4, N'Tour Thái Lan Bangkok - Pattaya 5N4Đ',
   N'Khám phá đất nước Chùa Vàng, mua sắm thiên đường và bãi biển Pattaya',
   N'Ngày 1: Hà Nội - Bangkok. Bay Bangkok, thăm Royal Grand Palace, Chùa Phật Ngọc (Wat Phra Kaew).||Ngày 2: Tham quan Bangkok. Chùa Wat Pho, Wat Arun, chợ nổi Damnoen Saduak, shopping Chatuchak.||Ngày 3: Bangkok - Pattaya. Di chuyển Pattaya, show Alcazar, Walking Street.||Ngày 4: Koh Larn. Đảo san hô Koh Larn, tắm biển, snorkeling.||Ngày 5: Pattaya - Bangkok - Hà Nội. Bay về.',
   N'Hà Nội', N'Bangkok - Pattaya, Thái Lan', 5, 8990000, 6500000,
   'https://images.unsplash.com/photo-1508009603885-50cf7c579365?w=800',
   N'Grand Palace Bangkok||Chợ nổi Damnoen Saduak||Bãi biển Pattaya||Đảo Koh Larn||Show Alcazar',
   N'Vé máy bay khứ hồi||Khách sạn 4 sao (4 đêm)||Xe đưa đón Airport||HDV người Việt||Vé tham quan theo chương trình||Ăn sáng hàng ngày',
   N'Hộ chiếu (Passport) cần còn hạn 6 tháng||Vé show Alcazar||Chi phí mua sắm cá nhân||Tip HDV và tài xế'),

(3, N'Tour Hạ Long - Ninh Bình 3N2Đ',
   N'Di sản thiên nhiên Vịnh Hạ Long và cố đô Hoa Lư kỳ vĩ',
   N'Ngày 1: Hà Nội - Hạ Long. Xe đưa đến cảng, lên tàu du lịch 5 sao, tham quan hang Sửng Sốt, chèo kayak.||Ngày 2: Hạ Long. Tham quan Làng chài Cửa Vạn, đảo Ti Tốp, đỉnh đảo ngắm toàn cảnh vịnh.||Ngày 3: Ninh Bình. Tham quan Tràng An, Bích Động, Cố đô Hoa Lư, về Hà Nội.',
   N'Hà Nội', N'Quảng Ninh - Ninh Bình', 3, 3890000, 2700000,
   'https://images.unsplash.com/photo-1473186578172-c141e6798cf4?w=800',
   N'Tàu du lịch 5 sao trên vịnh||Hang Sửng Sốt||Chèo kayak||Tràng An Ninh Bình||Cố đô Hoa Lư',
   N'Xe đưa đón khứ hồi Hà Nội||Phòng cabin trên tàu (2 đêm)||Ăn sáng, trưa, tối theo chương trình||HDV||Vé tham quan',
   N'Vé chèo kayak||Chi phí cá nhân||Mua sắm đặc sản||Tip cho thuyền viên'),

(5, N'Tour Miền Tây Sông Nước Cần Thơ - Rừng Tràm Trà Sư 3N2Đ',
   N'Khám phá chợ nổi Cái Răng, rừng tràm ngập nước mùa nước nổi và ẩm thực miệt vườn',
   N'Ngày 1: TP.HCM - Mỹ Tho - Cần Thơ. Khởi hành đi Tiền Giang, du ngoạn sông Tiền, thưởng thức trái cây miệt vườn, nghe đờn ca tài tử. Chiều về Cần Thơ nhận phòng, dạo bến Ninh Kiều.||Ngày 2: Chợ nổi Cái Răng - Rừng tràm Trà Sư. Sáng sớm tham quan Chợ nổi Cái Răng trải nghiệm giao thương trên sông. Di chuyển qua Châu Đốc, đi thuyền tắc ráng xuyên rừng tràm Trà Sư xanh mướt.||Ngày 3: An Giang - Đồng Tháp - TP.HCM. Viếng miếu Bà Chúa Xứ Núi Sam, ghé làng hoa Sa Đéc, mua đặc sản nem Lai Vung và về lại TP.HCM.',
   N'TP.HCM', N'Cần Thơ - An Giang - Đồng Tháp', 3, 2890000, 1990000,
   'https://images.unsplash.com/photo-1544644181-1484b3fdfc62?w=800',
   N'Chợ nổi Cái Răng sầm uất||Rừng tràm Trà Sư xanh ngút ngàn||Miếu Bà Chúa Xứ Núi Sam||Thưởng thức ẩm thực miệt vườn',
   N'Xe du lịch đời mới máy lạnh||Khách sạn 3-4 sao trung tâm (2 đêm)||Tàu tham quan chợ nổi và thuyền rừng tràm||Ăn sáng và các bữa chính theo tour||HDV bản địa tận tâm||Bảo hiểm du lịch',
   N'Chi phí cá nhân ngoài chương trình||Đồ uống trong bữa ăn||Tiền tip cho tổ phục vụ'),

(1, N'Tour Khám Phá Quy Nhơn - Phú Yên Kỳ Co Eo Gió 4N3Đ',
   N'Thiên đường biển đảo Kỳ Co hoang sơ, check-in Eo Gió và Gành Đá Đĩa độc nhất vô nhị',
   N'Ngày 1: Hà Nội/TP.HCM - Quy Nhơn. Bay đến Quy Nhơn, viếng chùa Thiên Hưng, ngắm hoàng hôn đồi cát Phương Mai. Tối thưởng thức hải sản tươi sống.||Ngày 2: Kỳ Co - Eo Gió - Lặn ngắm san hô. Cano ra bãi biển Kỳ Co trong vắt, lặn ngắm rạn san hô Bãi Dứa. Chiều dạo cung đường ven biển Eo Gió hùng vĩ.||Ngày 3: Phú Yên - Gành Đá Đĩa - Hoa Vàng Trên Cỏ Xanh. Khám phá kiệt tác thiên nhiên Gành Đá Đĩa, bãi Xép thơ mộng bối cảnh phim, ngọn hải đăng Đại Lãnh - điểm cực Đông đón bình minh đầu tiên.||Ngày 4: Quy Nhơn - Tháp Đôi - Bay về. Thăm Tháp Đôi Chăm Pa cổ kính, mua đặc sản bánh ít lá gai, nem Chợ Huyện và kết thúc hành trình.',
   N'Hà Nội', N'Bình Định - Phú Yên', 4, 4290000, 2990000,
   'https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800',
   N'Bãi biển Kỳ Co Maldives Việt Nam||Eo Gió con đường ven biển ngoạn mục||Gành Đá Đĩa kiệt tác tổ ong đá||Hải đăng Mũi Điện đón bình minh cực Đông',
   N'Vé máy bay khứ hồi tiêu chuẩn||Resort 3 sao sát biển (3 đêm)||Cano siêu tốc ra đảo Kỳ Co||Vé tham quan các thắng cảnh||Bữa ăn hải sản tươi ngon||HDV thuyết minh nhiệt tình',
   N'Chi phí lặn bình khí chuyên sâu||Chi phí cá nhân phát sinh||Thuế VAT'),

(2, N'Tour Khám Phá Hà Giang - Đèo Mã Pí Lèng - Sông Nho Quế 3N2Đ',
   N'Chinh phục một trong tứ đại đỉnh đèo hiểm trở nhất Việt Nam và du thuyền hẻm Tu Sản',
   N'Ngày 1: Hà Nội - Cổng trời Quản Bạ - Yên Minh. Khởi hành sớm từ Hà Nội, vượt dốc Bắc Sum, dừng chân Cổng trời Quản Bạ ngắm Núi Đôi cô Tiên, chiều tối đến thị trấn Yên Minh.||Ngày 2: Đồng Văn - Đèo Mã Pí Lèng - Đi thuyền sông Nho Quế. Thăm Cột cờ Lũng Cú cực Bắc Tổ quốc, dinh thự Vua Mèo họ Vương, chinh phục Đèo Mã Pí Lèng hùng vĩ, chèo thuyền ngắm hẻm vực Tu Sản sâu nhất Đông Nam Á.||Ngày 3: Đồng Văn - Chợ phiên - Hà Nội. Dạo phố cổ Đồng Văn sáng sớm, thưởng thức cà phê phố cổ, mua sắm thổ cẩm H''Mông và trở về Hà Nội lúc chiều muộn.',
   N'Hà Nội', N'Hà Giang - Đồng Văn - Mèo Vạc', 3, 2690000, 1890000,
   'https://images.unsplash.com/photo-1570789210967-2cac24afeb00?w=800',
   N'Hẻm vực Tu Sản sâu nhất Đông Nam Á||Đèo Mã Pí Lèng hùng tráng||Cột cờ Lũng Cú cực Bắc thiêng liêng||Bản làng và hoa tam giác mạch',
   N'Xe du lịch cao cấp đưa đón Hà Nội - Hà Giang||Khách sạn tiện nghi tại Đồng Văn (2 đêm)||Thuyền du ngoạn sông Nho Quế||Vé thắng cảnh toàn tuyến||Các bữa ăn đặc sản núi rừng||HDV am hiểu văn hóa vùng cao',
   N'Đồ uống gọi thêm trong bữa||Xe ôm xuống bến thuyền sông Nho Quế (nếu không đi bộ)||Tip HDV'),

(3, N'Tour Cố Đô Huế - Động Phong Nha Kỳ Vĩ 4N3Đ',
   N'Hành trình di sản văn hóa thế giới miền Trung, lăng tẩm trầm mặc và hang động tráng lệ',
   N'Ngày 1: Hà Nội/TP.HCM - Huế mộng mơ. Đáp chuyến bay đến Huế, check-in khách sạn, nghe ca Huế trên sông Hương và thả hoa đăng cầu may mắn.||Ngày 2: Đại Nội Hoàng Cung - Lăng Tự Đức - Lăng Khải Định. Thăm Ngọ Môn, Điện Thái Hòa, Tử Cấm Thành, chiêm ngưỡng kiến trúc tinh xảo của các lăng vua triều Nguyễn và chùa Thiên Mụ cổ kính.||Ngày 3: Huế - Quảng Bình - Động Phong Nha. Khởi hành đi Quảng Bình theo đường Trường Sơn lịch sử, đi thuyền ngược sông Son vào thám hiểm Động Phong Nha với thạch nhũ huyền ảo triệu năm tuổi.||Ngày 4: Chợ Đông Ba - Bay về. Thưởng thức bún bò Huế, bánh bèo nậm lọc, mua mè xửng, nón bài thơ tại chợ Đông Ba trước khi ra sân bay.',
   N'Hà Nội', N'Thừa Thiên Huế - Quảng Bình', 4, 3690000, 2590000,
   'https://images.unsplash.com/photo-1583417319070-4a69db38a482?w=800',
   N'Đại Nội Hoàng Cung triều Nguyễn di sản UNESCO||Động Phong Nha kỳ quan đệ nhất động||Du thuyền nghe ca Huế sông Hương||Ẩm thực cung đình Huế đặc sắc',
   N'Vé máy bay khứ hồi||Khách sạn 4 sao trung tâm TP Huế||Thuyền rồng sông Hương và thuyền sông Son||Toàn bộ vé tham quan theo lịch trình||Ăn sáng buffet + các bữa chính tiêu chuẩn cao||HDV chuyên nghiệp miền Trung',
   N'Chi phí cá nhân ngoài lịch trình||Đồ uống trong bữa ăn||Phí bảo hiểm quốc tế (nếu có)'),

(4, N'Tour Du Lịch Singapore - Malaysia Đẳng Cấp 5N4Đ',
   N'Khám phá đảo quốc sư tử xanh sạch nhất thế giới và thủ đô Kuala Lumpur sôi động',
   N'Ngày 1: Hà Nội/TP.HCM - Singapore. Bay đến sân bay Changi hiện đại hàng đầu thế giới, tham quan thác nước Jewel Changi, công viên Sư tử biển Merlion Park, ngắm vịnh Marina Bay.||Ngày 2: Gardens by the Bay - Đảo Sentosa. Khám phá khu vườn siêu cây khổng lồ Gardens by the Bay, thăm đảo Sentosa, Universal Studios (bên ngoài), sòng bài Marina Bay Sands. Chiều khởi hành qua biên giới Malaysia sang Johor Bahru.||Ngày 3: Malacca - Cổ trấn di sản. Tham quan thành phố cổ Malacca với Pháo đài cổ Bồ Đào Nha A Famosa, Quảng trường Hà Lan đỏ rực, chùa Cheng Hoon Teng. Chiều di chuyển về thủ đô Kuala Lumpur.||Ngày 4: Kuala Lumpur - Tháp Đôi Petronas - Động Batu. Chiêm ngưỡng biểu tượng tháp đôi Petronas Twin Towers, chinh phục 272 bậc thang cầu vồng tại thánh địa Động Batu của người Hindu. Tối dạo phố ẩm thực Jalan Alor.||Ngày 5: Cung điện Hoàng Gia - TP.HCM/Hà Nội. Thăm Cung điện Hoàng Gia Malaysia, thành phố thông minh Putrajaya trước khi ra sân bay quốc tế KLIA bay về Việt Nam.',
   N'Hà Nội', N'Singapore - Malaysia', 5, 10990000, 8490000,
   'https://images.unsplash.com/photo-1525625293386-3f8f99389edd?w=800',
   N'Thác nước trong nhà Jewel Changi độc đáo||Gardens by the Bay vườn siêu cây kỳ quan||Tháp đôi Petronas biểu tượng Malaysia||Thành phố cổ di sản Malacca',
   N'Vé máy bay khứ hồi quốc tế (gồm 20kg ký gửi)||Khách sạn 3-4 sao tiện nghi (4 đêm)||Xe du lịch đời mới máy lạnh phục vụ suốt tuyến||Vé tham quan các điểm theo chương trình||Các bữa ăn đa dạng chuẩn quốc tế||HDV tiếng Việt nhiệt huyết theo suốt tuyến||Bảo hiểm du lịch quốc tế hạn mức cao',
   N'Hộ chiếu (còn hạn tối thiểu 6 tháng)||Tiền tip bắt buộc cho tài xế & HDV (5 USD/người/ngày)||Chi phí mua sắm cá nhân');
GO

-- Lịch khởi hành (Bao gồm lịch Đã hoàn thành COMPLETED, Đang diễn ra IN_PROGRESS, và Sắp khởi hành NOT_STARTED)
INSERT INTO TOUR_SCHEDULES (tour_id, guide_id, departure_date, return_date, max_slots, booked_slots, trip_status) VALUES
(1, 3, DATEADD(day, -7, GETDATE()), DATEADD(day, -4, GETDATE()), 30, 5, 'COMPLETED'),     -- Schedule 1: Đã kết thúc (để khách đánh giá)
(1, 4, DATEADD(day, 15, GETDATE()), DATEADD(day, 18, GETDATE()), 25, 4, 'NOT_STARTED'),    -- Schedule 2: Sắp khởi hành
(2, 3, DATEADD(day, -5, GETDATE()), DATEADD(day, -3, GETDATE()), 20, 2, 'COMPLETED'),     -- Schedule 3: Đã kết thúc
(2, 4, DATEADD(day, 20, GETDATE()), DATEADD(day, 22, GETDATE()), 25, 0, 'NOT_STARTED'),    -- Schedule 4
(3, 3, DATEADD(day, 10, GETDATE()), DATEADD(day, 14, GETDATE()), 30, 3, 'NOT_STARTED'),    -- Schedule 5
(4, 4, DATEADD(day, -2, GETDATE()), DATEADD(day, 2,  GETDATE()), 20, 5, 'IN_PROGRESS'),    -- Schedule 6: Đang diễn ra
(5, 3, DATEADD(day, 25, GETDATE()), DATEADD(day, 28, GETDATE()), 30, 0, 'NOT_STARTED'),    -- Schedule 7
(6, 3, DATEADD(day, -6, GETDATE()), DATEADD(day, -3, GETDATE()), 25, 3, 'COMPLETED'),     -- Schedule 8: Đã kết thúc
(6, 4, DATEADD(day, 18, GETDATE()), DATEADD(day, 21, GETDATE()), 25, 0, 'NOT_STARTED'),    -- Schedule 9
(7, 4, DATEADD(day, -8, GETDATE()), DATEADD(day, -4, GETDATE()), 20, 2, 'COMPLETED'),     -- Schedule 10: Đã kết thúc
(7, 3, DATEADD(day, 22, GETDATE()), DATEADD(day, 26, GETDATE()), 20, 0, 'NOT_STARTED'),    -- Schedule 11
(8, 3, DATEADD(day, -5, GETDATE()), DATEADD(day, -2, GETDATE()), 18, 2, 'COMPLETED'),     -- Schedule 12: Đã kết thúc
(8, 4, DATEADD(day, 16, GETDATE()), DATEADD(day, 19, GETDATE()), 18, 0, 'NOT_STARTED'),    -- Schedule 13
(9, 4, DATEADD(day, 9,  GETDATE()), DATEADD(day, 13, GETDATE()), 25, 0, 'NOT_STARTED'),    -- Schedule 14
(9, 3, DATEADD(day, 24, GETDATE()), DATEADD(day, 28, GETDATE()), 25, 0, 'NOT_STARTED'),    -- Schedule 15
(10, 3, DATEADD(day, -9, GETDATE()), DATEADD(day, -4, GETDATE()), 20, 3, 'COMPLETED'),    -- Schedule 16: Đã kết thúc
(10, 4, DATEADD(day, 28, GETDATE()), DATEADD(day, 33, GETDATE()), 20, 0, 'NOT_STARTED');   -- Schedule 17
GO

-- Voucher / Mã khuyến mãi (Toàn bộ theo %)
INSERT INTO VOUCHERS (code, description, discount_type, discount_value, min_order_value, max_discount, usage_limit, start_date, end_date) VALUES
('WELCOME10',  N'Giảm 10% cho khách hàng mới',          'PERCENT', 10, 1000000, 500000, 100, CAST(GETDATE() AS DATE), DATEADD(month, 3, GETDATE())),
('SUMMER20',   N'Ưu đãi hè - Giảm 20% đơn từ 5 triệu', 'PERCENT', 20, 5000000, 1000000, 50, CAST(GETDATE() AS DATE), DATEADD(month, 1, GETDATE())),
('SAVE15',     N'Ưu đãi tri ân - Giảm 15% cho mọi đơn từ 2 triệu', 'PERCENT', 15, 2000000, 500000, 200, CAST(GETDATE() AS DATE), DATEADD(month, 6, GETDATE())),
('VIP30',      N'Khách VIP - Giảm 30%',                  'PERCENT', 30, 10000000, 3000000, 10, CAST(GETDATE() AS DATE), DATEADD(month, 2, GETDATE())),
('BIENDAO15',  N'Ưu đãi tour biển - Giảm 15%',          'PERCENT', 15, 3000000, 800000, 50, CAST(GETDATE() AS DATE), DATEADD(month, 2, GETDATE()));
GO

-- Một số booking mẫu đồng bộ khớp với số chỗ đã đặt ở lịch khởi hành
INSERT INTO BOOKINGS (booking_code, user_id, schedule_id, booking_date, adult_count, child_count, original_price, discount_amount, total_price, status, contact_name, contact_phone, contact_email) VALUES
('TOUR-0001', 5, 1,  DATEADD(day, -10, GETDATE()), 2, 1, 9380000, 0, 9380000, 'PAID', N'Phạm Thị Hoa', '0945678901', 'customer1@travel.com'),
('TOUR-0002', 6, 3,  DATEADD(day, -8, GETDATE()),  1, 0, 2190000, 219000, 1971000, 'PAID', N'Nguyễn Văn Bình', '0956789012', 'customer2@travel.com'),
('TOUR-0003', 7, 5,  GETDATE(),                    3, 0, 14970000, 500000, 14470000, 'PENDING', N'Lê Thị Mai', '0967890123', 'customer3@travel.com'),
('TOUR-0004', 5, 2,  DATEADD(day, -2, GETDATE()),  2, 0, 6980000, 0, 6980000, 'PAID', N'Phạm Thị Hoa', '0945678901', 'customer1@travel.com'),
('TOUR-0005', 6, 2,  DATEADD(day, -1, GETDATE()),  2, 0, 6980000, 0, 6980000, 'PAID', N'Nguyễn Văn Bình', '0956789012', 'customer2@travel.com'),
('TOUR-0006', 7, 6,  DATEADD(day, -3, GETDATE()),  2, 1, 24480000, 1000000, 23480000, 'PAID', N'Lê Thị Mai', '0967890123', 'customer3@travel.com'),
-- Đơn hàng cho tài khoản đang đăng nhập (user_id = 8) & user 5 để thử nghiệm tính năng Đánh giá:
('TOUR-0007', 8, 1,  DATEADD(day, -9, GETDATE()),  2, 0, 6980000, 0, 6980000, 'PAID', N'Nguyễn Văn Gia Đạt', '0987654321', 'datdep8281@gmail.com'),
('TOUR-0008', 8, 6,  DATEADD(day, -3, GETDATE()),  1, 0, 8990000, 0, 8990000, 'PAID', N'Nguyễn Văn Gia Đạt', '0987654321', 'datdep8281@gmail.com'),
('TOUR-0009', 8, 17, DATEADD(day, -1, GETDATE()),  2, 0, 21980000, 2198000, 19782000, 'PAID', N'Nguyễn Văn Gia Đạt', '0987654321', 'datdep8281@gmail.com'),
('TOUR-0010', 5, 8,  DATEADD(day, -7, GETDATE()),  2, 0, 4380000, 0, 4380000, 'PAID', N'Phạm Thị Hoa', '0945678901', 'customer1@travel.com'),
('TOUR-0011', 6, 10, DATEADD(day, -9, GETDATE()),  2, 0, 8580000, 0, 8580000, 'PAID', N'Nguyễn Văn Bình', '0956789012', 'customer2@travel.com'),
('TOUR-0012', 7, 12, DATEADD(day, -6, GETDATE()),  2, 0, 5380000, 0, 5380000, 'PAID', N'Lê Thị Mai', '0967890123', 'customer3@travel.com'),
('TOUR-0013', 5, 16, DATEADD(day, -10, GETDATE()), 2, 0, 21980000, 0, 21980000, 'PAID', N'Phạm Thị Hoa', '0945678901', 'customer1@travel.com');
GO

-- Dữ liệu payment mẫu cho booking đã PAID
INSERT INTO PAYMENTS (booking_id, txn_ref, transaction_no, amount, payment_method, payment_status, bank_code, notes) VALUES
(1, 'TXN-20241001-001', 'VNP-001-MOCK', 9380000,  'MOCK_PAYMENT', 'SUCCESS', 'NCB',   N'Thanh toán thành công'),
(2, 'TXN-20241001-002', 'VNP-002-MOCK', 1971000,  'MOCK_PAYMENT', 'SUCCESS', 'VIETCOMBANK', N'Thanh toán thành công - Có áp dụng voucher WELCOME10'),
(4, 'TXN-20241001-004', 'VNP-004-MOCK', 6980000,  'MOCK_PAYMENT', 'SUCCESS', 'TECHCOMBANK', N'Thanh toán thành công'),
(7, 'TXN-20241001-007', 'VNP-007-MOCK', 6980000,  'MOCK_PAYMENT', 'SUCCESS', 'MBBANK', N'Thanh toán thành công'),
(8, 'TXN-20241001-008', 'VNP-008-MOCK', 8990000,  'MOCK_PAYMENT', 'SUCCESS', 'BIDV', N'Thanh toán thành công'),
(9, 'TXN-20241001-009', 'VNP-009-MOCK', 19782000, 'MOCK_PAYMENT', 'SUCCESS', 'VPBANK', N'Thanh toán thành công'),
(10, 'TXN-20241001-010', 'VNP-010-MOCK', 4380000, 'MOCK_PAYMENT', 'SUCCESS', 'ACB', N'Thanh toán thành công'),
(11, 'TXN-20241001-011', 'VNP-011-MOCK', 8580000, 'MOCK_PAYMENT', 'SUCCESS', 'VIETINBANK', N'Thanh toán thành công'),
(12, 'TXN-20241001-012', 'VNP-012-MOCK', 5380000, 'MOCK_PAYMENT', 'SUCCESS', 'TPBANK', N'Thanh toán thành công'),
(13, 'TXN-20241001-013', 'VNP-013-MOCK', 21980000, 'MOCK_PAYMENT', 'SUCCESS', 'VIETCOMBANK', N'Thanh toán thành công');
GO

-- Dữ liệu review mẫu công khai trên trang chi tiết tour
INSERT INTO REVIEWS (booking_id, tour_id, user_id, rating, guide_rating, comment, is_visible) VALUES
(1, 1, 5, 5, 5, N'Tour tuyệt vời! Hướng dẫn viên nhiệt tình và chuyên nghiệp. Bà Nà Hills rất đẹp, cầu Vàng ấn tượng. Sẽ đặt lại lần sau!', 1),
(2, 2, 6, 4, 4, N'Cảnh Sapa rất đẹp, đặc biệt là ruộng bậc thang mùa lúa vàng. Chỉ tiếc thời tiết hơi sương mù nên không thấy rõ đỉnh Fansipan.', 1),
(11, 7, 6, 5, 5, N'Quy Nhơn - Phú Yên biển trong vắt nhìn thấy đáy, hải sản siêu tươi ngon và rẻ. Hướng dẫn viên chụp ảnh cho đoàn rất có tâm!', 1),
(12, 8, 7, 5, 5, N'Mã Pí Lèng hùng vĩ ngoạn mục, đi thuyền trên hẻm vực Tu Sản - sông Nho Quế màu nước xanh ngọc bích như tiên cảnh!', 1),
(13, 10, 5, 5, 5, N'Tour Singapore Malaysia dịch vụ chuẩn quốc tế, khách sạn sạch đẹp, xe đưa đón đúng giờ. Gia đình mình rất hài lòng!', 1);
GO

-- Voucher usage
INSERT INTO VOUCHER_USAGE (voucher_id, user_id, booking_id) VALUES
(1, 6, 2),
(2, 8, 9);
GO

-- Cập nhật used_count cho voucher đã dùng
UPDATE VOUCHERS SET used_count = 1 WHERE code IN ('WELCOME10', 'SUMMER20');
GO

PRINT 'Database TourManagementDB created successfully with full seed data!';
GO
