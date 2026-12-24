# Sổ yêu cầu nghiệp vụ: Hệ thống quản lý thư viện

- Phiên bản: 1.0, chủ dự án duyệt ngày 23/12/2026
- Nguồn: `05_Library_Management.docx` (viết tắt "ĐT", số đi kèm là số mục trong đề tài)
- `FACT`: đề tài đã ghi. `FACT (duyệt 23/12/2026)`: AI đề xuất và chủ dự án đã chọn "Duyệt tất cả".

## 1. Yêu cầu

| Mã | Yêu cầu | Loại | Nguồn | Tính chắc chắn | Biến động | Trạng thái | Phần ER liên quan |
|---|---|---|---|---|---|---|---|
| BR-001 | Quản lý đầu sách | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | books |
| BR-002 | Quản lý tác giả | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | authors |
| BR-003 | Quản lý thể loại | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | categories |
| BR-004 | Độc giả tìm kiếm sách | Hành động | ĐT 3, 4.1 | FACT | Thấp | ACTIVE | books |
| BR-005 | Một sách có nhiều tác giả và nhiều thể loại | Dữ liệu | AI suy ra | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | books_authors, books_categories |
| BR-006 | Quản lý thông tin độc giả | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | members |
| BR-007 | Quản lý trạng thái thẻ độc giả | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | members |
| BR-008 | Thẻ có trạng thái ACTIVE, SUSPENDED hoặc CLOSED, và có ngày hết hạn | Quy tắc | AI suy ra | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | members |
| BR-009 | Chỉ thẻ ACTIVE và còn hạn mới được mượn hoặc gia hạn | Quy tắc | AI suy ra | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | members, loans |
| BR-010 | Quản lý số lượng bản sao của mỗi đầu sách | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | book_copies |
| BR-011 | Quản lý tình trạng từng bản sao | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | book_copies |
| BR-012 | Độc giả kiểm tra được bản sao còn khả dụng | Hành động | ĐT 4.1 | FACT | Thấp | ACTIVE | book_copies |
| BR-013 | Không cho mượn vượt số bản sao | Quy tắc | ĐT 9 | FACT | Thấp | ACTIVE | book_copies, copy_reservations |
| BR-014 | Một bản sao không được cấp cho nhiều độc giả cùng lúc | Quy tắc | ĐT 9 | FACT | Thấp | ACTIVE | copy_reservations |
| BR-015 | Tạo phiếu mượn và yêu cầu giữ bản sao | Hành động | ĐT 4.2 | FACT | Thấp | ACTIVE | loans, copy_reservations |
| BR-016 | Mỗi phiếu mượn ứng với đúng một bản sao | Quy tắc | AI suy ra | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | loans |
| BR-017 | Trả sách, Inventory cập nhật trạng thái bản sao | Hành động | ĐT 4.3 | FACT | Thấp | ACTIVE | loans, book_copies |
| BR-018 | Gia hạn phiếu mượn | Hành động | ĐT 3 | FACT | Thấp | ACTIVE | loans, loan_renewals |
| BR-019 | Quản lý hạn trả | Dữ liệu | ĐT 3 | FACT | Thấp | ACTIVE | loans |
| BR-020 | Mượn 14 ngày, tối đa 5 phiếu đang mượn mỗi độc giả | Quy tắc | AI đề xuất | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | loans |
| BR-021 | Gia hạn tối đa 2 lần, mỗi lần cộng 7 ngày vào hạn hiện tại; phiếu quá hạn không được gia hạn | Quy tắc | AI đề xuất | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | loans, loan_renewals |
| BR-022 | Tính phí phạt mô phỏng khi trả muộn | Quy tắc | ĐT 3, 4.4 | FACT | Thấp | ACTIVE | fines |
| BR-023 | Phí là 5.000 VND cho mỗi ngày trễ, tính theo hạn trả cuối cùng sau gia hạn | Quy tắc | AI đề xuất; ĐT 9 yêu cầu không tính sai khi gia hạn | FACT (duyệt 23/12/2026) | Cao (đơn giá) | ACTIVE | fine_policies, fines |
| BR-024 | Đổi đơn giá phạt không làm đổi khoản phạt đã tính | Quy tắc | AI suy ra | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | fines |
| BR-025 | Chỉ ghi nhận khoản phạt, không thu tiền trong hệ thống | Quy tắc | AI suy ra từ "mô phỏng" | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | fines |
| BR-026 | Thông báo sắp đến hạn | Thông báo | ĐT 3 | FACT | Thấp | ACTIVE | notifications |
| BR-027 | Thông báo quá hạn | Thông báo | ĐT 3, 4.4 | FACT | Thấp | ACTIVE | notifications |
| BR-028 | Báo sắp đến hạn trước 2 ngày, báo quá hạn một lần; hiển thị trong ứng dụng, không gửi email | Thông báo | AI đề xuất | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | notifications |
| BR-029 | Ba vai trò: ADMIN, LIBRARIAN, MEMBER | Quyền | AI đề xuất, đề tài không nêu | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | members (liên kết tài khoản) |
| BR-030 | Thủ thư lập và nhận trả phiếu; độc giả tự gia hạn phiếu của mình | Quyền | AI đề xuất | FACT (duyệt 23/12/2026) | Thấp | ACTIVE | loans |
| BR-031 | Thao tác có nguy cơ gửi lặp phải idempotent | Phi chức năng | ĐT 7.7 | FACT | Thấp | ACTIVE | idempotency_keys, processed_messages |
| BR-032 | Mỗi service sở hữu database riêng, sự kiện nghiệp vụ đi qua message broker | Phi chức năng | ĐT 5, 6 | FACT | Thấp | ACTIVE | outbox_events, processed_messages |

Các yêu cầu DevOps ở ĐT 7 và 8 (CI/CD, GHCR, rollback, Prometheus, Grafana, EFK, Correlation ID, Trivy) không cần lưu dữ liệu nghiệp vụ, nên sẽ nằm trong `plan.md`, không nằm trong ER.

## 2. Thuật ngữ

| Từ trong đề tài | Nghĩa | Tên trong ER |
|---|---|---|
| Đầu sách | Một tựa sách, không phải cuốn cụ thể | `books` |
| Bản sao | Một cuốn vật lý có mã vạch riêng | `book_copies` |
| Độc giả | Người có thẻ thư viện | `members` |
| Phiếu mượn | Một lần mượn một bản sao | `loans` |
| Giữ bản sao | Khóa bản sao cho một phiếu mượn | `copy_reservations` |
| Phí phạt mô phỏng | Số tiền tính ra, không thu tiền thật | `fines` |

## 3. Khác biệt giữa đề tài và AGENTS.md

| Điểm | Đề tài | AGENTS.md | Cách xử lý |
|---|---|---|---|
| Java | 21 | 25 | Java 25, chủ dự án chọn ngày 23/12/2026 |
| Gateway | Spring Cloud Gateway hoặc Nginx | Spring Cloud Gateway | Theo AGENTS.md, hợp cả hai |
| Messaging | RabbitMQ hoặc Kafka | Kafka cho sự kiện, RabbitMQ cho việc cần làm | Chỉ Kafka, vì mọi luồng ở đây là sự kiện |
| Đăng nhập | Không nêu | LARGE dùng Keycloak | Keycloak |

## 4. Bảng biến động (bước 3 của ER-AGENT.md)

| Mã | Điều có thể đổi | Bằng chứng | Khả năng | Ai đổi | Cần hiệu lực | Cần lịch sử | Mức chọn |
|---|---|---|---|---|---|---|---|
| BR-023 | Đơn giá phạt mỗi ngày | Là chính sách giá (tiêu chí Cao ở ER-AGENT.md 4.1) | Cao | ADMIN | Từ thời điểm chọn | Có | L2 |
| BR-003 | Danh sách thể loại | Đề tài coi thể loại là dữ liệu được quản lý | Trung bình | LIBRARIAN | Ngay | Không | L1 |
| BR-020, BR-021 | Số ngày mượn, số lần gia hạn, số phiếu tối đa | Không có | Thấp | - | - | - | L0, đặt trong cấu hình; phiếu cũ giữ hạn trả đã lưu |
| BR-028 | Số ngày báo trước | Không có | Thấp | - | - | - | L0, đặt trong cấu hình |
| BR-007 | Trạng thái thẻ | Không có; code rẽ nhánh theo từng giá trị | Thấp | - | - | - | L0 |
| BR-011 | Tình trạng bản sao | Không có; code rẽ nhánh theo từng giá trị | Thấp | - | - | - | L0 |
| BR-029 | Danh sách vai trò | Không có | Thấp | - | - | - | L0 |
