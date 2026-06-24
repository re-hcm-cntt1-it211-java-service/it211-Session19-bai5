# BT5 - Xây dựng hệ thống ủy quyền và thu hồi phiên làm việc

## 1. Kiến trúc tổng thể

Project này triển khai mô hình:

- `Access Token` sống ngắn: mặc định 5 phút
- `Refresh Token` sống dài: mặc định 7 ngày
- `Refresh Token` được lưu trạng thái theo phiên
- `Panic Button` thu hồi toàn bộ phiên ngay lập tức
- `JWT Filter` kiểm tra chữ ký, hạn dùng và trạng thái thu hồi

Để cắt quyền truy cập ngay cả với Access Token chưa hết hạn, project dùng thêm mốc `revokedAt` theo người dùng. Mọi Access Token phát hành trước `revokedAt` đều bị từ chối.

## 2. Sơ đồ luồng dữ liệu

### 2.1. Đăng nhập và cấp cặp token

```mermaid
sequenceDiagram
    participant Client
    participant AuthController
    participant AuthService
    participant UserAccountService
    participant RefreshTokenService
    participant JwtService

    Client->>AuthController: POST /api/auth/login
    AuthController->>AuthService: login(username, password, deviceId)
    AuthService->>UserAccountService: authenticate()
    UserAccountService-->>AuthService: user hợp lệ
    AuthService->>RefreshTokenService: createSession()
    RefreshTokenService-->>AuthService: refresh session
    AuthService->>JwtService: generateAccessToken()
    JwtService-->>AuthService: access token
    AuthService-->>AuthController: access + refresh token
    AuthController-->>Client: 201 Created
```

### 2.2. Dùng Refresh Token để xin Access Token mới

```mermaid
sequenceDiagram
    participant Client
    participant AuthController
    participant AuthService
    participant RefreshTokenService
    participant UserAccountService
    participant JwtService

    Client->>AuthController: POST /api/auth/refresh
    AuthController->>AuthService: refresh(refreshToken)
    AuthService->>RefreshTokenService: validateAndRotate()
    RefreshTokenService->>UserAccountService: kiểm tra revokedAt
    RefreshTokenService-->>AuthService: session hợp lệ + refresh token mới
    AuthService->>JwtService: generateAccessToken()
    JwtService-->>AuthService: access token mới
    AuthService-->>AuthController: token pair mới
    AuthController-->>Client: 200 OK
```

### 2.3. Panic Button và revoke toàn bộ phiên

```mermaid
sequenceDiagram
    participant ClientOrAdmin
    participant Controller
    participant AuthService
    participant UserAccountService
    participant RefreshTokenService
    participant JwtFilter

    ClientOrAdmin->>Controller: POST revoke-all / admin revoke
    Controller->>AuthService: revokeAll...
    AuthService->>UserAccountService: set revokedAt = now
    AuthService->>RefreshTokenService: mark all refresh sessions revoked
    AuthService-->>Controller: kết quả revoke
    Controller-->>ClientOrAdmin: 200 OK
    Note over JwtFilter: Mọi Access Token phát hành trước revokedAt sẽ bị chặn ngay
```

## 3. Chiến lược lưu trạng thái revoke

Trong project demo này, trạng thái được lưu trong bộ nhớ:

- `RefreshSessionRepository`: giữ các refresh session và cờ `revoked`
- `UserAccount.revokedAt`: mốc thời gian cắt hiệu lực Access Token

Trong hệ thống thật, nên lưu:

- refresh session trong database hoặc Redis
- chỉ mục nhanh theo `refreshToken`, `sessionId`, `username`
- `revokedAt` theo user để chặn ngay Access Token cũ

Kiểm tra nhanh nhất thường là:

1. Xác thực chữ ký JWT.
2. Đọc `sub`, `iat`, `sid`.
3. So sánh `iat` với `revokedAt`.
4. Với luồng refresh, tra refresh token trong kho session và kiểm tra cờ `revoked`.

## 4. Các endpoint chính

### Đăng nhập

```http
POST /api/auth/login
```

```json
{
  "username": "employee",
  "password": "employee123",
  "deviceId": "web-chrome"
}
```

### Làm mới Access Token

```http
POST /api/auth/refresh
```

```json
{
  "refreshToken": "..."
}
```

### Nhân viên tự thu hồi toàn bộ phiên

```http
POST /api/auth/revoke-all
Authorization: Bearer <access_token>
```

### Admin thu hồi toàn bộ phiên của người khác

```http
POST /api/admin/revoke/{username}
Authorization: Bearer <access_token_admin>
```

### Truy cập dữ liệu nhân sự

```http
GET /api/hr/profile
Authorization: Bearer <access_token>
```

## 5. Xử lý các bẫy dữ liệu

### Kịch bản 1 - Access Token hết hạn

Filter sẽ trả:

- HTTP `401`
- thông báo: `Access Token đã hết hạn.`

### Kịch bản 2 - Refresh Token đã bị revoke

Refresh endpoint sẽ trả:

- HTTP `401`
- thông báo thân thiện bằng tiếng Việt

### Kịch bản 3 - Token sai định dạng hoặc sai chữ ký

Filter sẽ trả:

- HTTP `401`
- thông báo: `Access Token không hợp lệ hoặc chữ ký đã bị chỉnh sửa.`

## 6. Tài khoản demo

- `admin / admin123`
- `employee / employee123`

## 7. Cách chạy

```bash
gradlew test
gradlew bootRun
```

Ứng dụng chạy tại:

```text
http://localhost:8080
```

## 8. Ghi chú kỹ thuật

- Project dùng JWT cho Access Token.
- Refresh Token được xoay vòng mỗi lần refresh thành công.
- Panic Button thu hồi cả refresh session lẫn mọi access token phát hành trước `revokedAt`.
- Tất cả thông báo trả về cho người dùng và README đều dùng tiếng Việt có dấu.
