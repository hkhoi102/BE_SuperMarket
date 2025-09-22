 n                                                                                 # Smart Retail Backend - User Service APIs

## Tổng quan
- **Base URL Gateway**: `http://localhost:8085`
- **Base URL Direct**: `http://localhost:8082`
- **Port**: 8082
- **Database**: MySQL `user_db`

## Cài đặt và chạy
1. **Chạy theo thứ tự**:
   - Discovery Server (8761)
   - User Service (8082)
   - Auth Service (8081)
   - API Gateway (8085)

2. **Cấu hình SMTP** (trong `application.properties`):
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_GMAIL@gmail.com
spring.mail.password=APP_PASSWORD_16_KY_TU
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.from=YOUR_GMAIL@gmail.com
```

## Danh sách API

### 1. API Công khai (Không cần JWT)

#### 1.1 Health Check
- **GET** `/api/users/health`
- **Response**: `"User Service is running!"`

#### 1.2 Đăng ký tài khoản
- **POST** `/api/users/register`
- **Body**:
```json
{
  "fullName": "Nguyen Van A",
  "email": "a@example.com",
  "password": "123456",
  "phoneNumber": "0912345678"
}
```
- **Response**: UserInfo với `active: false`
- **Lưu ý**: OTP sẽ được gửi qua email

#### 1.3 Xác thực đăng nhập
- **POST** `/api/users/verify`
- **Body**:
```json
{
  "email": "a@example.com",
  "password": "123456"
}
```
- **Response**: UserInfo (chỉ khi `active: true`)

#### 1.4 Kích hoạt tài khoản
- **POST** `/api/users/activate`
- **Body**:
```json
{
  "email": "a@example.com",
  "otp": "123456"
}
```
- **Response**: 200 OK

#### 1.5 Gửi lại OTP
- **POST** `/api/users/resend-otp`
- **Body**:
```json
{
  "email": "a@example.com"
}
```
- **Response**: 200 OK

#### 1.6 Quên mật khẩu
- **POST** `/api/users/forgot-password`
- **Body**:
```json
{
  "email": "a@example.com"
}
```
- **Response**: 200 OK, OTP gửi qua email

#### 1.7 Đặt lại mật khẩu
- **POST** `/api/users/reset-password`
- **Body**:
```json
{
  "email": "a@example.com",
  "otp": "123456",
  "newPassword": "newpass123"
}
```
- **Response**: 200 OK

---

### 2. API Cần JWT (Profile Management)

#### 2.1 Lấy thông tin cá nhân
- **GET** `/api/users/me`
- **Headers**: `Authorization: Bearer <accessToken>`
- **Response**:
```json
{
  "id": 1,
  "fullName": "Nguyen Van A",
  "email": "a@example.com",
  "role": "USER",
  "phoneNumber": "0912345678",
  "active": true
}
```

#### 2.2 Cập nhật hồ sơ
- **PUT** `/api/users/me`
- **Headers**: `Authorization: Bearer <accessToken>`
- **Body**:
```json
{
  "fullName": "Nguyen Van B",
  "phoneNumber": "0912345679"
}
```
- **Response**: UserInfo đã cập nhật

#### 2.3 Đổi mật khẩu
- **PUT** `/api/users/me/change-password`
- **Headers**: `Authorization: Bearer <accessToken>`
- **Body**:
```json
{
  "currentPassword": "123456",
  "newPassword": "newpass123"
}
```
- **Response**: 200 OK
- **Lỗi**: 400 "Current password incorrect"

---

### 3. API Quản trị (Admin/Manager)

#### 3.1 Danh sách người dùng
- **GET** `/api/users`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN hoặc MANAGER
- **Query Parameters**:
  - `q`: Từ khóa tìm kiếm (email/fullName)
  - `page`: Số trang (0-based)
  - `size`: Kích thước trang
  - `sort`: Sắp xếp (vd: `id,desc`)
- **Ví dụ**: `/api/users?q=anh&page=0&size=10&sort=id,desc`
- **Response**:
```json
{
  "content": [
    {
      "id": 1,
      "fullName": "Admin",
      "email": "admin@example.com",
      "role": "ADMIN",
      "phoneNumber": "0912345678",
      "active": true
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "number": 0,
  "size": 10
}
```

#### 3.2 Lấy chi tiết user
- **GET** `/api/users/{id}`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN hoặc MANAGER
- **Response**: UserInfo

#### 3.3 Tạo user mới
- **POST** `/api/users`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN hoặc MANAGER
- **Body**:
```json
{
  "fullName": "User B",
  "email": "userb@example.com",
  "password": "123456",
  "phoneNumber": "0911111111",
  "role": "USER"
}
```
- **Response**: UserInfo đã tạo

#### 3.4 Cập nhật thông tin user
- **PUT** `/api/users/{id}`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN hoặc MANAGER
- **Body**:
```json
{
  "fullName": "User B Updated",
  "email": "userb@example.com",
  "phoneNumber": "0911111111",
  "role": "MANAGER"
}
```
- **Response**: UserInfo đã cập nhật

#### 3.5 Vô hiệu hóa user
- **DELETE** `/api/users/{id}`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN
- **Response**: 200 OK

#### 3.6 Cập nhật trạng thái
- **PATCH** `/api/users/{id}/status`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN hoặc MANAGER
- **Body**:
```json
{
  "active": true
}
```
- **Response**: 200 OK

#### 3.7 Cập nhật quyền
- **PATCH** `/api/users/{id}/role`
- **Headers**: `Authorization: Bearer <adminToken>`
- **Quyền**: ADMIN
- **Body**:
```json
{
  "role": "ADMIN"
}
```
- **Response**: 200 OK

---

## Hướng dẫn test Postman

### Bước 1: Đăng ký và kích hoạt
1. **Đăng ký**:
   - POST `http://localhost:8085/api/users/register`
   - Body: JSON với fullName, email, password, phoneNumber
   - Kiểm tra email nhận OTP

2. **Kích hoạt**:
   - POST `http://localhost:8085/api/users/activate`
   - Body: email + OTP từ email

### Bước 2: Đăng nhập lấy token
- POST `http://localhost:8085/api/auth/login`
- Body: email + password
- Copy `accessToken` và `refreshToken`

### Bước 3: Test API cần JWT
- Thêm header: `Authorization: Bearer <accessToken>`
- Test các endpoint: `/me`, `/me/change-password`

### Bước 4: Test API Admin (cần role ADMIN)
- Tạo tài khoản ADMIN: vào DB update `role = 'ADMIN'`
- Đăng nhập lại để nhận JWT với role ADMIN
- Test các endpoint quản trị

---

## Quyền và Role

### Role Hierarchy
- **USER**: Chỉ quản lý hồ sơ cá nhân
- **MANAGER**: Quản lý user + cập nhật trạng thái
- **ADMIN**: Toàn quyền (tạo, xóa, đổi role)

### Kiểm tra quyền
- Token USER gọi `GET /api/users` → 403 Forbidden
- Token ADMIN gọi `GET /api/users` → 200 OK

---

## Lỗi thường gặp

### Validation Errors
- `Email already exists`: Email đã tồn tại
- `Phone already exists`: Số điện thoại đã tồn tại
- `Account not activated`: Tài khoản chưa kích hoạt
- `Invalid OTP`: Mã OTP sai
- `OTP expired`: Mã OTP hết hạn (5 phút)

### Authentication Errors
- `401 Unauthorized`: Thiếu hoặc sai JWT
- `403 Forbidden`: Không đủ quyền truy cập

### Service Errors
- `503 Service Unavailable`: Service không khả dụng
- Kiểm tra Eureka UI: http://localhost:8761

---

## Lưu ý quan trọng

### JWT Token
- Access Token: Hết hạn theo `app.jwt.expiration` (mặc định 1 giờ)
- Refresh Token: Hết hạn theo `app.jwt.refreshExpiration` (mặc định 14 ngày)

### OTP
- Hết hạn sau 5 phút
- Gửi qua email (cần cấu hình SMTP đúng)
- Với Gmail: Bắt buộc dùng App Password

### Database
- Tự động tạo bảng `users` với `spring.jpa.hibernate.ddl-auto=update`
- Các trường: id, fullName, email, passwordHash, role, phoneNumber, active, otp, otpExpiresAt, createdAt

### Security
- Tất cả API (trừ public) yêu cầu JWT hợp lệ
- Role-based access control với `@PreAuthorize`
- Password được mã hóa bằng BCrypt
