# Restaurant API

API Hệ thống Quản lý Nhà hàng được xây dựng với Spring Boot 4.0.5, Java 17 và PostgreSQL.

## Tính năng

- **Quản lý Người dùng**: Xác thực người dùng với JWT, phân quyền theo vai trò
- **Quản lý Khu vực**: Quản lý các khu vực nhà hàng (Main Hall, VIP Room, Outdoor, Private Room)
- **Quản lý Bàn**: Bàn nhà hàng với sức chứa, giá và trạng thái
- **Quản lý Thực đơn**: Danh mục món ăn, món ăn với nguyên liệu và xuất xứ, set combo
- **Hệ thống Đặt bàn**: Đặt bàn với khung giờ, số khách và mã xác nhận
- **Hệ thống Đặt trước**: Đặt món trước khi đến
- **Xử lý Hóa đơn & Thanh toán**: Tạo hóa đơn, theo dõi thanh toán, xử lý nhiều thanh toán cho một hóa đơn
- **Hệ thống Đánh giá**: Đánh giá của khách hàng với xếp hạng (1-5 sao)
- **Quản lý Nhân viên**: Hồ sơ nhân viên với loại và thông tin liên hệ
- **Theo dõi Kho hàng**: Theo dõi mặt hàng kho, số lượng, nhà cung cấp và mức tồn kho tối thiểu
- **Quy tắc Định giá Động**: Cấu hình giảm giá và phụ phí dựa trên thời gian, ngày hoặc ngày cụ thể
- **Tài liệu API**: Tài liệu Swagger/OpenAPI cho tất cả endpoints

## Cơ sở dữ liệu

Cơ sở dữ liệu bao gồm các bảng sau:

### Bảng Chính
- **users**: Tài khoản người dùng (khách hàng, admin) với thông tin xác thực
- **employees**: Hồ sơ nhân viên với thông tin liên hệ và loại nhân viên
- **areas**: Các khu vực/vùng nhà hàng
- **restaurant_tables**: Bàn với sức chứa, khu vực, giá và trạng thái

### Bảng Thực đơn
- **menu_categories**: Danh mục món ăn (Appetizers, Main Courses, Seafood, Desserts, Beverages)
- **menu_items**: Các món ăn riêng lẻ với giá, nguyên liệu và xuất xứ
- **combos**: Các set combo
- **combo_items**: Bảng liên kết combos với món ăn

### Bảng Đặt bàn
- **reservations**: Đặt bàn với khách hàng, bàn, thời gian và trạng thái
- **preorders**: Đặt trước liên kết với đặt bàn
- **preorder_items**: Các món riêng lẻ trong đặt trước

### Bảng Tài chính
- **bills**: Hóa đơn được tạo từ đặt bàn với theo dõi thanh toán
- **payments**: Bản ghi thanh toán liên kết với hóa đơn

### Bảng Khác
- **reviews**: Đánh giá của khách hàng với xếp hạng
- **pricing_rules**: Quy tắc định giá động cho giảm giá và phụ phí
- **inventory_items**: Quản lý kho hàng

## Yêu cầu cài đặt

- **Java 17** hoặc cao hơn
- **Maven 3.6+** (hoặc sử dụng Maven wrapper đi kèm)
- **PostgreSQL 12+**
- IDE (IntelliJ IDEA, Eclipse hoặc VS Code với extension Java)

## Cài đặt

### 1. Clone repository

```bash
git clone <repository-url>
cd restaurant
```

### 2. Thiết lập Database

Tạo cơ sở dữ liệu PostgreSQL:

```sql
CREATE DATABASE Restaurant;
```

### 3. Cấu hình Biến môi trường

Chỉnh sửa `src/main/resources/application.yaml` để cấu hình kết nối database:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/Restaurant
    username: postgres
    password: your_password
```

**Biến môi trường:**

Bạn cũng có thể sử dụng biến môi trường thay vì hardcode giá trị:

- `SPRING_DATASOURCE_URL` - URL kết nối database
- `SPRING_DATASOURCE_USERNAME` - Tên đăng nhập database
- `SPRING_DATASOURCE_PASSWORD` - Mật khẩu database
- `JWT_SECRET` - Khóa bí mật để tạo JWT token
- `JWT_EXPIRATION` - Thời gian hết hạn JWT token (mili giây)

### 4. Build dự án

Sử dụng Maven wrapper (khuyên dùng):
```bash
./mvnw clean install
```

Trên Windows:
```bash
mvnw.cmd clean install
```

Hoặc sử dụng Maven hệ thống:
```bash
mvn clean install
```

## Chạy ứng dụng

### Sử dụng Maven Wrapper

```bash
./mvnw spring-boot:run
```

Trên Windows:
```bash
mvnw.cmd spring-boot:run
```

### Sử dụng Maven hệ thống

```bash
mvn spring-boot:run
```

### Sử dụng file JAR

Sau khi build, chạy:
```bash
java -jar target/restaurant-0.0.1-SNAPSHOT.jar
```

### Sử dụng IDE

Chạy class `RestaurantApplication.java` trong IDE của bạn.

## Truy cập ứng dụng

- **URL cơ sở API**: `http://localhost:8080/api`
- **Swagger UI**: `http://localhost:8080/api/swagger-ui.html`
- **OpenAPI Docs**: `http://localhost:8080/api/api-docs`

## Tài khoản mặc định

Sau khi chạy database migrations (V2__seed_data.sql), người dùng mặc định sau được tạo:

- **Tên đăng nhập**: `admin`
- **Mật khẩu**: `admin123`
- **Vai trò**: `ADMIN`

**Dữ liệu mẫu mặc định:**

- **Khu vực**: Main Hall, VIP Room, Outdoor, Private Room
- **Bàn**: 13 bàn trên tất cả khu vực (A01-A06, V01-V03, O01-O02, P01-P02)
- **Danh mục thực đơn**: Appetizers, Main Courses, Seafood, Desserts, Beverages
- **Món ăn**: 10 món bao gồm Spring Rolls, Beef Steak, Grilled Salmon, v.v.
- **Combos**: 4 set combo (Lunch Special, Dinner Feast, Seafood Deluxe, Family Pack)

## Database Migrations

Dự án sử dụng Flyway cho database migrations. Các file migration nằm ở:
```
src/main/resources/db/migration/
```

Migrations chạy tự động khi khởi động ứng dụng. Các migration hiện tại:

- **V1__init_schema.sql** - Schema database ban đầu với tất cả bảng chính
- **V2__seed_data.sql** - Dữ liệu mẫu để test (admin user, areas, tables, menu)
- **V3__fix_admin_password.sql** - Sửa hash mật khẩu admin
- **V4__create_payments_table.sql** - Tạo bảng payments
- **V5__add_employee_type.sql** - Thêm cột employee_type vào users
- **V6__create_employees_table.sql** - Tạo bảng employees riêng biệt
- **V7__add_menu_item_details.sql** - Thêm nguyên liệu và xuất xứ vào menu items
- **V8__add_table_price.sql** - Thêm cột price vào restaurant_tables
- **V9__test_penalty_fee.sql** - Dữ liệu test cho tính toán phí phạt
- **V10__test_penalty_fee_v2.sql** - Dữ liệu test thêm cho phí phạt
- **V11__remove_payment_unique_constraint.sql** - Xóa unique constraint trên payments
- **V12__create_bills_table.sql** - Tạo bảng bills để theo dõi thanh toán
- **V13__update_payments_table.sql** - Cập nhật payments để liên kết với bills
- **V14__insert_sample_data_for_bill_payment_flow.sql** - Dữ liệu mẫu cho luồng bill/payment
- **V15__make_reservation_id_nullable.sql** - Làm reservation_id nullable trong payments

## Cấu trúc dự án

```
restaurant/
├── src/
│   ├── main/
│   │   ├── java/com/tkayn/restaurant/
│   │   │   ├── config/          # Các class cấu hình (Security, JWT, Swagger)
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── exception/       # Exception handlers
│   │   │   ├── repository/      # JPA repositories
│   │   │   ├── security/        # Cấu hình bảo mật (JWT, filters)
│   │   │   ├── service/         # Layer logic nghiệp vụ
│   │   │   └── RestaurantApplication.java
│   │   └── resources/
│   │       ├── application.yaml # Cấu hình ứng dụng
│   │       └── db/migration/    # Database migrations Flyway
│   └── test/                   # File test
├── pom.xml                      # Cấu hình Maven
└── README.md                    # File này
```

## API Endpoints

### Xác thực
- `POST /api/auth/login` - Đăng nhập và tạo JWT token
- `POST /api/auth/register` - Đăng ký người dùng

### Khu vực
- `GET /api/areas` - Lấy tất cả khu vực
- `POST /api/areas` - Tạo khu vực (Chỉ Admin)
- `PUT /api/areas/{id}` - Cập nhật khu vực (Chỉ Admin)
- `DELETE /api/areas/{id}` - Xóa khu vực (Chỉ Admin)

### Bàn
- `GET /api/tables` - Lấy tất cả bàn
- `GET /api/tables/{id}` - Lấy bàn theo ID
- `POST /api/tables` - Tạo bàn (Chỉ Admin)
- `PUT /api/tables/{id}` - Cập nhật bàn (Chỉ Admin)
- `DELETE /api/tables/{id}` - Xóa bàn (Chỉ Admin)

### Thực đơn
- `GET /api/menu/categories` - Lấy tất cả danh mục
- `GET /api/menu/items` - Lấy tất cả món ăn
- `GET /api/menu/combos` - Lấy tất cả combos
- `POST /api/menu/items` - Tạo món ăn (Chỉ Admin)
- `PUT /api/menu/items/{id}` - Cập nhật món ăn (Chỉ Admin)
- `DELETE /api/menu/items/{id}` - Xóa món ăn (Chỉ Admin)

### Đặt bàn
- `GET /api/reservations` - Lấy tất cả đặt bàn
- `GET /api/reservations/{id}` - Lấy đặt bàn theo ID
- `POST /api/reservations` - Tạo đặt bàn
- `PUT /api/reservations/{id}` - Cập nhật đặt bàn
- `DELETE /api/reservations/{id}` - Hủy đặt bàn

### Đặt trước
- `GET /api/preorders` - Lấy tất cả đặt trước
- `GET /api/preorders/{id}` - Lấy đặt trước theo ID
- `POST /api/preorders` - Tạo đặt trước
- `PUT /api/preorders/{id}` - Cập nhật đặt trước
- `DELETE /api/preorders/{id}` - Xóa đặt trước

### Hóa đơn
- `GET /api/bills` - Lấy tất cả hóa đơn
- `GET /api/bills/{id}` - Lấy hóa đơn theo ID
- `POST /api/bills` - Tạo hóa đơn
- `PUT /api/bills/{id}` - Cập nhật hóa đơn

### Thanh toán
- `GET /api/payments` - Lấy tất cả thanh toán
- `GET /api/payments/{id}` - Lấy thanh toán theo ID
- `POST /api/payments` - Tạo thanh toán

### Đánh giá
- `GET /api/reviews` - Lấy tất cả đánh giá
- `GET /api/reviews/{id}` - Lấy đánh giá theo ID
- `POST /api/reviews` - Tạo đánh giá

### Nhân viên
- `GET /api/employees` - Lấy tất cả nhân viên
- `POST /api/employees` - Tạo nhân viên (Chỉ Admin)
- `PUT /api/employees/{id}` - Cập nhật nhân viên (Chỉ Admin)
- `DELETE /api/employees/{id}` - Xóa nhân viên (Chỉ Admin)

### Kho hàng
- `GET /api/inventory` - Lấy tất cả mặt hàng kho
- `POST /api/inventory` - Tạo mặt hàng kho (Chỉ Admin)
- `PUT /api/inventory/{id}` - Cập nhật mặt hàng kho (Chỉ Admin)

### Quy tắc định giá
- `GET /api/pricing-rules` - Lấy tất cả quy tắc định giá
- `POST /api/pricing-rules` - Tạo quy tắc định giá (Chỉ Admin)
- `PUT /api/pricing-rules/{id}` - Cập nhật quy tắc định giá (Chỉ Admin)
- `DELETE /api/pricing-rules/{id}` - Xóa quy tắc định giá (Chỉ Admin)

Để xem tài liệu API hoàn chỉnh với ví dụ request/response, truy cập Swagger UI tại `http://localhost:8080/api/swagger-ui.html`

## Công nghệ sử dụng

- **Spring Boot 4.0.5** - Framework ứng dụng
- **Spring Data JPA** - Database ORM với Hibernate
- **Spring Security** - Framework bảo mật với xác thực JWT
- **PostgreSQL** - Cơ sở dữ liệu quan hệ
- **Flyway** - Công cụ database migration
- **JWT (jjwt 0.12.3)** - Xác thực dựa trên token
- **MapStruct 1.5.5** - Bean mapping
- **Lombok** - Giảm code boilerplate
- **SpringDoc OpenAPI 2.7.0** - Tài liệu API với Swagger UI
- **Maven** - Quản lý build và dependencies

## Phát triển

### Chạy Tests

```bash
./mvnw test
```

Trên Windows:
```bash
mvnw.cmd test
```

### Phong cách Code

Dự án sử dụng Lombok để giảm code boilerplate. Đảm bảo cài đặt plugin Lombok trong IDE của bạn.

### Phát triển Database

Khi thực hiện thay đổi database:
1. Tạo file migration Flyway mới trong `src/main/resources/db/migration/`
2. Đặt tên theo pattern: `V{version}__description.sql`
3. Migration sẽ chạy tự động khi khởi động ứng dụng

## Xử lý sự cố

### Cổng đang được sử dụng

Nếu cổng 8080 đang được sử dụng, thay đổi cổng trong `application.yaml`:

```yaml
server:
  port: 8081
```

### Vấn đề kết nối Database

Đảm bảo PostgreSQL đang chạy và thông tin đăng nhập database đúng trong `application.yaml`. Kiểm tra:
- Service PostgreSQL đang chạy
- Database `Restaurant` tồn tại
- Tên đăng nhập và mật khẩu đúng
- PostgreSQL đang chấp nhận kết nối trên cổng 5432

### Vấn đề Flyway Migration

Nếu bạn gặp vấn đề với migration, bạn có thể reset database:

```sql
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
```

Sau đó khởi động lại ứng dụng để chạy lại migrations.

**Cảnh báo**: Điều này sẽ xóa tất cả dữ liệu trong database.

### Vấn đề JWT Token

Nếu bạn gặp vấn đề với xác thực JWT, kiểm tra:
- JWT_SECRET được đặt đúng trong application.yaml
- JWT_EXPIRATION được đặt (mặc định: 86400000 ms = 24 giờ)
- Token chưa hết hạn

