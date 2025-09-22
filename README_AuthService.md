### Smart Retail Backend – Hướng dẫn chạy và test API

#### Kiến trúc
- Discovery Server (Eureka): 8761
- User Service: 8082 (quản lý người dùng, đăng ký, OTP email, kích hoạt)
- Auth Service: 8081 (đăng nhập/đăng ký, phát hành JWT, ủy quyền sang User Service)
- API Gateway: 8085 (route `/api/auth/**`, `/api/users/**`)

#### Yêu cầu môi trường
- Java 17
- Maven (đã có `mvnw`/`mvnw.cmd` trong repo)
- MySQL 8+ (mặc định: `root/sapassword` – chỉnh trong `application.properties` nếu khác)

#### Cấu hình quan trọng
- `user-service/src/main/resources/application.properties`
  - MySQL: `spring.datasource.*` (DB `user_db` sẽ tự tạo)
  - JPA: `spring.jpa.hibernate.ddl-auto=update`
  - SMTP (gửi OTP email):
    ```properties
    spring.mail.host=smtp.gmail.com
    spring.mail.port=587
    spring.mail.username=YOUR_GMAIL@gmail.com
    spring.mail.password=APP_PASSWORD_16_CHU
    spring.mail.properties.mail.smtp.auth=true
    spring.mail.properties.mail.smtp.starttls.enable=true
    spring.mail.from=YOUR_GMAIL@gmail.com
    ```
    - Với Gmail: Bắt buộc dùng App Password (bật 2-Step Verification → App passwords).
- `service-auth/src/main/resources/application.properties`
  - JWT: `app.jwt.secret`, `app.jwt.expiration` (milliseconds, mặc định 1 giờ)
  - Refresh token: `app.jwt.refreshExpiration` (milliseconds, mặc định 14 ngày)
  - Đã tắt auto-config DB cho auth-service.
- Tất cả service client Eureka nên dùng `eureka.client.service-url.defaultZone=http://localhost:8761/eureka/` (có dấu `/` cuối).

#### Build project
- Tại thư mục gốc:
  - Windows PowerShell:
    ```bash
    .\mvnw.cmd -DskipTests package
    ```
  - macOS/Linux:
    ```bash
    ./mvnw -DskipTests package
    ```

#### Chạy lần lượt các service
1) Discovery Server
   - Windows:
     ```bash
     cd discovery-server && ..\mvnw.cmd spring-boot:run
     ```
   - macOS/Linux:
     ```bash
     cd discovery-server && ../mvnw spring-boot:run
     ```
   - Mở `http://localhost:8761` kiểm tra UI Eureka.

2) User Service
   - Windows:
     ```bash
     cd user-service && ..\mvnw.cmd spring-boot:run
     ```
   - macOS/Linux:
     ```bash
     cd user-service && ../mvnw spring-boot:run
     ```
   - Kiểm tra `http://localhost:8082/api/users/health`.

3) Auth Service
   - Windows:
     ```bash
     cd service-auth && ..\mvnw.cmd spring-boot:run
     ```
   - macOS/Linux:
     ```bash
     cd service-auth && ../mvnw spring-boot:run
     ```
   - Kiểm tra `http://localhost:8081/api/auth/health`.

4) API Gateway
   - Windows:
     ```bash
     cd api-gateway && ..\mvnw.cmd spring-boot:run
     ```
   - macOS/Linux:
     ```bash
     cd api-gateway && ../mvnw spring-boot:run
     ```
   - Kiểm tra `http://localhost:8085/api/auth/health` và `http://localhost:8085/api/users/health`.

#### Test Postman (qua Gateway 8085)
- Base URL: `http://localhost:8085`

1) Health
- GET `/api/auth/health`
- GET `/api/users/health`

2) Đăng ký
- POST `/api/auth/register`
- Headers: `Content-Type: application/json`
- Body:
  ```json
  {
    "fullName": "Nguyen Van A",
    "email": "a@example.com",
    "password": "123456",
    "phoneNumber": "0912345678"
  }
  ```
- Kết quả: 200 OK, OTP gửi tới email.

3) Gửi lại OTP (nếu cần)
- POST `/api/users/resend-otp`
- Body:
  ```json
  { "email": "a@example.com" }
  ```

4) Kích hoạt tài khoản
- POST `/api/users/activate`
- Body:
  ```json
  { "email": "a@example.com", "otp": "123456" }
  ```

5) Đăng nhập (nhận accessToken + refreshToken)
- POST `/api/auth/login`
- Body:
  ```json
  { "email": "a@example.com", "password": "123456" }
  ```
- Kết quả: 200 OK, trả về:
  ```json
  { "accessToken": "...", "tokenType": "Bearer", "refreshToken": "..." }
  ```

6) Gọi API yêu cầu xác thực
- Thêm header: `Authorization: Bearer <accessToken>`
- Trong Postman, có thể set Authorization = Bearer Token và dán token.

7) Cấp lại access token (refresh)
- POST `/api/auth/refresh`
- Body:
  ```json
  { "refreshToken": "{{refreshToken}}" }
  ```
- Kết quả: 200 OK, trả `accessToken` mới (refreshToken giữ nguyên, còn hạn theo `app.jwt.refreshExpiration`).

8) Đăng xuất (thu hồi refresh token)
- POST `/api/auth/logout`
- Body:
  ```json
  { "refreshToken": "{{refreshToken}}" }
  ```
- Kết quả: 200 OK, refresh token bị thu hồi (không thể dùng để refresh nữa).

##### Lưu token tự động trong Postman (tùy chọn)
- Tab Tests của request Login:
  ```javascript
  const b = pm.response.json();
  if (b.accessToken) pm.environment.set("token", b.accessToken);
  if (b.refreshToken) pm.environment.set("refreshToken", b.refreshToken);
  ```
- Ở các request khác: Authorization = Bearer Token, Token = `{{token}}`.

#### Troubleshooting
- 503 Service Unavailable qua Gateway:
  - Kiểm tra Eureka UI: service phải xuất hiện trạng thái UP.
  - Test trực tiếp: `http://localhost:8081/api/auth/health`, `http://localhost:8082/api/users/health`.
  - Đảm bảo `defaultZone` có dấu `/` cuối; restart gateway sau khi services UP.
- Lỗi Gmail 535/534 (AuthenticationFailed): phải dùng App Password (16 ký tự) thay vì mật khẩu Gmail thường.
- Lỗi thiếu cột DB (vd: `active`): chắc chắn `spring.jpa.hibernate.ddl-auto=update` và restart `user-service`. Với DB cũ, có thể alter table thủ công.

#### Ghi chú bảo mật
- Không commit thông tin nhạy cảm (DB password, SMTP password, JWT secret). Dùng biến môi trường hoặc file cấu hình local.
