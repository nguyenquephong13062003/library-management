# Yêu cầu API

Nhóm A đến O và ma trận quyền: chủ dự án duyệt ngày 23/12/2026. Danh mục endpoint, đặc tả hành động và vai trò SERVICE: đã duyệt cùng `plan.md` ngày 23/12/2026. Hợp đồng: `contracts/{service}/openapi.yaml`.

| Nhóm | Quyết định | Nội dung | BR |
|---|---|---|---|
| A. CRUD | YES | books, authors, categories, members, book_copies, fine_policies; loans, fines, notifications không có sửa/xóa tự do | BR-001 đến BR-011, BR-023 |
| B. Phân quyền | YES | ADMIN, LIBRARIAN, MEMBER | BR-029, BR-030 |
| C. Tìm kiếm, lọc | YES | Sách theo tên, ISBN, tác giả, thể loại; phiếu theo trạng thái, quá hạn | BR-004, BR-012 |
| D. Hành động | YES | Mượn, trả, gia hạn; khóa và mở thẻ; đánh dấu bản sao hỏng, mất | BR-007, BR-011, BR-015, BR-017, BR-018 |
| E. Dashboard nghiệp vụ | NO | Đề tài chỉ yêu cầu dashboard Grafana | |
| F. Report | NO | Đề tài không nêu | |
| G. Thông báo | YES | Trong ứng dụng: sắp đến hạn, quá hạn | BR-026 đến BR-028 |
| H. Job | YES | Quét hạn trả hằng ngày, múi giờ Asia/Ho_Chi_Minh; đối soát phiếu PENDING; gửi outbox | BR-015, BR-026, BR-027 |
| I. File, import | NO | Đề tài không nêu | |
| J. Audit | NO | Đề tài không nêu; vẫn lưu lịch sử gia hạn | |
| K. Tích hợp ngoài | NO | Chỉ có Keycloak cho đăng nhập | |
| L. Realtime | NO | Đề tài không nêu | |
| M. Multi-tenant | NO | Một thư viện | |
| N. Yêu cầu tải | NO | Đề tài để load test ở phần mở rộng | |
| O. Xuất theo template | NO | Đề tài không nêu | |

## Ma trận quyền

| Entity / hành động | ADMIN | LIBRARIAN | MEMBER |
|---|---|---|---|
| books, authors, categories: xem, tìm | ALL | ALL | ALL |
| books, authors, categories: tạo, sửa, ngừng dùng | ALL | ALL | - |
| book_copies: xem số bản sao khả dụng | ALL | ALL | ALL |
| book_copies: tạo, đổi tình trạng | ALL | ALL | - |
| members: xem | ALL | ALL | OWN |
| members: tạo, sửa, khóa, mở, đóng thẻ | ALL | ALL | - |
| loans: xem | ALL | ALL | OWN |
| loans: tạo, trả | ALL | ALL | - |
| loans: gia hạn | ALL | ALL | OWN |
| fines: xem | ALL | ALL | OWN |
| fine_policies: xem | ALL | ALL | - |
| fine_policies: thêm đơn giá mới | ALL | - | - |
| notifications: xem, đánh dấu đã đọc | OWN | OWN | OWN |

Bổ sung **SERVICE** (gọi nội bộ bằng Client Credentials, không phải người dùng): xem books, authors, categories, members và số bản sao khả dụng ở phạm vi ALL; là vai trò duy nhất được giữ bản sao (API-031). Mọi hàng khác là `-`. Gateway không mở API-031 ra ngoài. MEMBER có thêm `/members/me`.

## Client

| Client | Ai dùng | Cập nhật được ngay không | Ghi chú |
|---|---|---|---|
| Postman, script demo | Người làm đề tài | Có | Đề tài không yêu cầu giao diện web |
| Các service nội bộ | SERVICE | Có, cùng monorepo | |

## Use case

| Mã | Use case | Vai trò |
|---|---|---|
| UC-01 | Tìm sách và xem số bản sao khả dụng | Tất cả |
| UC-02 | Quản lý danh mục sách | ADMIN, LIBRARIAN |
| UC-03 | Quản lý độc giả và thẻ | ADMIN, LIBRARIAN |
| UC-04 | Xem hồ sơ, phiếu, khoản phạt của mình; tự gia hạn | MEMBER |
| UC-05 | Quản lý bản sao | ADMIN, LIBRARIAN |
| UC-06 | Lập phiếu, nhận trả, gia hạn | ADMIN, LIBRARIAN |
| UC-07 | Xem khoản phạt, đặt đơn giá | ADMIN, LIBRARIAN (chỉ ADMIN đặt giá) |
| UC-08 | Đọc thông báo | Tất cả |

## Danh mục endpoint

| Mã | Endpoint | Việc | UC, BR | Quyền | Service | Biến động |
|---|---|---|---|---|---|---|
| API-001 | GET /api/v1/books | Tìm kiếm đầu sách | UC-01; BR-001, BR-004 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | catalog-service | Thấp |
| API-002 | GET /api/v1/books/{id} | Xem đầu sách | UC-01; BR-001 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | catalog-service | Thấp |
| API-003 | POST /api/v1/books | Tạo đầu sách | UC-02; BR-001, BR-005 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-004 | PUT /api/v1/books/{id} | Sửa đầu sách | UC-02; BR-001, BR-005 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-005 | POST /api/v1/books/{id}/deactivate | Ngừng cho mượn đầu sách | UC-02; BR-001 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-006 | POST /api/v1/books/{id}/activate | Cho mượn lại đầu sách | UC-02; BR-001 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-007 | GET /api/v1/authors | Danh sách tác giả | UC-01; BR-002 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | catalog-service | Thấp |
| API-008 | GET /api/v1/authors/{id} | Xem tác giả | UC-01; BR-002 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | catalog-service | Thấp |
| API-009 | POST /api/v1/authors | Tạo tác giả | UC-02; BR-002 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-010 | PUT /api/v1/authors/{id} | Sửa tác giả | UC-02; BR-002 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-011 | DELETE /api/v1/authors/{id} | Xóa tác giả chưa có sách | UC-02; BR-002 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Thấp |
| API-012 | GET /api/v1/categories | Danh sách thể loại | UC-01; BR-003 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | catalog-service | Trung bình |
| API-013 | GET /api/v1/categories/{id} | Xem thể loại | UC-01; BR-003 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | catalog-service | Trung bình |
| API-014 | POST /api/v1/categories | Tạo thể loại | UC-02; BR-003 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Trung bình |
| API-015 | PUT /api/v1/categories/{id} | Sửa hoặc ngừng dùng thể loại | UC-02; BR-003 | ADMIN ALL, LIBRARIAN ALL | catalog-service | Trung bình |
| API-016 | GET /api/v1/members | Tìm độc giả | UC-03; BR-006 | ADMIN ALL, LIBRARIAN ALL | member-service | Thấp |
| API-017 | GET /api/v1/members/me | Xem hồ sơ của mình | UC-04; BR-006 | MEMBER OWN | member-service | Thấp |
| API-018 | GET /api/v1/members/{id} | Xem độc giả | UC-03; BR-006, BR-009 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN, SERVICE ALL | member-service | Thấp |
| API-019 | POST /api/v1/members | Tạo độc giả và thẻ | UC-03; BR-006, BR-008 | ADMIN ALL, LIBRARIAN ALL | member-service | Thấp |
| API-020 | PUT /api/v1/members/{id} | Sửa thông tin, gia hạn thẻ | UC-03; BR-006, BR-008 | ADMIN ALL, LIBRARIAN ALL | member-service | Thấp |
| API-021 | POST /api/v1/members/{id}/suspend | Khóa thẻ | UC-03; BR-007, BR-008 | ADMIN ALL, LIBRARIAN ALL | member-service | Thấp |
| API-022 | POST /api/v1/members/{id}/reactivate | Mở khóa thẻ | UC-03; BR-007, BR-008 | ADMIN ALL, LIBRARIAN ALL | member-service | Thấp |
| API-023 | POST /api/v1/members/{id}/close | Đóng thẻ vĩnh viễn | UC-03; BR-007, BR-008 | ADMIN ALL, LIBRARIAN ALL | member-service | Thấp |
| API-024 | GET /api/v1/book-copies | Danh sách bản sao | UC-05; BR-010, BR-011 | ADMIN ALL, LIBRARIAN ALL | inventory-service | Thấp |
| API-025 | GET /api/v1/book-copies/availability | Số bản sao khả dụng của một đầu sách | UC-01; BR-012 | ADMIN ALL, LIBRARIAN ALL, MEMBER ALL, SERVICE ALL | inventory-service | Thấp |
| API-026 | GET /api/v1/book-copies/{id} | Xem bản sao | UC-05; BR-011 | ADMIN ALL, LIBRARIAN ALL | inventory-service | Thấp |
| API-027 | POST /api/v1/book-copies | Thêm bản sao | UC-05; BR-010 | ADMIN ALL, LIBRARIAN ALL | inventory-service | Thấp |
| API-028 | POST /api/v1/book-copies/{id}/mark-damaged | Đánh dấu hỏng | UC-05; BR-011 | ADMIN ALL, LIBRARIAN ALL | inventory-service | Thấp |
| API-029 | POST /api/v1/book-copies/{id}/mark-repaired | Đưa bản sao đã sửa vào dùng | UC-05; BR-011 | ADMIN ALL, LIBRARIAN ALL | inventory-service | Thấp |
| API-030 | POST /api/v1/book-copies/{id}/mark-lost | Đánh dấu mất | UC-05; BR-011 | ADMIN ALL, LIBRARIAN ALL | inventory-service | Thấp |
| API-031 | POST /api/v1/copy-reservations | Giữ bản sao cho phiếu (nội bộ, idempotent theo loanId) | UC-06; BR-013, BR-014, BR-015, BR-031 | SERVICE ALL | inventory-service | Thấp |
| API-032 | POST /api/v1/loans | Tạo phiếu mượn | UC-06; BR-009, BR-013, BR-015, BR-016, BR-020, BR-031 | ADMIN ALL, LIBRARIAN ALL | circulation-service | Thấp |
| API-033 | GET /api/v1/loans | Danh sách phiếu mượn | UC-04, UC-06; BR-015, BR-019 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN | circulation-service | Thấp |
| API-034 | GET /api/v1/loans/{id} | Xem phiếu mượn | UC-04, UC-06; BR-019 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN | circulation-service | Thấp |
| API-035 | POST /api/v1/loans/{id}/return | Trả sách | UC-06; BR-017, BR-022 | ADMIN ALL, LIBRARIAN ALL | circulation-service | Thấp |
| API-036 | POST /api/v1/loans/{id}/renew | Gia hạn | UC-04, UC-06; BR-009, BR-018, BR-021 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN | circulation-service | Thấp |
| API-037 | GET /api/v1/loans/{id}/renewals | Lịch sử gia hạn | UC-06; BR-018 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN | circulation-service | Thấp |
| API-038 | GET /api/v1/fines | Danh sách khoản phạt | UC-04, UC-07; BR-022 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN | fine-service | Thấp |
| API-039 | GET /api/v1/fines/{id} | Xem khoản phạt | UC-04, UC-07; BR-022, BR-024 | ADMIN ALL, LIBRARIAN ALL, MEMBER OWN | fine-service | Thấp |
| API-040 | GET /api/v1/fine-policies | Lịch sử đơn giá phạt | UC-07; BR-023 | ADMIN ALL, LIBRARIAN ALL | fine-service | Cao |
| API-041 | POST /api/v1/fine-policies | Đặt đơn giá phạt mới | UC-07; BR-023 | ADMIN ALL | fine-service | Cao |
| API-042 | GET /api/v1/notifications | Thông báo của mình | UC-08; BR-026, BR-027, BR-028 | ADMIN OWN, LIBRARIAN OWN, MEMBER OWN | notification-service | Thấp |
| API-043 | POST /api/v1/notifications/{id}/read | Đánh dấu đã đọc (gọi lại vẫn 200) | UC-08; BR-028 | ADMIN OWN, LIBRARIAN OWN, MEMBER OWN | notification-service | Thấp |

## Đặc tả hành động chính

### Tạo phiếu mượn (createLoan)
- Điều kiện: thẻ ACTIVE và còn hạn; đầu sách đang dùng; số phiếu PENDING + BORROWED dưới 5; còn bản sao.
- Thay đổi: tạo phiếu PENDING và idempotency key trong một transaction; gọi Inventory ngoài transaction; giữ được thì BORROWED với `due_on` = hôm nay + 14, hết bản sao thì REJECTED.
- Inventory không phản hồi: trả 202, phiếu ở PENDING. Job đối soát gọi lại (an toàn nhờ `loan_id` unique) cho tới khi có kết quả.
- Gọi lại cùng `Idempotency-Key`: trả kết quả của phiếu cũ, không tạo phiếu mới.

### Trả sách (returnLoan)
- Điều kiện: BORROWED. Thay đổi: RETURNED, `returned_at`, ghi outbox `circulation.loan.returned.v1`.
- Tác động: Inventory nhả bản sao; Fine tạo khoản phạt nếu ngày trả sau `due_on`. Gọi lại: 409.

### Gia hạn (renewLoan)
- Điều kiện: BORROWED, chưa quá hạn, thẻ dùng được, chưa đủ 2 lần; MEMBER chỉ gia hạn phiếu của mình.
- Thay đổi: `due_on` + 7 ngày, `renewal_count` + 1, thêm loan_renewals. Gọi lại sẽ gia hạn tiếp nếu còn lượt; hai lệnh đồng thời thì một lệnh nhận 409.

### Khóa, mở, đóng thẻ
- Khóa: ACTIVE. Mở: SUSPENDED. Đóng: ACTIVE hoặc SUSPENDED, không mở lại được. Sai trạng thái: 409. Thẻ bị đóng vẫn trả sách bình thường.

### Đổi tình trạng bản sao
- Hỏng: từ AVAILABLE. Đã sửa: từ DAMAGED. Mất: từ AVAILABLE hoặc DAMAGED. Bản sao ON_LOAN phải trả trước.

### Đặt đơn giá phạt
- `validFrom` từ ngày mai trở đi. Chính sách đang chạy được kết thúc đúng ngày đó. Khoản phạt đã tính không đổi.

## Lỗi nghiệp vụ của các endpoint thay đổi dữ liệu

Lỗi 400, 401, 403 chung nằm trong từng file OpenAPI.

| API | errorCode | Status | Khi nào |
|---|---|---|---|
| API-003 | BOOK_ISBN_EXISTS | 409 | ISBN đã có |
| API-003 | BOOK_REFERENCE_INVALID | 422 | Tác giả hoặc thể loại không tồn tại, hoặc thể loại đã ngừng dùng |
| API-004 | BOOK_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-004 | BOOK_ISBN_EXISTS | 409 | ISBN đã có |
| API-004 | VERSION_CONFLICT | 409 | version gửi lên đã cũ |
| API-004 | BOOK_REFERENCE_INVALID | 422 | Tác giả hoặc thể loại không tồn tại, hoặc thể loại đã ngừng dùng |
| API-005 | BOOK_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-005 | BOOK_ALREADY_INACTIVE | 409 | Đã ngừng |
| API-006 | BOOK_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-006 | BOOK_ALREADY_ACTIVE | 409 | Đang dùng |
| API-010 | AUTHOR_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-010 | VERSION_CONFLICT | 409 | version gửi lên đã cũ |
| API-011 | AUTHOR_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-011 | AUTHOR_IN_USE | 409 | Tác giả còn sách |
| API-014 | CATEGORY_CODE_EXISTS | 409 | Mã đã có |
| API-015 | CATEGORY_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-015 | VERSION_CONFLICT | 409 | version gửi lên đã cũ |
| API-019 | MEMBER_CARD_NUMBER_EXISTS | 409 | Số thẻ đã có |
| API-019 | MEMBER_EMAIL_EXISTS | 409 | Email đã có |
| API-019 | MEMBER_USER_EXISTS | 409 | Tài khoản đã gắn với độc giả khác |
| API-020 | MEMBER_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-020 | MEMBER_EMAIL_EXISTS | 409 | Email đã có |
| API-020 | VERSION_CONFLICT | 409 | version gửi lên đã cũ |
| API-020 | MEMBER_CARD_CLOSED | 409 | Thẻ đã đóng |
| API-021 | MEMBER_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-021 | MEMBER_CARD_STATUS_CONFLICT | 409 | Trạng thái thẻ không cho phép |
| API-022 | MEMBER_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-022 | MEMBER_CARD_STATUS_CONFLICT | 409 | Trạng thái thẻ không cho phép |
| API-023 | MEMBER_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-023 | MEMBER_CARD_STATUS_CONFLICT | 409 | Trạng thái thẻ không cho phép |
| API-027 | BOOK_COPY_BARCODE_EXISTS | 409 | Mã vạch đã có |
| API-027 | BOOK_COPY_BOOK_INVALID | 422 | Đầu sách không tồn tại |
| API-027 | DEPENDENCY_UNAVAILABLE | 503 | Service phụ thuộc không phản hồi |
| API-028 | BOOK_COPY_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-028 | BOOK_COPY_STATUS_CONFLICT | 409 | Trạng thái bản sao không cho phép |
| API-029 | BOOK_COPY_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-029 | BOOK_COPY_STATUS_CONFLICT | 409 | Trạng thái bản sao không cho phép |
| API-030 | BOOK_COPY_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-030 | BOOK_COPY_STATUS_CONFLICT | 409 | Trạng thái bản sao không cho phép |
| API-031 | COPY_RESERVATION_RELEASED | 409 | Phiếu này đã được nhả |
| API-031 | NO_COPY_AVAILABLE | 422 | Hết bản sao |
| API-032 | IDEMPOTENCY_KEY_REUSED | 409 | Cùng key, khác nội dung |
| API-032 | LOAN_MEMBER_NOT_FOUND | 422 | Không có độc giả |
| API-032 | MEMBER_CARD_NOT_USABLE | 422 | Thẻ bị khóa, đóng hoặc hết hạn |
| API-032 | LOAN_BOOK_NOT_AVAILABLE | 422 | Đầu sách không tồn tại hoặc đã ngừng |
| API-032 | LOAN_LIMIT_EXCEEDED | 422 | Đã đạt số phiếu tối đa |
| API-032 | NO_COPY_AVAILABLE | 422 | Hết bản sao, phiếu chuyển REJECTED |
| API-032 | DEPENDENCY_UNAVAILABLE | 503 | Service phụ thuộc không phản hồi |
| API-035 | LOAN_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-035 | LOAN_STATUS_CONFLICT | 409 | Phiếu không ở trạng thái BORROWED |
| API-036 | LOAN_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |
| API-036 | LOAN_STATUS_CONFLICT | 409 | Phiếu không ở trạng thái BORROWED |
| API-036 | MEMBER_CARD_NOT_USABLE | 422 | Thẻ bị khóa, đóng hoặc hết hạn |
| API-036 | LOAN_RENEWAL_LIMIT_EXCEEDED | 422 | Đã gia hạn đủ số lần |
| API-036 | LOAN_OVERDUE | 422 | Phiếu đã quá hạn |
| API-036 | DEPENDENCY_UNAVAILABLE | 503 | Service phụ thuộc không phản hồi |
| API-041 | FINE_POLICY_PERIOD_CONFLICT | 409 | Đã có chính sách bắt đầu từ ngày này trở đi |
| API-041 | FINE_POLICY_START_IN_PAST | 422 | validFrom trước ngày mai |
| API-043 | NOTIFICATION_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu |

## Sự kiện Kafka

| Topic | Khi nào | Nơi nhận |
|---|---|---|
| circulation.loan.returned.v1 | Trả sách | inventory-service, fine-service |
| circulation.loan.due-soon.v1 | Job hằng ngày, còn tối đa 2 ngày tới hạn | notification-service |
| circulation.loan.overdue.v1 | Job hằng ngày, đã quá hạn | notification-service |

Mỗi sự kiện có `messageId`, `occurredAt`, `schemaVersion`, `traceId`, `loanId`, `memberId`, `memberUserId`, `bookTitle`, `dueOn`; sự kiện trả sách có thêm `returnedAt`.
