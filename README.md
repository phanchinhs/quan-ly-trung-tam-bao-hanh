# 🛠️ TechCare — Hệ thống Quản lý Trung tâm Bảo hành & Sửa chữa Thiết bị Điện tử

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose%20Ready-2496ED?logo=docker&logoColor=white)](#6-triển-khai-nhanh-bằng-docker-compose--render-cloud)
[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/phanchinhs/quan-ly-trung-tam-bao-hanh)

> 🌐 **Live Cloud Demo:** **[https://quan-ly-trung-tam-bao-hanh.onrender.com](https://quan-ly-trung-tam-bao-hanh.onrender.com)** *(Tài khoản Demo: `admin` / `admin123` hoặc `staff` / `staff123` — Trang khách hàng tự tra cứu không cần đăng nhập: `/track?code=SR-2026-0002`)*

Hệ thống Web chuyển đổi số quy trình vận hành cho trung tâm bảo hành – sửa chữa thiết bị điện tử: chuẩn hóa luồng tiếp nhận thiết bị, kiểm soát phiếu sửa chữa theo trạng thái, tự động khấu trừ/hoàn kho linh kiện, bảo vệ thông tin cá nhân khách hàng bằng mã hóa **AES-256-GCM**, ghi nhật ký kiểm toán tự động bằng **Spring AOP** và xuất hóa đơn/báo cáo tài chính **PDF / Excel**.

---

## 1. Giao diện thực tế (Screenshots)

### 📊 Tổng quan vận hành & Thống kê doanh thu (`Dashboard`)
![Dashboard Tổng quan](docs/screenshots/01_dashboard.png)

### 🧾 Chi tiết Phiếu sửa chữa, Tiến độ xử lý & In hóa đơn PDF
![Chi tiết phiếu sửa chữa](docs/screenshots/03_order_detail_timeline.png)

| Danh sách & Lọc Phiếu sửa chữa | Quản lý Kho linh kiện & Cảnh báo sắp hết |
| :---: | :---: |
| ![Danh sách phiếu](docs/screenshots/02_repair_orders.png) | ![Kho linh kiện](docs/screenshots/04_spare_parts_inventory.png) |

### 🔍 Cổng tra cứu tiến độ bảo hành công khai cho Khách hàng (`/track`)
![Tra cứu tiến độ bảo hành](docs/screenshots/05_public_warranty_tracking.png)

---

## 2. Bài toán thực tế & Giá trị tối ưu vận hành

Tại nhiều cửa hàng và trung tâm sửa chữa vừa & nhỏ, việc quản lý bằng sổ giấy hoặc file Excel rời rạc thường dẫn đến thất thoát linh kiện, sai lệch công nợ, lộ thông tin SĐT khách hàng và không truy vết được ai đã chỉnh sửa phiếu. Hệ thống giải quyết trực tiếp các điểm nghẽn này:

- **Chuẩn hóa quy trình thao tác:** Kiểm soát vòng đời phiếu sửa chữa chặt chẽ (`RECEIVED → IN_PROGRESS → WAITING_PARTS → COMPLETED → PAID / CANCELLED`), khóa chỉnh sửa các phiếu đã hủy và tự động ghi nhận thời điểm hoàn thành/thanh toán.
- **Đồng bộ kho linh kiện tức thì:** Tự động kiểm tra định mức tồn kho, khấu trừ linh kiện ngay khi gắn vào phiếu, tự động hoàn trả tồn kho khi xóa hạng mục hoặc hủy phiếu và cảnh báo các mã linh kiện chạm ngưỡng `min_stock`.
- **Bảo mật PII nhưng vẫn tra cứu nhanh:** SĐT, email, địa chỉ khách hàng được mã hóa **AES-256-GCM** (IV ngẫu nhiên 12-byte) khi lưu xuống đĩa; đồng thời sử dụng cột băm một chiều **SHA-256 (`phone_hash`)** có đánh Index để tra cứu & chống trùng lặp tức thì mà không phải giải mã toàn bảng.
- **Truy vết minh bạch & Xuất chứng từ 1-click:** Mọi thao tác thêm/sửa/xóa trên phiếu và kho đều được `AuditLogAspect` ghi nhận tự động; hỗ trợ in hóa đơn sửa chữa PDF tiếng Việt có dấu (`OpenPDF`) và xuất báo cáo doanh thu Excel (`Apache POI`).

---

## 3. Kiến trúc hệ thống & Thiết kế CSDL

### 3.1. Kiến trúc phân tầng (Layered Architecture)

```mermaid
flowchart LR
    Client["Trình duyệt (ADMIN / STAFF / Khách tra cứu)"]
    Sec["Spring Security Filter Chain (BCrypt + RBAC + CSRF)"]
    Ctrl["Controller Layer (Thymeleaf MVC + PDF/Excel Export)"]
    AOP["Spring AOP (@Auditable Aspect)"]
    Svc["Service Layer (Repair, Customer, SparePart, Report)"]
    Crypto["CryptoService (AES-256-GCM + SHA-256 Hash)"]
    Repo["Repository Layer (Spring Data JPA / Hibernate)"]
    DB[("MySQL 8+ (Prod) / H2 (Cloud Demo & Test)")]

    Client --> Sec --> Ctrl
    Ctrl --> AOP --> Svc
    Svc --> Crypto
    Svc --> Repo --> DB
```

### 3.2. Luồng trạng thái phiếu sửa chữa (Order State Machine)

```mermaid
stateDiagram-v2
    [*] --> RECEIVED : Tiếp nhận thiết bị (Sinh mã SR-YYYY-XXXX)
    RECEIVED --> IN_PROGRESS : Kỹ thuật viên kiểm tra & sửa chữa
    IN_PROGRESS --> WAITING_PARTS : Thiếu linh kiện thay thế
    WAITING_PARTS --> IN_PROGRESS : Đã nhập linh kiện & trừ kho
    IN_PROGRESS --> COMPLETED : Sửa xong (Ghi nhận completedAt)
    COMPLETED --> PAID : Khách nghiệm thu & thanh toán (In hóa đơn PDF)
    RECEIVED --> CANCELLED : Khách hủy (Tự động hoàn tồn kho nếu có)
    IN_PROGRESS --> CANCELLED : Không thể sửa / Khách hủy (Hoàn kho)
```

### 3.3. Sơ đồ thực thể liên kết (ERD)

```mermaid
erDiagram
    CUSTOMERS ||--o{ DEVICES : owns
    DEVICES ||--o{ REPAIR_ORDERS : has
    USER_ACCOUNTS ||--o{ REPAIR_ORDERS : assigned_to
    REPAIR_ORDERS ||--o{ REPAIR_ITEMS : includes
    SPARE_PARTS ||--o{ REPAIR_ITEMS : supplies

    CUSTOMERS {
        bigint id PK
        varchar full_name
        varchar phone "AES-256-GCM Encrypted"
        varchar phone_hash UK "SHA-256 Indexed"
        varchar email "AES-256-GCM Encrypted"
        varchar address "AES-256-GCM Encrypted"
    }
    DEVICES {
        bigint id PK
        bigint customer_id FK
        varchar serial_number UK
        varchar device_type
        varchar brand
        varchar model
    }
    REPAIR_ORDERS {
        bigint id PK
        varchar code UK
        bigint device_id FK
        bigint technician_id FK
        varchar status
        decimal labor_cost
        datetime received_at
        datetime completed_at
        datetime paid_at
    }
    REPAIR_ITEMS {
        bigint id PK
        bigint repair_order_id FK
        bigint spare_part_id FK
        int quantity
        decimal unit_price
    }
    SPARE_PARTS {
        bigint id PK
        varchar code UK
        varchar name
        decimal unit_price
        int quantity_in_stock
        int min_stock
    }
    AUDIT_LOGS {
        bigint id PK
        varchar action
        varchar entity_name
        bigint entity_id
        varchar username
        varchar details
        datetime created_at
    }
```

---

## 4. Công nghệ sử dụng & Quy trình phát triển

- **Backend:** Java 17+, Spring Boot 4.1.1 (Web MVC, Spring Data JPA, Spring Security, Validation, Mail, AOP).
- **Frontend:** Thymeleaf + `thymeleaf-extras-springsecurity6`, HTML5/CSS3.
- **Database:** MySQL 8.0+ (Production — kèm bộ dữ liệu lớn `btl_center.sql` >1.000 bản ghi/bảng mô phỏng giai đoạn 2021–2026), H2 Embedded (`demo` profile trên Cloud & Automated Testing).
- **Báo cáo & Hóa đơn:** OpenPDF (`arial.ttf` Unicode tiếng Việt), Apache POI (`poi-ooxml`).
- **DevOps & Testing:** Multi-stage `Dockerfile`, `docker-compose.yml`, `render.yaml` (1-click Cloud Blueprint), GitHub Actions CI (`ci.yml`), JUnit 5 + Spring `MockMvc`.
- **Ứng dụng AI trong phát triển (AI-Assisted Engineering):**
  - Tự thiết kế kiến trúc phân tầng, luồng nghiệp vụ, cơ chế mã hóa `AES-GCM + phone_hash` và ràng buộc tồn kho.
  - Sử dụng **Google Gemini & Antigravity** để tăng tốc viết kiểm thử tự động (`BtlCenterApplicationTests`, `SecurityAndWorkflowServiceTests`), sinh dữ liệu kiểm thử hiệu năng 5 năm (`btl_center.sql`) và rà soát lỗi trước khi commit.

---

## 5. Cấu trúc thư mục

```text
quan-ly-trung-tam-bao-hanh/
├── .github/workflows/ci.yml       # Pipeline GitHub Actions tự động chạy test & build JAR
├── Dockerfile                     # Multi-stage Docker build (Maven JDK 17 -> JRE 17)
├── docker-compose.yml             # Khởi chạy trọn bộ App + MySQL 8.0 (tự nạp btl_center.sql)
├── render.yaml                    # Blueprint triển khai tự động lên Render Cloud (Free Tier)
├── docs/screenshots/              # Ảnh chụp màn hình thực tế của các phân hệ
├── pom.xml                        # Khai báo phụ thuộc Maven
├── btl_center.sql                 # Schema + dữ liệu mô phỏng 5 năm (1.000+ bản ghi/bảng)
├── truy_van.sql                   # 18 truy vấn thống kê & phân tích hiệu suất vận hành
├── src/main/java/com/example/btl/
│   ├── advice/                    # GlobalExceptionHandler & GlobalModelAdvice
│   ├── config/                    # SecurityConfig, AuditLogAspect (@Around), DataSeeder
│   ├── controller/                # Dashboard, Customer, Device, Order, Part, Report, Track...
│   ├── entity/                    # Customer (@PrePersist AES-GCM), RepairOrder, SparePart...
│   ├── repository/                # 7 Spring Data JPA Repositories
│   ├── service/                   # Nghiệp vụ lõi, CryptoService, PDF/Excel Export, Email
│   └── util/                      # Phân trang, định dạng tiền tệ & đọc số tiền bằng chữ
└── src/test/java/com/example/btl/ # Bộ Integration & Unit Test (RBAC, MockMvc, AES-GCM, Kho)
```

---

## 6. Triển khai nhanh bằng Docker Compose & Render Cloud

### Cách 1 — Chạy trọn bộ Spring Boot + MySQL 8.0 bằng Docker Compose
```bash
docker compose up -d --build
```
Mở trình duyệt tại: **http://localhost:8080**

### Cách 2 — Deploy miễn phí lên Render Cloud (1-Click Blueprint)
Repository đã cấu hình sẵn `Dockerfile`, `render.yaml` và profile `SPRING_PROFILES_ACTIVE=demo` (tự động khởi tạo CSDL mẫu ngay khi container chạy):
1. Truy cập [Render Dashboard](https://dashboard.render.com/) $\rightarrow$ **New +** $\rightarrow$ **Blueprint**.
2. Chọn repository `phanchinhs/quan-ly-trung-tam-bao-hanh` $\rightarrow$ nhấn **Apply**.

### Cách 3 — Chạy trực tiếp trên máy & Kiểm thử tự động
```powershell
# Chạy thử ngay với profile demo (không cần cài đặt MySQL)
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"

# Chạy toàn bộ 22 Unit & Integration Tests
mvn test
```

---

## 7. Tài khoản Demo

| Tài khoản | Mật khẩu | Vai trò | Quyền hạn |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN` | Toàn quyền hệ thống, quản lý nhân sự, xem nhật ký kiểm toán (`Audit Logs`) |
| `staff` | `staff123` | `STAFF` | Tiếp nhận thiết bị, lập & xử lý phiếu sửa chữa, quản lý linh kiện, xuất báo cáo |
| Trang công khai | *(Không cần đăng nhập)* | Khách hàng | Tra cứu tiến độ sửa chữa theo mã phiếu tại `/track?code=SR-2026-0002` |
