# 🏦 GCB — GCA Bank (Global Counteraction Authority) Banking System

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white)
![TailwindCSS](https://img.shields.io/badge/Tailwind_CSS-CDN-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)
![JavaScript](https://img.shields.io/badge/Vanilla_JS-ES6+-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)

> Hệ thống mô phỏng ngân hàng số **Full-stack** tập trung vào kiến trúc Backend chuẩn mực với **Java Spring Boot**, quản trị phiên bản cơ sở dữ liệu bằng **Flyway**, phân quyền **JWT Stateless** và giao diện Fintech tối giản không phụ thuộc bundler.

---

## 📌 Mục lục
- [1. Tổng quan dự án](#-1-tổng-quan-dự-án)
- [2. Tính năng chính](#-2-tính-năng-chính)
- [3. Công nghệ sử dụng](#-3-công-nghệ-sử-dụng)
- [4. Điểm nổi bật về mặt kỹ thuật](#-4-điểm-nổi-bật-về-mặt-kỹ-thuật)
- [5. Cấu trúc cơ sở dữ liệu & Dự án](#-5-cấu-trúc-cơ-sở-dữ-liệu--dự-án)
- [6. Hướng dẫn cài đặt & Khởi chạy](#-6-hướng-dẫn-cài-đặt--khởi-chạy)
- [7. Kiểm thử trên Điện thoại qua mạng LAN (Wi-Fi)](#-7-kiểm-thử-trên-điện-thoại-qua-mạng-lan-wi-fi)
- [8. Quy ước Git & Bảo mật cấu hình](#-8-quy-ước-git--bảo-mật-cấu-hình)
- [9. Hạn chế hiện tại & Lộ trình nâng cấp](#-9-hạn-chế-hiện-tại--lộ-trình-nâng-cấp)
- [10. Tác giả](#-10-tác-giả)

---

## 🎯 1. Tổng quan dự án

**GCB Banking System** là dự án cá nhân nhằm thực hành quy trình thiết kế và xây dựng một hệ thống tài chính cốt lõi (Core Banking thu nhỏ) xuyên suốt từ tầng cơ sở dữ liệu đến giao diện người dùng.

Thay vì chỉ dừng ở các thao tác CRUD cơ bản, dự án tập trung giải quyết những bài toán kỹ thuật thực tế:
- Mô hình hóa các thực thể tài chính có tính kế thừa (Thẻ ghi nợ & Thẻ tín dụng).
- Đảm bảo tính toàn vẹn dữ liệu trong các nghiệp vụ chuyển khoản và ghi nhận chi tiêu.
- Kiểm soát chặt chẽ lịch sử thay đổi lược đồ CSDL (Schema Migration).
- Tách biệt hoàn toàn RESTful API Backend và Frontend tĩnh, hỗ trợ kiểm thử thực tế trên thiết bị di động cùng mạng nội bộ (LAN).

<!-- Sau khi chụp ảnh giao diện, tạo thư mục docs/ và bỏ chú thích 2 dòng dưới để hiển thị trên GitHub -->
<!-- ![GCB Login Preview](docs/preview-login.png) -->
<!-- ![GCB Dashboard Preview](docs/preview-dashboard.png) -->

---

## ⚙️ 2. Tính năng chính

### 👤 Khách hàng (`ROLE_USER`)
- **Xác thực & Phiên làm việc:** Đăng ký tài khoản mới, đăng nhập bảo mật bằng JWT Access Token kết hợp cơ chế Refresh Token lưu trữ trong CSDL.
- **Quản lý Tài khoản & Thẻ:** Xem thông tin số dư, theo dõi danh sách **Thẻ ghi nợ (Debit Card)** và **Thẻ tín dụng (Credit Card)**.
- **Chuyển khoản & Lịch sử giao dịch:** Thực hiện chuyển tiền nội bộ, tra cứu biến động số dư (`history_transaction`) và lọc dữ liệu linh hoạt theo nhiều điều kiện.
- **Theo dõi Chi tiêu (Spending):** Ghi nhận và thống kê các khoản chi tiêu phát sinh gắn liền với thẻ/tài khoản.

### 🛡️ Quản trị viên (`ROLE_ADMIN`)
- Tách biệt hoàn toàn không gian đường dẫn quản trị (`/accounts/ad/**`, `/cards/ad/**`, `/transactions/ad/**`, `/spendings/ad/**`).
- Quản lý tài khoản người dùng, giám sát trạng thái thẻ, theo dõi dòng tiền giao dịch và tổng hợp chi tiêu toàn hệ thống.

### 📱 Giao diện Fintech (Frontend)
- Thiết kế Dark Mode sắc nét tuân thủ tỷ lệ phối màu **60–30–10**:
  - `60%` nền tối sâu (`#030407`)
  - `30%` xanh Cobalt chủ đạo (`#1558C9`)
  - `10%` điểm nhấn Neon Accent (`#D4FF24`)
- Cơ chế cấu hình `API_BASE_URL` động theo `window.location.hostname`, chạy xuyên suốt trên cả máy tính (`localhost`) lẫn điện thoại trong mạng LAN mà không cần sửa lại mã nguồn.

---

## 🛠️ 3. Công nghệ sử dụng

| Tầng hệ thống | Công nghệ / Thư viện | Vai trò chính |
| :--- | :--- | :--- |
| **Backend Core** | Java 21, Spring Boot 3.x, Gradle | Nền tảng xây dựng RESTful API với context path `/api/v1` |
| **Security** | Spring Security, JWT, BCrypt | Xác thực Stateless, phân quyền RBAC (`USER`/`ADMIN`), quản lý Refresh Token |
| **Data & ORM** | MySQL 8, Spring Data JPA, Hibernate | Lưu trữ dữ liệu quan hệ, truy vấn động bằng JPA Specifications |
| **Migration** | Flyway (`V1` -> `V7`) | Quản lý phiên bản lược đồ CSDL tự động, khóa chặt `ddl-auto: validate` |
| **Utilities** | MapStruct, Lombok, Jakarta Validation | Mapping DTO hiệu năng cao tại thời điểm biên dịch, kiểm tra dữ liệu đầu vào |
| **Frontend** | HTML5, Tailwind CSS (CDN), Vanilla JS | Giao diện responsive nhẹ, zero-dependency, không cần bước build phức tạp |

---

## 🌟 4. Điểm nổi bật về mặt kỹ thuật

Dù quy mô còn gọn nhẹ, mã nguồn dự án được tổ chức theo các tiêu chuẩn phổ biến trong môi trường sản xuất:

1. **Kiểm soát Schema nghiêm ngặt bằng Flyway + `ddl-auto: validate`:**
   - Toàn bộ cấu trúc bảng được quản lý tuần tự qua 7 tệp SQL migration (`V1` đến `V7`). Hibernate chỉ đối chiếu cấu trúc (`validate`) thay vì tự chỉnh sửa bảng (`update`), loại bỏ nguy cơ lệch schema giữa code và database.
2. **Thiết kế kế thừa bảng (`JOINED Inheritance`) & Khóa chính UUID:**
   - Thực thể `Card` lưu thông tin dùng chung và tách thuộc tính đặc thù xuống hai bảng con `DebitCard` và `CreditCard`, vừa tránh cột `NULL` dư thừa vừa đảm bảo chuẩn hóa dữ liệu.
   - Sử dụng khóa chính UUID nhằm che giấu quy mô bản ghi và giảm thiểu rủi ro tấn công dò ID tuần tự (IDOR).
3. **Đảm bảo tính nguyên tử (Atomicity) khi chuyển khoản:**
   - Nghiệp vụ chuyển tiền được bọc trong `@Transactional`, đảm bảo nếu xảy ra lỗi ở bước cộng tiền hoặc ghi log giao dịch thì toàn bộ thao tác sẽ rollback, giữ nguyên vẹn số dư.
4. **Chuẩn hóa phản hồi lỗi Bảo mật & Ngoại lệ:**
   - Triển khai `CustomAuthenticationEntryPoint` và `CusAccessDeniedHandler` giúp mọi lỗi `401 Unauthorized` và `403 Forbidden` đều trả về JSON đồng nhất để Frontend xử lý dễ dàng.
5. **Tách biệt DTO & Mapping bằng MapStruct:**
   - Không trả trực tiếp JPA Entity ra ngoài API (tránh vòng lặp JSON và lộ dữ liệu nhạy cảm như mật khẩu đã băm), kết hợp MapStruct sinh mã chuyển đổi lúc biên dịch thay vì dùng Reflection.

---

## 📂 5. Cấu trúc cơ sở dữ liệu & Dự án

### Chuỗi Migration CSDL (`src/main/resources/db/migration`)
```text
├── V1__create_account_table.sql              # Thông tin tài khoản & phân quyền
├── V2__create_card_table.sql                 # Bảng cha lưu thông tin chung của thẻ
├── V3__create_debitcard_table.sql            # Bảng con thẻ ghi nợ (JOINED)
├── V4__create_creditcard_table.sql           # Bảng con thẻ tín dụng & hạn mức (JOINED)
├── V5__create_spending_table.sql             # Quản lý khoản chi tiêu
├── V6__create_history_transaction_table.sql  # Lịch sử biến động & chuyển khoản
└── V7__create_refresh_token_table.sql        # Lưu trữ & thu hồi Refresh Token
```

### Cấu trúc thư mục tổng quát
```text
GCB-Banking-System/
├── src/
│   └── main/
│       ├── java/com/example/Project2/
│       │   ├── controller/     # Tiếp nhận REST API Request
│       │   ├── service/        # Xử lý nghiệp vụ lõi (@Transactional)
│       │   ├── repository/     # Giao tiếp DB & JPA Specifications
│       │   ├── entity/         # Mô hình JPA Entity (UUID, JOINED Inheritance)
│       │   ├── dto/            # Request / Response DTO
│       │   ├── mapper/         # MapStruct Mappers
│       │   ├── security/       # SecurityConfig, JWT Filter, UserDetailsService
│       │   └── exception/      # Global Exception & Security Error Handlers
│       └── resources/
│           ├── db/migration/   # Các file Flyway SQL (V1 -> V7)
│           └── application.yaml
├── frontend/                   # Giao diện tách biệt (HTML / Tailwind / Vanilla JS)
│   ├── index.html
│   ├── css/
│   └── js/
│       ├── api.js              # Cấu hình gọi API động theo hostname
│       └── auth.js
├── gradle/wrapper/             # Gradle Wrapper giúp build không cần cài Gradle trước
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
└── README.md
```

---

## 🚀 6. Hướng dẫn cài đặt & Khởi chạy

### Yêu cầu môi trường
- **JDK 21** trở lên
- **MySQL 8.0** trở lên
- **Node.js** (phục vụ lệnh `npx serve` chạy Frontend tĩnh độc lập)

### Bước 1: Clone mã nguồn
```bash
git clone https://github.com/9TMP6/GCB-Banking-System.git
cd GCB-Banking-System
```

### Bước 2: Thiết lập Cơ sở dữ liệu
1. Tạo database trống trong MySQL với tên `dbqlnh`:
   ```sql
   CREATE DATABASE dbqlnh CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Kiểm tra và cập nhật thông tin kết nối `username` / `password` trong `src/main/resources/application.yaml` cho khớp với máy cục bộ (khuyến nghị truyền qua biến môi trường `${DB_PASSWORD}`). Flyway sẽ tự động khởi tạo toàn bộ 7 bảng ngay khi khởi chạy lần đầu.

### Bước 3: Khởi chạy Backend (Cổng `8080`)
- **Cách 1 — Chạy trực tiếp trên IntelliJ IDEA:** Mở `Project2Application.java` và nhấn **Run** (`Ctrl + F5` để restart).
- **Cách 2 — Chạy qua Terminal bằng Gradle Wrapper:**
  - Windows (PowerShell / CMD):
    ```powershell
    .\gradlew.bat bootRun
    ```
  - macOS / Linux:
    ```bash
    ./gradlew bootRun
    ```
> API sẵn sàng tại: `http://localhost:8080/api/v1`

### Bước 4: Khởi chạy Frontend (Cổng `3000`)
Mở một cửa sổ Terminal thứ hai tại thư mục gốc dự án và chạy:
- **Windows (PowerShell):** *(dùng `npx.cmd` để tránh lỗi chặn ExecutionPolicy với `npx.ps1`)*
  ```powershell
  npx.cmd -y serve frontend -l 3000
  ```
- **macOS / Linux:**
  ```bash
  npx -y serve frontend -l 3000
  ```

Truy cập ứng dụng trên máy tính tại: `http://localhost:3000`

> **💡 Tùy chọn gộp chung 1 cổng duy nhất:** Nếu không muốn chạy song song hai server, bạn có thể sao chép toàn bộ nội dung trong `frontend/` vào `src/main/resources/static/` của Spring Boot, sau đó chỉ cần chạy Backend và truy cập trực tiếp tại `http://localhost:8080/api/v1/index.html`.

---

## 📱 7. Kiểm thử trên Điện thoại qua mạng LAN (Wi-Fi)

Dự án hỗ trợ kiểm thử trực tiếp trên điện thoại khi kết nối chung mạng Wi-Fi với máy tính chạy server:

1. **Lấy địa chỉ IP Wi-Fi thật của máy tính:**
   Chạy `ipconfig` trên Windows và lấy giá trị `IPv4 Address` thuộc mục **`Wireless LAN adapter Wi-Fi`** (ví dụ: `192.168.1.156`). Tránh nhầm sang IP card mạng ảo của VMware/WSL (như `192.168.65.1`).
2. **Đảm bảo Frontend cấu hình URL động đúng cú pháp Template Literal (dấu huyền `` `...` ``):**
   ```javascript
   // frontend/js/api.js
   const API_BASE_URL = `http://${window.location.hostname}:8080/api/v1`;
   ```
3. **Cấu hình CORS tại `SecurityConfig.java`:**
   Đảm bảo `setAllowedOriginPatterns` cho phép dải mạng nội bộ (`"http://192.168.*:*"`).
4. **Mở cổng `3000` và `8080` trên Windows Firewall (PowerShell quyền Administrator):**
   ```powershell
   New-NetFirewallRule -DisplayName "Allow Serve 3000" -Direction Inbound -Protocol TCP -LocalPort 3000 -Action Allow
   New-NetFirewallRule -DisplayName "Allow Spring Boot 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow
   ```
5. **Truy cập trên trình duyệt điện thoại:**
   Mở `http://<IP_WIFI_LAPTOP>:3000` (ví dụ: `http://192.168.1.156:3000`).

*Gỡ bỏ rule Firewall sau khi hoàn tất quá trình phát triển:*
```powershell
Remove-NetFirewallRule -DisplayName "Allow Serve 3000"
Remove-NetFirewallRule -DisplayName "Allow Spring Boot 8080"
```

---

## 🔒 8. Quy ước Git & Bảo mật cấu hình

- **Bắt buộc giữ lại trong repo:** `gradle/wrapper/`, `build.gradle`, `settings.gradle`, `gradlew`, `gradlew.bat`, `.gitignore`, `.gitattributes`, `src/`, `frontend/`.
- **Bỏ qua qua `.gitignore`:** Các thư mục build tạm, cấu hình IDE cục bộ và thư mục AI Agent cá nhân:
  ```gitignore
  build/
  .gradle/
  .idea/
  .agent/
  .agents/
  .antigravity/
  .env
  ```
- **Che giấu thông tin nhạy cảm:** Trước khi chuyển repo sang chế độ **Public**, hãy thay mật khẩu cơ sở dữ liệu và khóa bí mật JWT trong `application.yaml` bằng biến môi trường (ví dụ: `password: ${DB_PASSWORD:your_local_password}`).

---

## ⚠️ 9. Hạn chế hiện tại & Lộ trình nâng cấp

Dự án đang ở mức hoàn thiện nghiệp vụ cốt lõi (MVP) và còn một số giới hạn cần giải quyết trước khi tiến tới môi trường Production:

### 1. Xử lý đồng thời & Toàn vẹn giao dịch (Concurrency)
- **Hạn chế:** Giao dịch chuyển tiền đã có `@Transactional` nhưng chưa khóa bản ghi ở tầng CSDL để chặn tranh chấp (Race Condition) khi có nhiều yêu cầu trừ tiền diễn ra đồng thời trên cùng một tài khoản.
- **Hướng nâng cấp:** Áp dụng **Pessimistic Locking** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) hoặc **Optimistic Locking** (`@Version`), đồng thời triển khai **Idempotency Key** để ngăn lỗi trừ tiền hai lần khi mạng chập chờn hoặc người dùng bấm đúp.

### 2. Bảo mật nâng cao (Security Hardening)
- **Hạn chế:** Chưa có xác thực hai lớp (OTP/2FA) cho giao dịch chuyển khoản, chưa giới hạn tần suất gọi API (Rate Limiting) và token trên trình duyệt chưa lưu dưới dạng `HttpOnly Cookie`.
- **Hướng nâng cấp:** Tích hợp **Bucket4j / Redis Rate Limiting** chống Brute-force cho `/auth/**`, chuyển toàn bộ bí mật sang `.env`/Secrets Manager, áp dụng HTTPS và bổ sung xác thực OTP qua email.

### 3. Kiểm thử tự động & Tài liệu API (Testing & Docs)
- **Hạn chế:** Chủ yếu kiểm thử thủ công qua Postman và trình duyệt; thiếu bộ kiểm thử tự động và tài liệu OpenAPI tương tác.
- **Hướng nâng cấp:** Viết **Unit Test** (JUnit 5 + Mockito) cho tầng Service, **Integration Test** với Testcontainers (MySQL) và tích hợp **Springdoc OpenAPI (Swagger UI)**.

### 4. Đóng gói & Triển khai (DevOps)
- **Hạn chế:** Phải khởi chạy riêng lẻ MySQL, Spring Boot và Frontend tĩnh trên máy cục bộ.
- **Hướng nâng cấp:** Bổ sung `Dockerfile` và `docker-compose.yml` để dựng trọn bộ `MySQL + Spring Boot + Nginx (Frontend)` bằng một lệnh duy nhất, kết hợp **GitHub Actions** kiểm tra build/test tự động.

### 5. Mở rộng Giao diện (Frontend)
- **Hạn chế:** Vanilla JS + Tailwind CDN tối ưu cho tốc độ khởi chạy nhưng sẽ khó quản lý trạng thái phức tạp khi mở rộng thêm nhiều màn hình nghiệp vụ.
- **Hướng nâng cấp:** Chuẩn hóa quy trình build Tailwind và nâng cấp lên framework hướng thành phần (React / Vue / TypeScript) khi dự án mở rộng quy mô.

---

## 👨‍💻 10. Tác giả

- **GitHub:** [@9TMP6](https://github.com/9TMP6)
- **Repository:** [GCB-Banking-System](https://github.com/9TMP6/GCB-Banking-System)

> Nếu bạn thấy cấu trúc hoặc cách triển khai của dự án hữu ích, đừng ngại để lại một ⭐ cho repository nhé!
