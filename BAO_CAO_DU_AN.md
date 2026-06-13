# BÁO CÁO ĐỒ ÁN MÔN HỌC
## HỆ THỐNG QUẢN LÝ NHÀ HÀNG RESTAURANT API

---

### 1. GIỚI THIỆU DỰ ÁN

Hệ thống Quản lý Nhà hàng (Restaurant API) là một ứng dụng backend được xây dựng nhằm hỗ trợ các nhà hàng trong việc quản lý hoạt động kinh doanh một cách hiệu quả và hiện đại. Hệ thống cung cấp giải pháp toàn diện từ việc quản lý bàn, thực đơn, đặt bàn, thanh toán đến quản lý nhân viên và kho hàng.

---

### 2. MỤC TIÊU CỦA HỆ THỐNG

Hệ thống được phát triển với các mục tiêu chính:

- **Tự động hóa quy trình vận hành**: Giảm thiểu công việc thủ công, tăng cường hiệu quả quản lý
- **Cải thiện trải nghiệm khách hàng**: Hỗ trợ đặt bàn, đặt món trước, thanh toán thuận tiện
- **Quản lý tài chính hiệu quả**: Theo dõi hóa đơn, thanh toán, định giá linh hoạt
- **Tối ưu hóa nguồn lực**: Quản lý nhân viên, kho hàng, bàn khu vực hợp lý
- **Cung cấp dữ liệu phân tích**: Hỗ trợ ra quyết định kinh doanh dựa trên dữ liệu thực tế

---

### 3. CÁC CHỨC NĂNG CHÍNH CỦA HỆ THỐNG

#### 3.1 Quản lý Người dùng và Phân quyền

Hệ thống hỗ trợ quản lý tài khoản người dùng với cơ chế xác thực bảo mật:

- **Đăng ký và đăng nhập**: Người dùng có thể tạo tài khoản và đăng nhập vào hệ thống
- **Phân quyền theo vai trò**: Hệ thống phân quyền cho các vai trò khác nhau (Admin, Khách hàng, Nhân viên)
- **Bảo mật với JWT**: Sử dụng JSON Web Token để đảm bảo an toàn cho các yêu cầu API
- **Quản lý thông tin cá nhân**: Người dùng có thể cập nhật thông tin cá nhân

**Lợi ích cho người dùng**:
- Bảo mật thông tin cá nhân và dữ liệu giao dịch
- Kiểm soát quyền truy cập phù hợp với từng vai trò
- Trải nghiệm đăng nhập an toàn và tiện lợi

#### 3.2 Quản lý Khu vực và Bàn

Hệ thống hỗ trợ quản lý không gian nhà hàng một cách linh hoạt:

- **Quản lý khu vực**: Phân chia nhà hàng thành các khu vực khác nhau (Main Hall, VIP Room, Outdoor, Private Room)
- **Quản lý bàn**: Theo dõi thông tin từng bàn (sức chứa, giá, trạng thái)
- **Kiểm tra tình trạng bàn**: Xem bàn đang trống hay đã được đặt
- **Định giá bàn**: Thiết lập giá bàn theo khu vực và loại bàn

**Lợi ích cho người dùng**:
- Quản lý không gian nhà hàng hiệu quả
- Tối ưu hóa việc phân bổ bàn cho khách hàng
- Tránh tình trạng overbooking hoặc bàn trống lãng phí

#### 3.3 Quản lý Thực đơn

Hệ thống cung cấp công cụ quản lý thực đơn toàn diện:

- **Quản lý danh mục món ăn**: Phân loại món ăn theo nhóm (Appetizers, Main Courses, Seafood, Desserts, Beverages)
- **Quản lý món ăn chi tiết**: Lưu trữ thông tin món ăn (tên, giá, nguyên liệu, xuất xứ)
- **Quản lý set combo**: Tạo các combo món ăn để phục vụ nhu cầu đa dạng
- **Cập nhật thực đơn**: Thêm, sửa, xóa món ăn dễ dàng

**Lợi ích cho người dùng**:
- Khách hàng dễ dàng tìm kiếm và chọn món theo sở thích
- Nhà hàng linh hoạt thay đổi thực đơn theo mùa hoặc nhu cầu
- Combo giúp tăng doanh thu và trải nghiệm khách hàng

#### 3.4 Hệ thống Đặt bàn

Hệ thống hỗ trợ đặt bàn online thuận tiện cho khách hàng:

- **Đặt bàn theo thời gian**: Khách hàng chọn khung giờ mong muốn
- **Chọn bàn cụ thể**: Khách hàng có thể chọn bàn theo khu vực và số lượng khách
- **Xác nhận đặt bàn**: Hệ thống tạo mã xác nhận cho mỗi đặt bàn
- **Theo dõi trạng thái**: Theo dõi tình trạng đặt bàn (chờ xác nhận, đã xác nhận, đã hủy)

**Lợi ích cho người dùng**:
- Khách hàng đặt bàn trước mà không cần gọi điện
- Tránh tình trạng đến nhà hàng không có bàn trống
- Nhà hàng dự báo được lượng khách để chuẩn bị

#### 3.5 Hệ thống Đặt trước Món ăn

Khách hàng có thể đặt món trước khi đến nhà hàng:

- **Đặt món trước đặt bàn**: Liên kết đặt món với đặt bàn
- **Chọn món đa dạng**: Có thể đặt nhiều món khác nhau
- **Lưu thông tin đặt món**: Theo dõi chi tiết các món đã đặt

**Lợi ích cho người dùng**:
- Khách hàng không cần chờ đợi khi đến nhà hàng
- Nhà hàng chuẩn bị nguyên liệu và nấu trước, tiết kiệm thời gian
- Tăng trải nghiệm khách hàng với dịch vụ nhanh chóng

#### 3.6 Xử lý Hóa đơn và Thanh toán

Hệ thống cung cấp giải pháp thanh toán linh hoạt:

- **Tạo hóa đơn**: Tự động tạo hóa đơn từ đặt bàn
- **Theo dõi thanh toán**: Ghi nhận các khoản thanh toán cho hóa đơn
- **Thanh toán nhiều lần**: Hỗ trợ chia nhỏ thanh toán cho một hóa đơn
- **Cập nhật trạng thái thanh toán**: Theo dõi tiến độ thanh toán

**Lợi ích cho người dùng**:
- Quản lý thu chi rõ ràng, minh bạch
- Hỗ trợ khách hàng thanh toán linh hoạt (tiền mặt, thẻ, chuyển khoản)
- Giảm thiểu sai sót trong quá trình thanh toán

#### 3.7 Hệ thống Đánh giá

Khách hàng có thể đánh giá dịch vụ của nhà hàng:

- **Đánh giá sao**: Khách hàng đánh giá từ 1-5 sao
- **Gửi nhận xét**: Khách hàng có thể viết nhận xét chi tiết
- **Xem đánh giá**: Nhà hàng và khách hàng khác có thể xem đánh giá

**Lợi ích cho người dùng**:
- Nhà hàng nhận được phản hồi để cải thiện dịch vụ
- Khách hàng mới có thể tham khảo đánh giá trước khi đến
- Tạo sự tin cậy và minh bạch cho nhà hàng

#### 3.8 Quản lý Nhân viên

Hệ thống hỗ trợ quản lý nhân sự hiệu quả:

- **Hồ sơ nhân viên**: Lưu trữ thông tin nhân viên (tên, loại nhân viên, liên hệ)
- **Phân loại nhân viên**: Phân loại theo vai trò (phục vụ, bếp, quản lý)
- **Quản lý thông tin**: Cập nhật thông tin nhân viên khi cần thiết

**Lợi ích cho người dùng**:
- Quản lý nhân sự tập trung và dễ dàng
- Phân công công việc hợp lý theo loại nhân viên
- Theo dõi thông tin nhân viên để đánh giá hiệu quả

#### 3.9 Theo dõi Kho hàng

Hệ thống hỗ trợ quản lý nguyên vật liệu:

- **Theo dõi mặt hàng**: Lưu trữ thông tin các mặt hàng trong kho
- **Quản lý số lượng**: Theo dõi số lượng tồn kho
- **Cảnh báo tồn kho**: Thiết lập mức tồn kho tối thiểu để cảnh báo
- **Quản lý nhà cung cấp**: Theo dõi thông tin nhà cung cấp

**Lợi ích cho người dùng**:
- Tránh tình trạng thiếu nguyên liệu khi cần
- Tối ưu hóa lượng hàng tồn kho, giảm lãng phí
- Chủ động đặt hàng từ nhà cung cấp khi cần

#### 3.10 Quy tắc Định giá Động

Hệ thống hỗ trợ định giá linh hoạt theo thời gian:

- **Giảm giá theo thời gian**: Thiết lập giảm giá vào các khung giờ cụ thể
- **Phụ phí theo ngày**: Thêm phụ phí vào ngày lễ, cuối tuần
- **Định giá theo ngày cụ thể**: Thiết lập giá đặc biệt cho các sự kiện

**Lợi ích cho người dùng**:
- Tối ưu hóa doanh thu theo thời điểm
- Thu hút khách hàng vào các khung giờ vắng khách
- Linh hoạt điều chỉnh giá theo thị trường

---

### 4. CÔNG NGHỆ SỬ DỤNG

Hệ thống được xây dựng với các công nghệ hiện đại:

- **Spring Boot 4.0.5**: Framework ứng dụng Java mạnh mẽ
- **Spring Security**: Cơ chế bảo mật và xác thực
- **PostgreSQL**: Cơ sở dữ liệu quan hệ đáng tin cậy
- **JWT**: Xác thực dựa trên token bảo mật
- **Flyway**: Quản lý phiên bản cơ sở dữ liệu
- **SpringDoc OpenAPI**: Tài liệu API tự động với Swagger UI

---

### 5. LỢI ÍCH CỦA HỆ THỐNG

#### 5.1 Đối với Nhà hàng

- **Tăng hiệu quả vận hành**: Tự động hóa quy trình, giảm công việc thủ công
- **Tối ưu doanh thu**: Định giá linh hoạt, quản lý bàn hiệu quả
- **Cải thiện dịch vụ**: Phản hồi khách hàng, chuẩn bị tốt hơn
- **Quản lý tài chính**: Theo dõi thu chi minh bạch
- **Ra quyết định dựa trên dữ liệu**: Phân tích đánh giá, đặt bàn, thanh toán

#### 5.2 Đối với Khách hàng

- **Trải nghiệm thuận tiện**: Đặt bàn, đặt món online dễ dàng
- **Tiết kiệm thời gian**: Không chờ đợi khi đến nhà hàng
- **Thanh toán linh hoạt**: Nhiều phương thức thanh toán
- **Đánh giá dịch vụ**: Góp ý cải thiện chất lượng
- **Thông tin minh bạch**: Xem thực đơn, giá, đánh giá rõ ràng

#### 5.3 Đối với Nhân viên

- **Làm việc hiệu quả**: Thông tin đặt bàn, đặt món rõ ràng
- **Giảm sai sót**: Hệ thống tự động hóa nhiều quy trình
- **Phân công hợp lý**: Quản lý theo loại nhân viên
- **Theo dõi hiệu quả**: Dữ liệu để đánh giá hiệu suất

---

### 6. KẾT LUẬN

Hệ thống Quản lý Nhà hàng Restaurant API là một giải pháp toàn diện giúp nhà hàng hiện đại hóa quy trình vận hành, nâng cao trải nghiệm khách hàng và tối ưu hóa hiệu quả kinh doanh. Với các chức năng từ quản lý bàn, thực đơn, đặt bàn đến thanh toán, đánh giá, hệ thống đáp ứng đầy đủ nhu cầu của một nhà hàng hiện đại.

Hệ thống được xây dựng trên nền tảng công nghệ hiện đại, đảm bảo tính bảo mật, mở rộng và dễ bảo trì. Trong tương lai, hệ thống có thể mở rộng thêm các chức năng như tích hợp cổng thanh toán trực tuyến, quản lý chương trình khách hàng thân thiết, phân tích dữ liệu nâng cao, và tích hợp với các nền tảng giao đồ ăn.

---

**Người thực hiện**: [Tên sinh viên]
**Môn học**: [Tên môn học]
**Năm học**: [Năm học]
