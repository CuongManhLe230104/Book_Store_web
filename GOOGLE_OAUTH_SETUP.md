# Hướng dẫn cấu hình Google OAuth2 Login

## Các bước thực hiện:

### 1. Tạo Google OAuth2 Client ID

1. Truy cập [Google Cloud Console](https://console.cloud.google.com/)
2. Tạo project mới hoặc chọn project có sẵn
3. Vào **APIs & Services** > **Credentials**
4. Click **Create Credentials** > **OAuth client ID**
5. Nếu chưa có, cấu hình **OAuth consent screen**:
   - User Type: **External** (cho testing)
   - App name: BookStore
   - User support email: email của bạn
   - Developer contact: email của bạn
   - Click **Save and Continue**
   - Scopes: Không cần thêm, click **Save and Continue**
   - Test users: Thêm email để test, click **Save and Continue**

6. Quay lại **Credentials**, click **Create Credentials** > **OAuth client ID**
7. Application type: **Web application**
8. Name: BookStore OAuth
9. **Authorized redirect URIs**: Thêm URL sau:
   ```
   http://localhost:8080/login/oauth2/code/google
   ```
10. Click **Create**
11. Lưu lại **Client ID** và **Client Secret**

### 2. Cập nhật application.properties

Mở file `src/main/resources/application.properties` và thay thế:

```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
```

Thay `YOUR_GOOGLE_CLIENT_ID` và `YOUR_GOOGLE_CLIENT_SECRET` bằng giá trị vừa lấy từ Google Cloud Console.

### 3. Compile và chạy ứng dụng

```bash
mvn clean compile
mvn spring-boot:run
```

### 4. Test OAuth2 Login

1. Truy cập: http://localhost:8080/login
2. Click nút **Login with Google**
3. Chọn tài khoản Google để đăng nhập
4. Lần đầu sẽ có màn hình xác nhận quyền truy cập
5. Sau khi đăng nhập thành công, bạn sẽ được redirect về trang chủ

### 5. Kiểm tra database

Sau khi đăng nhập thành công lần đầu, check bảng `users` trong database:
- Sẽ có user mới với:
  - `email`: Email từ Google
  - `username`: Email
  - `provider`: "google"
  - `provider_id`: Google user ID
  - `full_name`: Tên từ Google account
  - `password`: NULL (OAuth users không cần password)

## Cấu trúc code đã implement:

### 1. Dependencies (pom.xml)
- `spring-boot-starter-oauth2-client`: Thư viện OAuth2

### 2. Configuration (application.properties)
- Google OAuth2 client credentials
- Redirect URI configuration

### 3. User Model (User.java)
- `provider`: Lưu loại provider (google/local)
- `providerId`: Lưu ID từ provider
- `password`: Nullable để hỗ trợ OAuth users

### 4. OAuth2 Services
- `CustomOAuth2UserService`: Xử lý OAuth2 user sau khi authentication
- `CustomOAuth2User`: Custom OAuth2User implementation

### 5. Security Config (SecurityConfig.java)
- OAuth2 login configuration
- Endpoints cho OAuth2

### 6. UI (login.html)
- Nút "Login with Google"

## Lưu ý:

1. **Email unique constraint**: User được tạo dựa trên email. Nếu email đã tồn tại (user đăng ký bằng form), OAuth2 sẽ link vào user đó.

2. **Roles**: User OAuth2 mới mặc định có role "USER". Cần update manual trong database nếu muốn thêm role "ADMIN".

3. **Testing**: Trong OAuth consent screen, app đang ở chế độ "Testing", chỉ cho phép test users đăng nhập. Để public cần submit for verification.

4. **Production**: Khi deploy production, cần:
   - Thêm production redirect URI vào Google Console
   - Update application.properties với production URLs
   - Verify app trong Google Console

5. **Session**: User đăng nhập bằng OAuth2 vẫn tạo session như form login, có thể logout bình thường.

## Troubleshooting:

### Error: redirect_uri_mismatch
- Kiểm tra redirect URI trong Google Console khớp với URL trong application.properties
- Format: `http://localhost:8080/login/oauth2/code/google`

### User không được tạo
- Check logs để xem error
- Verify database connection
- Kiểm tra email constraint (unique)

### Error: invalid_client
- Client ID hoặc Client Secret không đúng
- Kiểm tra lại credentials trong application.properties

### Error: access_denied
- User từ chối quyền truy cập
- Hoặc user không nằm trong test users list (nếu app đang ở Testing mode)
