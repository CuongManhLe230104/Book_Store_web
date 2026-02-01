# OAuth2 Google Login - Quick Start

## Đã hoàn thành:

✅ Thêm OAuth2 client dependency
✅ Cấu hình SecurityConfig cho OAuth2
✅ Tạo CustomOAuth2UserService để xử lý user từ Google
✅ Cập nhật User model để lưu provider info
✅ Thêm nút "Login with Google" vào trang login

## Để sử dụng ngay:

### Bước 1: Lấy Google OAuth2 Credentials

Xem hướng dẫn chi tiết trong file `GOOGLE_OAUTH_SETUP.md`

Tóm tắt:
1. Truy cập https://console.cloud.google.com/
2. Tạo OAuth 2.0 Client ID
3. Authorized redirect URIs: `http://localhost:8080/login/oauth2/code/google`
4. Lấy Client ID và Client Secret

### Bước 2: Cập nhật application.properties

Mở `src/main/resources/application.properties` và thay:

```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
```

### Bước 3: Chạy ứng dụng

```bash
mvn spring-boot:run
```

### Bước 4: Test

1. Mở http://localhost:8080/login
2. Click nút "Login with Google"
3. Đăng nhập bằng tài khoản Google
4. Lần đầu sẽ xác nhận quyền truy cập
5. Sau khi đăng nhập thành công, redirect về trang chủ

## Lưu ý:

- User đăng nhập lần đầu sẽ tự động được tạo trong database
- Email làm username, không cần password
- Provider = "google", providerId = Google user ID
- Mặc định có role "USER"
- Có thể đăng nhập bình thường hoặc qua Google

## Files đã thay đổi:

1. `pom.xml` - Thêm oauth2-client dependency
2. `application.properties` - Google OAuth2 config
3. `User.java` - Thêm provider, providerId fields
4. `SecurityConfig.java` - OAuth2 login configuration
5. `CustomOAuth2UserService.java` - Service xử lý OAuth2 user (MỚI)
6. `CustomOAuth2User.java` - Custom OAuth2User implementation (MỚI)
7. `login.html` - Nút "Login with Google"
