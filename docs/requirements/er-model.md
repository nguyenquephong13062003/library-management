# ER Model: Hệ thống quản lý thư viện

- Phiên bản: 1.0.0, 23/12/2026. Mô hình khái niệm đã duyệt; phần cột chi tiết đã duyệt cùng `plan.md` ngày 23/12/2026
- Loại dự án: LARGE (đề tài bắt buộc microservices)
- Mọi bảng nghiệp vụ còn có `id`, `created_at`, `updated_at`, `version` theo `BaseEntity`, không liệt kê lại.

| Service | Entity nghiệp vụ |
|---|---|
| catalog-service | books, authors, categories, books_authors, books_categories |
| member-service | members |
| inventory-service | book_copies, copy_reservations |
| circulation-service | loans, loan_renewals |
| fine-service | fine_policies, fines |
| notification-service | notifications |

Bảng kỹ thuật (BR-031, BR-032): `outbox_events` ở service phát sự kiện, `processed_messages` ở service nhận sự kiện, `idempotency_keys` ở circulation-service.

## Sơ đồ trong từng service

```mermaid
erDiagram
    books ||--|{ books_authors : has
    authors ||--o{ books_authors : writes
    books ||--|{ books_categories : has
    categories ||--o{ books_categories : groups
    book_copies ||--o{ copy_reservations : held_by
    loans ||--o{ loan_renewals : extended_by
    fine_policies ||--o{ fines : applied_to
    members
    notifications
```

## Tham chiếu giữa các service (chỉ lưu ID, không có khóa ngoại)

| Từ | Tới | Ý nghĩa | BR |
|---|---|---|---|
| book_copies | books | Bản sao thuộc đầu sách nào | BR-010 |
| copy_reservations | loans | Giữ bản sao cho phiếu nào | BR-015 |
| loans | members, books, book_copies | Ai mượn cuốn nào | BR-015 |
| fines | loans, members | Phạt của phiếu nào | BR-022 |
| notifications | loans, members | Báo cho ai về phiếu nào | BR-026, BR-027 |

## Entity

| Entity | Mục đích | Trạng thái, luồng | Cách xóa | BR | Mức linh hoạt |
|---|---|---|---|---|---|
| books | Đầu sách | không | Ngừng dùng, không xóa thật | BR-001, BR-004 | L0 |
| authors | Tác giả | không | Cấm xóa khi còn sách | BR-002 | L0 |
| categories | Thể loại | không | Ngừng dùng | BR-003 | L1 |
| books_authors, books_categories | Bảng nối | không | Xóa thật khi sửa sách | BR-005 | L0 |
| members | Độc giả và thẻ; có liên kết tài khoản Keycloak để xác định phạm vi OWN | ACTIVE ↔ SUSPENDED; ACTIVE, SUSPENDED → CLOSED | Không xóa, chuyển CLOSED | BR-006 đến BR-009, BR-029 | L0 |
| book_copies | Cuốn sách vật lý | AVAILABLE → ON_LOAN → AVAILABLE; AVAILABLE ↔ DAMAGED; AVAILABLE, DAMAGED → LOST | Không xóa | BR-010, BR-011 | L0 |
| copy_reservations | Khóa bản sao cho phiếu mượn | HELD → RELEASED | Không xóa | BR-013, BR-014 | L0 |
| loans | Phiếu mượn | PENDING → BORROWED → RETURNED; PENDING → REJECTED | Không xóa | BR-015 đến BR-021 | L0 |
| loan_renewals | Lịch sử gia hạn: hạn cũ, hạn mới | không | Không xóa | BR-018, BR-021 | L0 |
| fine_policies | Đơn giá phạt theo thời gian hiệu lực | không | Không xóa | BR-023 | L2: đơn giá là chính sách giá |
| fines | Khoản phạt, lưu đơn giá và chính sách đã áp dụng | không | Không xóa | BR-022, BR-024, BR-025 | L0 |
| notifications | Thông báo trong ứng dụng, có thời điểm đã đọc | không | Không xóa | BR-026 đến BR-028 | L0 |

"Quá hạn" không phải trạng thái lưu trong database. Phiếu BORROWED có `due_on` trước ngày hôm nay (Asia/Ho_Chi_Minh) là quá hạn, nên không có nguy cơ trạng thái lệch với hạn trả.

## Cột chi tiết

Không có số liệu về lượng dữ liệu; giả định dưới 100.000 phiếu mỗi năm và giữ toàn bộ.

### catalog-service

**books**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| title | varchar(300) | không | không | Tên sách | BR-001 |
| isbn | varchar(13) | có | có | Đúng 13 chữ số; sách cũ có thể không có | BR-001 |
| publisher | varchar(200) | có | không | Nhà xuất bản | BR-001 |
| published_year | integer | có | không | 1000 đến 9999 | BR-001 |
| description | text | có | không | Mô tả | BR-001 |
| is_active | boolean | không | không | Mặc định true; false thì không cho mượn mới | BR-001 |

**authors**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| full_name | varchar(200) | không | không | Cho phép trùng tên | BR-002 |

**categories**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| code | varchar(50) | không | có | Không đổi sau khi tạo | BR-003 |
| name | varchar(100) | không | không | Tên hiển thị | BR-003 |
| sort_order | integer | không | không | Mặc định 0 | BR-003 |
| is_active | boolean | không | không | Mặc định true | BR-003 |

**books_authors**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| book_id | uuid | không | khóa chính ghép | FK books, xóa cha: RESTRICT | BR-005 |
| author_id | uuid | không | khóa chính ghép | FK authors, xóa cha: RESTRICT | BR-005 |

**books_categories**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| book_id | uuid | không | khóa chính ghép | FK books, xóa cha: RESTRICT | BR-005 |
| category_id | uuid | không | khóa chính ghép | FK categories, xóa cha: RESTRICT | BR-005 |

### member-service

**members**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| user_id | uuid | không | có | Tài khoản Keycloak, không đổi sau khi tạo; dùng cho phạm vi OWN | BR-029 |
| card_number | varchar(20) | không | có | Số thẻ | BR-007 |
| full_name | varchar(200) | không | không | **Dữ liệu cá nhân** | BR-006 |
| email | varchar(254) | không | có | **Dữ liệu cá nhân**, lưu chữ thường | BR-006 |
| phone | varchar(20) | có | không | **Dữ liệu cá nhân** | BR-006 |
| card_status | varchar(20) | không | không | ACTIVE, SUSPENDED, CLOSED; mặc định ACTIVE | BR-007, BR-008 |
| card_expires_on | date | không | không | Còn dùng được hết ngày này | BR-008 |

### inventory-service

**book_copies**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| book_id | uuid | không | không | ID đầu sách ở catalog, có index | BR-010 |
| barcode | varchar(50) | không | có | Mã vạch | BR-010 |
| status | varchar(20) | không | không | AVAILABLE, ON_LOAN, DAMAGED, LOST. ON_LOAN lặp với reservation HELD để đếm nhanh, luôn đổi cùng transaction | BR-011 |

**copy_reservations**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| loan_id | uuid | không | có | Một phiếu chỉ giữ một lần, nên gọi lại an toàn | BR-015, BR-031 |
| book_copy_id | uuid | không | unique khi status = HELD | FK book_copies, RESTRICT | BR-013, BR-014 |
| status | varchar(20) | không | không | HELD, RELEASED | BR-014 |
| released_at | timestamptz | có | không | Có khi RELEASED | BR-017 |

### circulation-service

**loans**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| member_id | uuid | không | không | ID độc giả, có index | BR-015 |
| member_user_id | uuid | không | không | Chụp lại từ member để lọc OWN, có index | BR-029 |
| book_id | uuid | không | không | ID đầu sách | BR-015 |
| book_title | varchar(300) | không | không | Chụp lại lúc mượn để hiển thị và thông báo | BR-015 |
| book_copy_id | uuid | có | không | Có khi giữ được bản sao | BR-016 |
| copy_barcode | varchar(50) | có | không | Chụp lại | BR-016 |
| status | varchar(20) | không | không | PENDING, BORROWED, RETURNED, REJECTED; có index | BR-015, BR-017 |
| rejection_reason | varchar(50) | có | không | Mã lỗi khi REJECTED | BR-013 |
| borrowed_at | timestamptz | có | không | Lúc chuyển BORROWED | BR-019 |
| due_on | date | có | không | Hạn trả hiện tại; có index | BR-019, BR-020 |
| returned_at | timestamptz | có | không | Lúc trả | BR-017 |
| renewal_count | integer | không | không | Mặc định 0; lặp với loan_renewals, đổi cùng transaction | BR-021 |
| due_soon_notified_on | date | có | không | Hạn trả đã được nhắc; gia hạn thì nhắc lại | BR-028 |
| overdue_notified_on | date | có | không | Hạn trả đã báo quá hạn | BR-028 |

**loan_renewals**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| loan_id | uuid | không | unique cùng renewal_number | FK loans, RESTRICT | BR-018 |
| renewal_number | integer | không | unique cùng loan_id | 1, 2 | BR-021 |
| previous_due_on | date | không | không | Hạn cũ | BR-018 |
| new_due_on | date | không | không | Hạn mới | BR-018 |
| renewed_by | uuid | không | không | Tài khoản thực hiện | BR-030 |

**idempotency_keys**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| user_id | uuid | không | unique cùng key | Người gọi | BR-031 |
| idempotency_key | varchar(100) | không | unique cùng user_id | Giá trị header | BR-031 |
| request_hash | varchar(64) | không | không | SHA-256 nội dung | BR-031 |
| loan_id | uuid | không | không | FK loans; trả lại kết quả của phiếu này | BR-031 |

**outbox_events**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| topic | varchar(200) | không | không | Tên topic Kafka | BR-032 |
| message_key | varchar(100) | không | không | ID phiếu | BR-032 |
| payload | jsonb | không | không | Nội dung theo contracts/events | BR-032 |
| published_at | timestamptz | có | không | Null là chưa gửi, có index một phần | BR-032 |

### fine-service

**fine_policies**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| daily_rate | numeric(19,2) | không | không | VND, lớn hơn 0 | BR-023 |
| valid_from | date | không | không | Khoảng [from, to), không chồng nhau (exclude) | BR-023 |
| valid_to | date | có | không | Null là chưa kết thúc | BR-023 |

**fines**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| loan_id | uuid | không | có | Mỗi phiếu tối đa một khoản phạt | BR-022 |
| member_id | uuid | không | không | Có index | BR-022 |
| member_user_id | uuid | không | không | Lọc OWN, có index | BR-029 |
| book_title | varchar(300) | không | không | Chụp lại | BR-022 |
| due_on | date | không | không | Hạn trả cuối cùng sau gia hạn | BR-023 |
| returned_on | date | không | không | Ngày trả theo giờ Việt Nam | BR-023 |
| days_late | integer | không | không | returned_on - due_on, lớn hơn 0 | BR-023 |
| fine_policy_id | uuid | không | không | FK, chính sách có hiệu lực vào ngày trả | BR-024 |
| daily_rate | numeric(19,2) | không | không | Chụp lại đơn giá | BR-024 |
| amount | numeric(19,2) | không | không | days_late × daily_rate, lưu để số cũ không đổi | BR-022, BR-024 |

### notification-service

**notifications**

| Cột | Kiểu | Null | Unique | Quy tắc / ý nghĩa | BR |
|---|---|---|---|---|---|
| member_id | uuid | không | không | Độc giả | BR-026 |
| user_id | uuid | không | không | Người nhận, có index | BR-028 |
| type | varchar(20) | không | unique cùng loan_id, due_on | DUE_SOON, OVERDUE | BR-026, BR-027 |
| loan_id | uuid | không | unique cùng type, due_on | Phiếu mượn | BR-026 |
| book_title | varchar(300) | không | không | Để tạo nội dung | BR-026 |
| due_on | date | không | unique cùng type, loan_id | Hạn trả | BR-026 |
| read_at | timestamptz | có | không | Null là chưa đọc | BR-028 |

**processed_messages** (inventory, fine, notification): `message_id uuid` là khóa chính, `processed_at timestamptz`. Ghi cùng transaction với nghiệp vụ (BR-031, BR-032).

Đơn giá đầu tiên 5.000 VND có hiệu lực từ 01/01/2026 được nạp bằng migration của fine-service.

## Cách mô hình xử lý rủi ro ở mục 9 của đề tài

| Rủi ro | Cách xử lý |
|---|---|
| Cho mượn vượt số bản sao | Phiếu chỉ thành BORROWED sau khi Inventory giữ được một bản sao cụ thể |
| Một bản sao cấp cho nhiều người | Database chỉ cho phép một `copy_reservations` HELD trên mỗi bản sao (unique có điều kiện) |
| Gửi lặp yêu cầu mượn | `Idempotency-Key` khi tạo phiếu; mỗi phiếu chỉ có một lần giữ |
| Tính phạt sai khi gia hạn | Sự kiện trả sách mang hạn trả cuối cùng; mỗi phiếu có tối đa một khoản phạt |
| Đổi giá làm sai số cũ | Khoản phạt lưu đơn giá và ID chính sách lúc tính |

## Luồng giữa các service

1. Mượn: Circulation kiểm tra thẻ ở Member qua HTTP, tạo phiếu PENDING, gọi Inventory giữ bản sao qua HTTP. Giữ được thì BORROWED; hết bản sao thì REJECTED. Mất kết nối giữa chừng thì job đối soát hoàn tất hoặc nhả bản sao.
2. Trả: Circulation chuyển RETURNED và phát sự kiện qua outbox lên Kafka. Inventory nhả bản sao, Fine tính phạt.
3. Nhắc hạn: job của Circulation phát sự kiện sắp đến hạn và quá hạn. Notification tạo thông báo.

## Giới hạn đã biết

- Mượn nhiều cuốn trên một phiếu: phải thêm bảng chi tiết phiếu và chuyển đổi dữ liệu.
- Đặt chỗ trước khi hết sách, báo mất sách khi đang mượn, thu tiền phạt, gửi email: chưa có trong đề tài nên chưa thiết kế.
