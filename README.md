# HỆ THỐNG QUẢN LÝ CHUNG CƯ & PHÒNG TRỌ (BACKEND)

Dự án Backend cung cấp giải pháp quản lý toàn diện cho các tòa nhà, chung cư mini hoặc hệ thống phòng trọ. Hệ thống được xây dựng trên nền tảng **Java 21 (Spring Boot)**, sử dụng **PostgreSQL** để lưu trữ dữ liệu và **Redis** để tối ưu hóa hiệu năng.

Hệ thống tích hợp các module: Quản lý cư dân, hợp đồng, tính toán hóa đơn điện nước tự động theo bậc thang và thanh toán trực tuyến qua **VNPay**.

-----

## 1\. Tổng quan kỹ thuật và Cơ sở dữ liệu

### 1.1. Công nghệ sử dụng (Tech Stack)

* **Core Framework:** Java 21, Spring Boot 3.x (Web, Security, JPA, Mail).
* **Database:** PostgreSQL 14+ (Quản lý dữ liệu quan hệ).
* **Cache & Session:** Redis 6+ (Lưu trữ Token, caching dữ liệu tạm thời).
* **API Documentation:** Springdoc OpenAPI 2.8.13 (Swagger UI).
* **Payment Gateway:** VNPay Sandbox (Môi trường giả lập thanh toán).
* **Notification:** SMTP (Gmail App Password) cho việc xác thực tài khoản.
* **Migration/Versioning:** Liquibase (Quản lý thay đổi cấu trúc Database).

### 1.2. Lược đồ Cơ sở dữ liệu (Database Schema)

Cấu trúc dữ liệu được thiết kế chuẩn hóa, đảm bảo tính toàn vẹn dữ liệu với đầy đủ các ràng buộc (Foreign Key, Unique Index, Check Constraint). Các bảng chính bao gồm:

**A. Quản lý người dùng & Phân quyền**

* **Users:** Lưu trữ thông tin định danh (Username, mật khẩu mã hóa, Email, SĐT, CCCD/CMND). Phân quyền theo vai trò: Admin, Landlord, Renter.

**B. Quản lý bất động sản**

* **Floors:** Quản lý danh sách tầng trong tòa nhà.
* **Rooms:** Thông tin chi tiết phòng (Diện tích, loại phòng, giá thuê, trạng thái, hình ảnh). Liên kết 1-n với Floors.
* **Assets:** Quản lý tài sản (Điều hòa, nội thất...). Theo dõi trạng thái (Đang sử dụng, Hỏng, Đã thanh lý).

**C. Nghiệp vụ thuê & Hợp đồng**

* **Contracts:** Quản lý vòng đời hợp đồng thuê (Thời hạn, tiền cọc, liên kết Người thuê - Phòng).

**D. Tài chính & Dịch vụ**

* **Pricing Tiers:** Cấu hình bảng giá điện/nước theo bậc thang (Lũy tiến).
* **Bills:** Hóa đơn thanh toán hàng tháng. Lưu trữ chỉ số điện/nước, thành tiền chi tiết và trạng thái thanh toán.

**E. Hệ thống thông báo**

* **Notifications:** Nội dung thông báo từ ban quản lý.
* **Notification Read Status:** Theo dõi trạng thái đã đọc của người dùng.

### 1.3. Dữ liệu khởi tạo (Seed Data)

Hệ thống cung cấp sẵn file `dummy.sql` chứa dữ liệu mẫu phục vụ quá trình phát triển và kiểm thử, bao gồm: Tài khoản mẫu, dữ liệu phòng/tầng, hợp đồng và lịch sử hóa đơn.

Để nạp dữ liệu:

```bash
psql -U postgres -d postgres -f dummy.sql
```

-----

## 2\. Hướng dẫn cài đặt và Triển khai

### 2.1. Yêu cầu môi trường

* Java Development Kit (JDK) 21
* Docker & Docker Compose (Khuyên dùng)
* Maven

### 2.2. Thiết lập Database & Redis

Sử dụng Docker để khởi tạo nhanh môi trường:

```bash
# Khởi chạy PostgreSQL
docker run --name apartment_postgres -d \
  -e POSTGRES_PASSWORD=your-secure-password \
  -p 5432:5432 postgres:14

# Khởi chạy Redis
docker run --name apartment_redis -d \
  -p 6379:6379 redis redis-server --requirepass your-redis-password
```

### 2.3. Cấu hình biến môi trường

Tạo file `.env` tại thư mục gốc của dự án:

```properties
API_VERSION=v1

# Cấu hình Database
DB_URL=jdbc:postgresql://localhost:5432/postgres
DB_USER=postgres
DB_PASS=your-secure-password

# Cấu hình chung
DOC_URL=http://localhost:8080

# Cấu hình bảo mật JWT
# LƯU Ý: SECRET_KEY bắt buộc phải có độ dài tối thiểu 32 bytes (HS256).
SECRET_KEY=your-32-byte-secure-secret-key-string-here
EXPIRE_ACCESS_TIME=60000000
EXPIRE_REFRESH_TIME=300000000

# Cấu hình Redis
REDIS_URL=redis://default:your-redis-password@localhost:6379
REDIS_TIMEOUT=7

# VNPay Sandbox (Cần cấu hình trên dashboard VNPay trước)
VNPAY.TMNCODE=your-tmn-code
VNPAY.HASHSECRET=your-hash-secret

# Callback URL cho Frontend
FE_URL=https://your-frontend-domain.com/

# Cấu hình Email (SMTP)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.ssl.trust=smtp.gmail.com
```

### 2.4. Biên dịch và Khởi chạy

```bash
./mvnw clean install
./mvnw spring-boot:run
```

-----

## 3\. Hướng dẫn sử dụng API

Sau khi khởi động server, truy cập tài liệu API tại:

> URL: `http://localhost:8080/swagger-ui/index.html`

### 3.1. Cấu hình VNPay (Bắt buộc)

Trước khi thực hiện chức năng thanh toán, bạn **bắt buộc phải cấu hình IPN URL và Return URL** trên trang quản trị Sandbox của VNPay để hệ thống có thể nhận phản hồi giao dịch.

* **Tài liệu hướng dẫn cấu hình chi tiết:**
  [Kết nối Cổng thanh toán VNPAY](https://sandbox.vnpayment.vn/apis/docs/thanh-toan-pay/pay.html)

Quy trình thanh toán trên hệ thống:

1.  Người dùng tạo yêu cầu thanh toán hóa đơn.
2.  Backend trả về URL điều hướng sang VNPay Sandbox.
3.  Người dùng thực hiện giao dịch giả lập.
4.  VNPay gọi về URL đã cấu hình (IPN) để cập nhật trạng thái hóa đơn trên Database.

### 3.2. Chức năng gửi Email

Hệ thống sử dụng SMTP (Gmail) để gửi email trong trường hợp:

* **Đăng ký phòng trọ:** 
Người thuê gửi yêu cầu: Chủ trọ và người thuê nhận được email thông báo.

* **Chấp nhận phòng trọ**
Chủ trọ accept trên hệ thống: Người thuê nhận được email đã accept với tài khoản và mật khẩu được gửi từ hệ thống

Đảm bảo `spring.mail.username` và `spring.mail.password` (App Password) trong file `.env` là của chủ trọ để chức năng này hoạt đông chính xác.