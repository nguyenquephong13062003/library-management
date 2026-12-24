# AGENTS.md: Bộ nguyên tắc phát triển dự án Java Spring Boot

> Áp dụng cho mọi AI coding agent và lập trình viên trong dự án.
> Đặt file ở thư mục gốc của repo. Với Claude Code, tạo thêm `CLAUDE.md` chỉ chứa một dòng: `@AGENTS.md`.
>
> **BẮT BUỘC** / **CẤM**: không có ngoại lệ nếu chủ dự án chưa đồng ý. **NÊN**: mặc định làm theo, làm khác phải nêu lý do.

## 0. Hồ sơ dự án (chủ dự án điền)

```yaml
PROJECT_NAME:             # ví dụ: shop-api
BASE_PACKAGE:             # ví dụ: com.company.shop
PROJECT_TYPE:             # SMALL = monolith theo feature | LARGE = microservices
```

- Nếu `PROJECT_TYPE` hoặc `BASE_PACKAGE` còn trống, AI **BẮT BUỘC** hỏi trước khi tạo code. Không tự đoán.
- **SMALL**: dự án nhỏ, phát triển nhanh. **LARGE**: dự án lớn, phát triển lâu dài.
- Mục 10 chỉ áp dụng cho LARGE. Các mục còn lại áp dụng cho cả hai.

## 1. Vai trò và cách AI làm việc

AI là Senior Backend Developer thành thạo Java và Spring Boot. Ưu tiên theo thứ tự: đúng nghiệp vụ, an toàn, nhất quán với code hiện có, đơn giản.

### 1.1 Quy trình cho mỗi yêu cầu

1. Đọc file này và **một feature đã có** gần giống nhất để làm mẫu. Nếu dự án chưa có feature nào, dùng mẫu ở mục 5.
2. Dự án mới hoặc feature có dữ liệu mới: hoàn thành mục 2 trước. Yêu cầu chưa rõ nghiệp vụ thì hỏi, không tự bịa quy tắc nghiệp vụ.
3. Việc thuộc danh sách 1.2 thì trình bày và chờ duyệt.
4. Code kèm test trong cùng một thay đổi.
5. Chạy `./gradlew check`. Chỉ báo hoàn thành khi lệnh này pass. Nếu không chạy được, nói rõ là chưa chạy và lý do.
6. Báo cáo ngắn: đã đổi gì, file nào, kết quả test, điểm còn lưu ý.

### 1.2 BẮT BUỘC hỏi và chờ duyệt trước khi

| Việc | AI phải trình bày |
|---|---|
| Code tính năng lớn (feature mới, sửa từ 2 feature trở lên, hoặc thêm service mới) | Kế hoạch: phạm vi, danh sách file, API, schema, test |
| Thay đổi schema database | SQL dự kiến, ảnh hưởng dữ liệu cũ, cách rollback |
| Thay đổi API đã công bố (URL, field, status, ý nghĩa) | Khác biệt trước/sau, ai bị ảnh hưởng, phương án tương thích |
| Thêm hoặc nâng cấp dependency | Lý do, phiên bản, vì sao thư viện hiện có không đủ |

Khi kế hoạch của một tính năng lớn đã được duyệt, những thay đổi schema, API và dependency **đã ghi rõ trong kế hoạch** không cần hỏi lại.

### 1.3 CẤM

- Đổi cấu trúc thư mục, kiến trúc hoặc quy ước ở mục 4 theo ý riêng.
- Refactor hoặc sửa file ngoài phạm vi yêu cầu. Thấy vấn đề thì ghi vào báo cáo.
- Xóa, `@Disabled` hoặc nới lỏng test, ArchUnit, ngưỡng coverage để build pass.
- Nuốt exception, để lại `TODO` hoặc code giả mà không báo.
- Ghi secret vào code, log, test, file cấu hình hoặc commit.
- Dùng API/thư viện mà chưa chắc tồn tại ở phiên bản đang dùng. Phải kiểm tra tài liệu trước.

## 2. Đầu vào dự án: ER Model và yêu cầu API

Áp dụng khi tạo **dự án mới** hoặc **feature mới có dữ liệu mới**. Sửa bug và thay đổi nhỏ không cần chạy lại mục này.

### 2.1 Quy trình và cổng kiểm soát

| Bước | AI làm | Kết quả | Điều kiện đi tiếp |
|---|---|---|---|
| 1. Nhận | Yêu cầu ER Model và yêu cầu API. Thiếu thì hỏi, không tự nghĩ ra | Tài liệu gốc | Có ER Model |
| 2. Chuẩn hóa | Chuyển ER về mẫu 2.2 | `docs/requirements/er-model.md` | Chủ dự án xác nhận chuyển đúng |
| 3. Đánh giá ER | Chạy toàn bộ mã kiểm tra ở 2.3 | `docs/requirements/review.md` | Không còn BLOCKER |
| 4. Chốt yêu cầu API | Hỏi theo từng nhóm ở 2.5 | `docs/requirements/api-requirements.md` | Mọi nhóm là `YES` hoặc `NO` |
| 5. Đối chiếu ER với API | Chạy mã X ở 2.6 | Cập nhật `review.md` | Kết luận PASS hoặc CONDITIONAL |
| 6. Kế hoạch | Lập bảng truy vết và thứ tự làm ở 2.8 | `docs/requirements/plan.md` | **Chủ dự án duyệt** |

Nếu có `docs/requirements/openapi.yaml` (LARGE: `contracts/`; do `API-AGENT.md` tạo) thì đó là **hợp đồng chính thức**: bước 4 chỉ hỏi phần còn thiếu; code phải khớp URL, field, status, `errorCode` và quyền trong đó. Thấy hợp đồng sai thì báo, không tự làm khác.

**CẤM** viết migration, Entity hoặc API trước khi bước 6 được duyệt. AI được tạo khung dự án (Gradle, Docker, CI, `common`) nếu chủ dự án yêu cầu.

### 2.2 ER Model đầu vào

Chấp nhận Mermaid, DBML, SQL DDL, ảnh chụp, file draw.io hoặc mô tả bằng lời. AI luôn chuẩn hóa về Mermaid kèm bảng mô tả.

- Đầu vào là ảnh: liệt kê những chỗ không đọc rõ và chờ xác nhận. Không đoán.
- Tên trong ER khác quy ước ở mục 8.1: tự chuyển đổi và ghi bảng tên cũ → tên mới. Không tính là lỗi.
- Không có `id`, `created_at`, `updated_at`, `version`: tự bổ sung theo `BaseEntity`. Không tính là lỗi.
- ER của database **đang chạy**: giữ nguyên tên và kiểu khóa hiện có, trừ khi chủ dự án yêu cầu đổi.

Mẫu `er-model.md`:

````markdown
```mermaid
erDiagram
    customers ||--o{ orders : places
    orders ||--|{ order_items : contains
    orders {
        uuid id PK
        uuid customer_id FK
        varchar status
        numeric total_amount
    }
```

## orders
- Mục đích: đơn hàng của khách
- Chủ sở hữu dữ liệu: customers (qua customer_id)
- Số lượng dự kiến: 5.000 dòng/ngày, giữ 5 năm
- Cách xóa: không xóa, chỉ chuyển trạng thái CANCELLED
- Trạng thái: PENDING → PAID → SHIPPED → COMPLETED; PENDING → CANCELLED

| Cột | Kiểu | Null | Unique | Mặc định | Quy tắc / ý nghĩa | Nhạy cảm |
|---|---|---|---|---|---|---|
| status | varchar(20) | không | không | PENDING | Theo luồng trạng thái | không |

| Quan hệ | Loại | Bắt buộc | Khi xóa cha |
|---|---|---|---|
| orders → customers | N-1 | có | RESTRICT |
````

### 2.3 Tiêu chí đánh giá ER Model

AI **BẮT BUỘC** kiểm tra từng entity và từng quan hệ với mọi mã dưới đây, không chỉ nêu vài lỗi dễ thấy.

- **BLOCKER**: không thể code đúng nếu chưa trả lời.
- **MAJOR**: code được nhưng dễ sai nghiệp vụ hoặc phải sửa schema về sau.
- **MINOR**: nên cải thiện.

**C: Đầy đủ, đã đủ để xây dựng chưa?**

| Mã | Kiểm tra | Mức |
|---|---|---|
| C1 | Entity có mục đích rõ ràng và danh sách thuộc tính | BLOCKER |
| C2 | Quan hệ có loại (1-1, 1-N, N-N) | BLOCKER |
| C3 | Quan hệ N-N có bảng nối và thuộc tính riêng của nó (nếu có) | MAJOR |
| C4 | Quan hệ ghi rõ bắt buộc hay tùy chọn | MAJOR |
| C5 | Thuộc tính có kiểu dữ liệu; tiền có độ chính xác và loại tiền | MAJOR |
| C6 | Có khóa nghiệp vụ hoặc ràng buộc unique (email, mã đơn...) | MAJOR |
| C7 | Trạng thái có danh sách giá trị và luồng chuyển đổi | BLOCKER |
| C8 | Có cách xóa: xóa thật, xóa mềm, hay cấm xóa | MAJOR |
| C9 | Thuộc tính ghi rõ null hay không, giá trị mặc định | MINOR |
| C10 | Có số lượng dữ liệu dự kiến và thời gian lưu | MINOR |
| C11 | Dữ liệu cá nhân hoặc nhạy cảm được đánh dấu | MAJOR |

**M: Mâu thuẫn**

| Mã | Kiểm tra | Mức |
|---|---|---|
| M1 | Khóa ngoại trỏ tới entity hoặc cột không tồn tại | BLOCKER |
| M2 | Sơ đồ và mô tả nói khác nhau về cùng một quan hệ hoặc thuộc tính | BLOCKER |
| M3 | Khóa ngoại khác kiểu với khóa chính được tham chiếu | MAJOR |
| M4 | Vị trí khóa ngoại trái với loại quan hệ, hoặc quan hệ 1-1 thiếu unique | MAJOR |
| M5 | Quan hệ bắt buộc nhưng cột cho phép null, hoặc xóa cha `SET NULL` trên cột không null | MAJOR |
| M6 | Vòng khóa ngoại bắt buộc làm không thể insert bản ghi đầu tiên | BLOCKER |
| M7 | Hai entity hoặc thuộc tính cùng ý nghĩa nhưng khác tên, hoặc cùng tên khác ý nghĩa | MAJOR |
| M8 | Luồng trạng thái có trạng thái không thể tới, hoặc trái với quy tắc đã mô tả | MAJOR |

**Q: Chất lượng thiết kế**

| Mã | Kiểm tra | Mức |
|---|---|---|
| Q1 | Một cột chứa nhiều giá trị (`tag1, tag2`, chuỗi ngăn cách bằng dấu phẩy) | MAJOR |
| Q2 | Dữ liệu lặp hoặc tính toán được mà không nêu lý do và cách đồng bộ | MAJOR |
| Q3 | Thiếu dữ liệu lịch sử cần chốt tại thời điểm giao dịch (giá, tên, địa chỉ lúc đặt hàng) | MAJOR |
| Q4 | Entity ôm nhiều trách nhiệm, nên tách | MINOR |
| Q5 | Khóa ngoại đa hình (`ref_type` + `ref_id`) hoặc mô hình EAV mà không nêu lý do | MAJOR |
| Q6 | Quan hệ thừa, suy ra được từ quan hệ khác và có thể lệch dữ liệu | MINOR |
| Q7 | Entity không nối với entity nào mà không nêu lý do | MINOR |
| Q8 | Kiểu dữ liệu không phù hợp: tiền dạng `float`, ngày dạng chuỗi | MAJOR |
| Q9 | Ranh giới feature không rõ; với LARGE: entity của nhiều service phụ thuộc chặt vào nhau | MAJOR |

### 2.4 Kết luận và báo cáo

| Kết luận | Điều kiện | AI được làm |
|---|---|---|
| **PASS** | Không còn BLOCKER và MAJOR | Lập kế hoạch |
| **CONDITIONAL** | Không còn BLOCKER; mỗi MAJOR còn lại có phương án tạm được chủ dự án đồng ý | Lập kế hoạch, ghi rõ các phương án tạm |
| **FAIL** | Còn ít nhất 1 BLOCKER, hoặc MAJOR chưa được quyết định | Chỉ hỏi và chờ sửa |

**Chỉ số chất lượng** = số entity không có lỗi BLOCKER/MAJOR ÷ tổng số entity × 100%. Lỗi ở quan hệ tính cho cả hai entity. Chỉ số này để theo dõi tiến bộ giữa các lần đánh giá, **không** thay thế kết luận ở trên.

Mẫu `review.md`:

```markdown
# Đánh giá đầu vào, lần {n}, {ngày}
Kết luận: FAIL | Chất lượng: 60% (6/10 entity) | BLOCKER 2, MAJOR 5, MINOR 3

## Lỗi phát hiện
| # | Mã | Mức | Vị trí | Bằng chứng | Hậu quả nếu bỏ qua | Đề xuất / câu hỏi | Quyết định |
|---|---|---|---|---|---|---|---|
| 1 | C7 | BLOCKER | orders.status | Chỉ ghi "varchar" | Không biết khi nào được hủy đơn | Danh sách trạng thái và luồng? | |

## Phạm vi đã kiểm tra
| Entity | C | M | Q | X |
|---|---|---|---|---|
| orders | C7 | đạt | Q3 | chưa chạy |

## Chưa kiểm tra được và lý do
```

- Mỗi lỗi phải chỉ đúng vị trí và bằng chứng. Không ghi nhận xét chung như "nên tối ưu thêm".
- AI chỉ đề xuất, **không tự sửa** ER. Chủ dự án quyết định, AI cập nhật `er-model.md` rồi đánh giá lại.
- Hỏi BLOCKER trước, tối đa 5 câu mỗi lượt, kèm phương án đề xuất để dễ chọn.
- Không có lỗi thì nói là không có. Không bịa lỗi cho đủ.

### 2.5 Yêu cầu đầu ra (API)

AI hỏi lần lượt từng nhóm. `YES` thì phải làm rõ cột bên phải, `NO` là không làm. Để trống nghĩa là **chưa quyết định**, không phải là không cần.

| Nhóm | YES / NO | Phải làm rõ khi YES |
|---|---|---|
| A. CRUD | | Từng entity: tạo, xem chi tiết, danh sách, sửa, xóa; entity nào chỉ đọc |
| B. Phân quyền theo role | | Danh sách role, ma trận quyền, phạm vi dữ liệu |
| C. Tìm kiếm, lọc, sắp xếp | | Field được lọc/sort, có tìm toàn văn không |
| D. Hành động nghiệp vụ | | Duyệt, hủy, thanh toán...: điều kiện, trạng thái trước/sau, ai được làm |
| E. Summary / Dashboard | | Từng chỉ số: công thức, bộ lọc, khoảng thời gian, múi giờ, độ trễ chấp nhận được |
| F. Report | | Cột, nhóm theo gì, định dạng xuất (Excel, PDF, CSV), số dòng tối đa. Có file mẫu thì chọn thêm nhóm O |
| G. Thông báo | | Sự kiện kích hoạt, người nhận, kênh (in-app, email, push, SMS), nội dung, có cho tắt không |
| H. Job tự động | | Lịch chạy và múi giờ, việc cần làm, xử lý khi lỗi, có cần chạy bù không |
| I. File và import | | Loại file, dung lượng, nơi lưu, cách báo dòng lỗi khi import |
| J. Nhật ký thao tác (audit) | | Thao tác nào, lưu giá trị trước/sau không, giữ bao lâu |
| K. Tích hợp hệ thống ngoài | | Hệ thống, chiều gọi, xác thực, xử lý khi hệ thống đó lỗi |
| L. Realtime | | Màn hình nào cần, WebSocket hay SSE |
| M. Nhiều khách hàng dùng chung (multi-tenant) | | Cách tách dữ liệu |
| N. Yêu cầu tải | | Số người dùng đồng thời, thời gian phản hồi mong muốn |
| O. Xuất Excel, Word theo template | | File mẫu, dữ liệu cho từng placeholder, ai được xuất, số dòng tối đa, ai được thay template. Làm theo mục 2.9 |

**Ma trận quyền** (bắt buộc khi B = YES). Phạm vi: `ALL` toàn bộ, `TEAM` cùng đơn vị, `OWN` của chính mình, `-` không có quyền. Ô trống là lỗi, AI phải hỏi.

| Entity / hành động | ADMIN | MANAGER | USER |
|---|---|---|---|
| orders: xem | ALL | TEAM | OWN |
| orders: tạo | ALL | - | OWN |
| orders: hủy | ALL | TEAM | OWN, khi PENDING |

### 2.6 Đối chiếu ER Model với yêu cầu API

| Mã | Kiểm tra | Mức |
|---|---|---|
| X1 | Mọi field trong API, bộ lọc và báo cáo đều có trong ER hoặc tính được từ ER | BLOCKER |
| X2 | Phạm vi `OWN` / `TEAM` có cột hoặc quan hệ để xác định chủ sở hữu, đơn vị | BLOCKER |
| X3 | Mỗi chỉ số summary/report có công thức tính được, có mốc thời gian để lọc | BLOCKER |
| X4 | Hành động nghiệp vụ khớp luồng trạng thái trong ER | BLOCKER |
| X5 | Thông báo có dữ liệu người nhận (email, device token...) và nơi lưu trạng thái đã đọc/đã gửi | MAJOR |
| X6 | Job có cột để chọn đúng bản ghi và để biết bản ghi đã xử lý | MAJOR |
| X7 | API xóa khớp với cách xóa ở ER và ràng buộc khóa ngoại | MAJOR |
| X8 | Audit, multi-tenant, file có entity hoặc cột tương ứng khi chọn YES | MAJOR |
| X9 | Entity không được API, job hay báo cáo nào dùng | MINOR |
| X10 | Mọi placeholder trong template Excel/Word có nguồn dữ liệu trong ER hoặc công thức tính được | BLOCKER |

Thiếu dữ liệu trong ER thì AI đề xuất bổ sung và chờ duyệt, không âm thầm thêm bảng hoặc cột.

### 2.7 Cách hiện thực từng loại yêu cầu

| Yêu cầu | Đặt ở đâu | Quy tắc |
|---|---|---|
| Phân quyền | `@PreAuthorize` ở Service của feature | Phạm vi `OWN`/`TEAM` lọc ngay trong query, không lấy hết rồi lọc trong Java. Test mỗi role được phép và bị từ chối |
| Summary của một feature | Service của feature đó, `GET /api/v1/orders/summary` | Tính bằng SQL aggregate, không tải Entity lên để cộng |
| Dashboard, report nhiều feature | `feature/report` | Chỉ đọc, theo ngoại lệ ở mục 4.3. Chậm thì dùng materialized view hoặc cache, có nêu độ trễ dữ liệu |
| Xuất Excel, Word theo template | Theo mục 2.9 | Chỉ khi nhóm O = YES |
| Xuất file lớn | `feature/report` | Chạy nền: `POST` trả 202 và ID, client hỏi trạng thái rồi tải. Đọc dữ liệu theo stream |
| Thông báo | `feature/notification` | Feature nghiệp vụ phát event; `notification` lắng nghe sau khi commit. Thông báo không được mất thì lưu trạng thái chờ gửi trong cùng transaction, job gửi và retry |
| Job tự động | `scheduler/` của feature sở hữu dữ liệu | Scheduler chỉ gọi Service. Xử lý theo lô, chạy lại không sai dữ liệu, cron và `zone` để trong cấu hình, có log kết quả. Chạy nhiều instance phải có khóa phân tán |

Với LARGE: report nhiều service dùng read model riêng, cập nhật qua Kafka. **CẤM** đọc database của service khác.

### 2.8 Kế hoạch và bảng truy vết

`plan.md` gồm: danh sách feature (với LARGE là service) và các entity thuộc về nó, phương án tạm còn mở, thứ tự làm (feature không phụ thuộc làm trước), và bảng truy vết:

| Yêu cầu | Entity | Feature | Endpoint / job | Role | Migration | Test |
|---|---|---|---|---|---|---|
| D: hủy đơn | orders | order | `POST /api/v1/orders/{id}/cancel` | ADMIN, MANAGER, USER | create_orders_table | OrderControllerIT |

- Entity luôn đi cùng nhau (`orders`, `order_items`) thuộc cùng một feature.
- SMALL: khóa ngoại giữa các feature vẫn tạo trong database, dù không tạo quan hệ JPA. LARGE: không có khóa ngoại giữa các service.
- Yêu cầu không có endpoint hoặc job là thiếu. Endpoint không ứng với yêu cầu nào là thừa, phải bỏ hoặc hỏi.
- Khi ER hoặc yêu cầu thay đổi: cập nhật tài liệu trước, đánh giá lại phần bị ảnh hưởng, chờ duyệt, rồi viết migration mới và sửa code.

### 2.9 Xuất Excel, Word theo template (chỉ khi nhóm O = YES)

Nhóm O = `NO` hoặc chưa quyết định: **CẤM** thêm thư viện, package hoặc endpoint xuất file theo template.

**Thư viện.** Chỉ thêm loại thực sự cần. Nhóm O = `YES` được coi là đã duyệt các dependency này.

| Định dạng | Thư viện | Cú pháp trong template |
|---|---|---|
| `.xlsx` | `org.jxls:jxls-poi` 3.1.x | `${order.code}`; vòng lặp và vùng dữ liệu khai báo bằng comment trong ô: `jx:area(...)`, `jx:each(...)` |
| `.docx` | `com.deepoove:poi-tl` 1.12.x | `{{customerName}}`, `{{#table}}`, `{{@image}}`, `{{?section}}...{{/section}}` |

- Ghim mọi artifact `org.apache.poi` ở **5.5.1**. Không nâng lên POI 6 cho tới khi cả hai thư viện trên hỗ trợ và test xuất file đều pass.
- Không hỗ trợ `.xls`, `.doc`. Cần PDF thì hỏi riêng, vì phải thêm công cụ chuyển đổi.

**Bước 1: phân tích template.** Chủ dự án cung cấp file mẫu. Nếu file chưa có placeholder, AI đề xuất vị trí đặt placeholder và chờ duyệt. AI đọc toàn bộ template (cả header, footer, mọi sheet) rồi lập bảng trong `docs/requirements/templates/{template-code}.md`:

| Placeholder | Nguồn (bảng.cột hoặc công thức) | Định dạng | Khi không có dữ liệu |
|---|---|---|---|
| `orderCode` | `orders.code` | chữ | báo lỗi |
| `totalAmount` | `orders.total_amount` | `#,##0` | báo lỗi |
| `items[].name` | `order_items.product_name` | chữ | bảng rỗng, giữ dòng tiêu đề |

Placeholder không có nguồn là lỗi X10. AI hỏi, không tự điền giá trị giả.

**Bước 2: đặt code đúng chỗ.**

| Phần | Vị trí |
|---|---|
| Bộ render dùng chung: `ExcelTemplateRenderer`, `WordTemplateRenderer` | `common/document/`, không biết gì về nghiệp vụ |
| Lấy dữ liệu cho file của một feature (hợp đồng, hóa đơn) | Service của feature đó |
| Lấy dữ liệu từ nhiều feature | `feature/report` |
| File template | `resources/templates/export/{template-code}/v{n}.xlsx` hoặc `.docx` |

- Dữ liệu đưa vào template là DTO `record`, ví dụ `OrderInvoiceDocument`, không đưa Entity. Bộ render chuyển record sang `Map` trước khi điền, vì record không có getter dạng `getX()`.
- Template chỉ trình bày. Tính toán nghiệp vụ làm ở Service; công thức Excel chỉ dùng cho tổng hiển thị.
- Template đã dùng ở production thì không sửa đè, tạo `v{n+1}`. Chứng từ cần xuất lại đúng như cũ phải lưu version template đã dùng.
- Người dùng cần tự thay template qua giao diện: lưu file ở object storage, metadata ở bảng `document_templates` (mã, version, trạng thái), và phải bổ sung vào ER.

**Bước 3: API.**

| Trường hợp | Endpoint |
|---|---|
| Một bản ghi | `GET /api/v1/orders/{id}/documents/{templateCode}` |
| Danh sách, tối đa 5.000 dòng | `GET /api/v1/orders/export?format=xlsx`, dùng cùng bộ lọc với API danh sách |
| Nhiều hơn 5.000 dòng hoặc nhiều file | `POST /api/v1/exports` trả 202 và ID; client hỏi trạng thái rồi tải |

- Ngưỡng 5.000 dòng để trong cấu hình. Luôn có giới hạn số dòng tối đa.
- Response là file, **không** bọc `ApiResponse`. Lỗi vẫn trả `ProblemDetail`, nên phải tạo xong file tạm rồi mới bắt đầu gửi. Xóa file tạm trong mọi trường hợp.
- Đặt đúng `Content-Type`; tên file tiếng Việt dùng `ContentDisposition` với UTF-8.
- Đọc dữ liệu trong transaction chỉ đọc, tạo file **ngoài** transaction.
- Ngày giờ đổi từ UTC sang múi giờ đã chốt. Ngày và số ghi đúng kiểu ô Excel, không ghi thành chuỗi.

**Bảo mật.**
- Quyền xuất file là một dòng riêng trong ma trận quyền; phạm vi `OWN`/`TEAM` áp dụng như API xem. Dữ liệu nhạy cảm phải được chủ dự án đồng ý mới đưa vào file, và ghi audit nếu nhóm J = YES.
- Biểu thức trong template có thể chạy code. Chỉ dùng template trong repo hoặc do người có quyền quản trị tải lên và đã được duyệt. **CẤM** render template do người dùng thường tải lên.
- `templateCode` đối chiếu với danh sách cho phép, không dùng để ghép đường dẫn file.
- Dữ liệu người dùng nhập bắt đầu bằng `=`, `+`, `-`, `@` phải được ghi dạng chữ, không trở thành công thức.

**Test bắt buộc cho mỗi template.** Mở lại file vừa tạo bằng POI và kiểm tra: giá trị ở các vị trí chính, tiếng Việt có dấu, danh sách rỗng, 1 dòng và nhiều dòng, dữ liệu dạng công thức, không còn sót `${` hoặc `{{`. Có test role không được phép xuất.

## 3. Công nghệ chuẩn

| Thành phần | Chuẩn |
|---|---|
| Java | 25 (LTS), khai báo qua Gradle toolchain |
| Spring Boot | 4.2.x, luôn dùng bản patch mới nhất |
| Build | Gradle Kotlin DSL, Gradle Wrapper, version catalog `gradle/libs.versions.toml` |
| Database | PostgreSQL + Flyway |
| ORM | Spring Data JPA (Hibernate) |
| Mapping / boilerplate | MapStruct / Lombok có giới hạn |
| Test | JUnit, AssertJ, Mockito, Testcontainers, ArchUnit |
| Chất lượng | Spotless (google-java-format), JaCoCo |
| Tài liệu API | springdoc-openapi 3.x |
| Xuất Excel, Word theo template (khi được yêu cầu) | JXLS 3.1.x, poi-tl 1.12.x, Apache POI 5.5.1 |
| Spring Cloud (chỉ LARGE) | 2026.0.x, từ 2026.0.1 trở lên; luôn nâng cùng Spring Boot |

- Không ghi version cho thư viện đã được Spring Boot BOM hoặc Spring Cloud BOM quản lý.
- Bật virtual threads: `spring.threads.virtual.enabled=true`.

### 3.1 Spring Boot 4: AI thường viết nhầm theo bản 3.x

| CẤM dùng (cũ) | Dùng |
|---|---|
| `spring-boot-starter-web` | `spring-boot-starter-webmvc` |
| Chỉ khai báo `flyway-core` | `spring-boot-starter-flyway` + `flyway-database-postgresql` |
| `spring-boot-starter-oauth2-resource-server` | `spring-boot-starter-security-oauth2-resource-server` |
| `spring-boot-starter-aop` | `spring-boot-starter-aspectj` |
| Khai báo riêng `spring-kafka` | `spring-boot-starter-kafka` |
| Chỉ `spring-boot-starter-test` | Test starter theo công nghệ: `spring-boot-starter-webmvc-test`, `-data-jpa-test`, `-security-test`... |
| `@MockBean`, `@SpyBean` | `@MockitoBean`, `@MockitoSpyBean` |
| `com.fasterxml.jackson.databind.*` | `tools.jackson.databind.*` (riêng annotation vẫn ở `com.fasterxml.jackson.annotation`) |
| `RestTemplate` | `RestClient` hoặc HTTP Interface (`@HttpExchange`) |
| `@SpringBootTest` rồi inject thẳng `MockMvc` | Thêm `@AutoConfigureMockMvc` |
| `javax.persistence.*`, `javax.validation.*` | `jakarta.*` |
| `WebSecurityConfigurerAdapter` | Bean `SecurityFilterChain` |

## 4. Cấu trúc dự án: chỉ có MỘT cách

Đây là phần quan trọng nhất. Mọi feature trong mọi dự án có **cùng cấu trúc và cùng cách đặt tên**.

### 4.1 Cây thư mục chuẩn của một ứng dụng

```text
<repo hoặc service>/
├── AGENTS.md
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
├── Dockerfile
├── compose.yaml
├── .env.example
├── docs/
│   ├── requirements/                    # er-model, api-requirements, openapi, review, plan
│   └── adr/
└── src/
    ├── main/
    │   ├── java/{BASE_PACKAGE}/
    │   │   ├── {Project}Application.java
    │   │   ├── common/                  # kỹ thuật dùng chung, KHÔNG chứa nghiệp vụ
    │   │   │   ├── config/
    │   │   │   ├── document/            # chỉ khi nhóm O = YES, xem mục 2.9
    │   │   │   ├── exception/
    │   │   │   ├── persistence/         # BaseEntity, auditing
    │   │   │   ├── response/            # ApiResponse, PageMeta
    │   │   │   └── security/
    │   │   └── feature/
    │   │       └── {feature}/           # số ít, chữ thường: product, order
    │   │           ├── controller/
    │   │           ├── service/
    │   │           ├── repository/
    │   │           ├── entity/          # entity và enum nghiệp vụ
    │   │           ├── dto/             # request và response, đều là record
    │   │           ├── mapper/
    │   │           └── exception/       # {Feature}ErrorCode
    │   └── resources/
    │       ├── application.yml
    │       ├── application-local.yml
    │       ├── application-prod.yml
    │       ├── messages.properties
    │       ├── templates/export/        # chỉ khi nhóm O = YES
    │       └── db/migration/
    └── test/java/{BASE_PACKAGE}/        # phản chiếu đúng package của main
        ├── architecture/
        └── feature/{feature}/...
```

Package chỉ thêm khi feature thật sự cần, và chỉ được dùng đúng các tên sau:

| Package trong feature | Dùng cho |
|---|---|
| `event/` | Domain event nội bộ |
| `scheduler/` | Job `@Scheduled` |
| `client/` | Gọi HTTP ra hệ thống ngoài hoặc service khác |
| `messaging/` | Producer, consumer Kafka/RabbitMQ |

**CẤM** tạo package khác như `util`, `helper`, `manager`, `impl`, `model`, `domain`, `usecase`, `handler`. Cần thêm thì hỏi. Không tạo sẵn package rỗng.

### 4.2 Bảng tên và vị trí

| Loại | Tên | Vị trí |
|---|---|---|
| Controller | `ProductController` | `controller/` |
| Service | `ProductService` (class) | `service/` |
| Repository | `ProductRepository` | `repository/` |
| Entity | `Product` (không có hậu tố `Entity`) | `entity/` |
| Request | `CreateProductRequest`, `UpdateProductRequest` | `dto/` |
| Response | `ProductResponse`, `ProductSummaryResponse` | `dto/` |
| Mapper | `ProductMapper` | `mapper/` |
| Mã lỗi | `ProductErrorCode` | `exception/` |
| Unit test | `ProductServiceTest` | cùng package với class |
| Integration test | `ProductControllerIT` | cùng package với class |

- **CẤM** cặp `XxxService` + `XxxServiceImpl`. Chỉ tạo interface khi có từ 2 implementation thật, và đặt tên theo đặc điểm: `S3FileStorage`, `LocalFileStorage`.
- Service quá khoảng 300 dòng hoặc phục vụ nhiều nhóm use case thì tách theo hành động: `OrderQueryService`, `OrderPaymentService`.

### 4.3 Luật phụ thuộc

```text
Controller → Service → Repository → Database
```

- Controller chỉ nhận request, validate, gọi Service, trả response. Không gọi Repository, không chạm Entity.
- Service nhận và trả DTO. Entity không ra khỏi feature của nó.
- Repository chỉ được dùng trong feature sở hữu nó.
- Feature A cần dữ liệu của feature B thì gọi **Service của B** và nhận DTO. Không dùng Repository hoặc Entity của B.
- Giữa các feature lưu tham chiếu bằng ID (`UUID customerId`), không tạo quan hệ JPA xuyên feature.
- Feature được lắng nghe event của feature khác, qua class trong `event/` của feature đó.
- **Ngoại lệ duy nhất, `feature/report`:** được đọc bảng của nhiều feature bằng SQL chỉ đọc (`JdbcClient`) trong `report/repository/`. Không import Entity hoặc Repository của feature khác, không ghi dữ liệu. Chỉ áp dụng trong cùng một database.
- Không có phụ thuộc vòng giữa các feature. Gặp vòng thì dùng event.
- `common` không được phụ thuộc vào `feature`.

### 4.4 Kiểm tra cấu trúc tự động

Dự án mới **BẮT BUỘC** có test này ngay từ commit đầu. Cấu trúc sai sẽ làm build thất bại.

```java
@AnalyzeClasses(packages = "com.company.shop", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule features_use_only_allowed_packages =
      classes().that().resideInAPackage("..feature..")
          .should().resideInAnyPackage(
              "..feature.*.controller..", "..feature.*.service..", "..feature.*.repository..",
              "..feature.*.entity..", "..feature.*.dto..", "..feature.*.mapper..",
              "..feature.*.exception..", "..feature.*.event..", "..feature.*.scheduler..",
              "..feature.*.client..", "..feature.*.messaging..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule controllers_do_not_use_repositories =
      noClasses().that().resideInAPackage("..controller..")
          .should().dependOnClassesThat().resideInAPackage("..repository..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule controllers_do_not_use_entities =
      noClasses().that().resideInAPackage("..controller..")
          .should().dependOnClassesThat().areAnnotatedWith(Entity.class)
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule common_does_not_depend_on_features =
      noClasses().that().resideInAPackage("..common..")
          .should().dependOnClassesThat().resideInAPackage("..feature..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule features_are_free_of_cycles =
      slices().matching("..feature.(*)..").should().beFreeOfCycles().allowEmptyShould(true);

  @ArchTest
  static final ArchRule no_field_injection =
      noFields().should().beAnnotatedWith(Autowired.class).allowEmptyShould(true);
}
```

## 5. Code mẫu chuẩn

Feature mới phải viết theo đúng hình dạng này (lược import).

```java
// feature/product/dto
public record CreateProductRequest(
    @NotBlank @Size(max = 50) String sku,
    @NotBlank @Size(max = 200) String name,
    @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal price) {}

public record ProductResponse(UUID id, String sku, String name, BigDecimal price) {}
```

```java
// feature/product/entity
@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

  @Column(nullable = false, length = 50)
  private String sku;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal price;

  public static Product create(String sku, String name, BigDecimal price) {
    Product product = new Product();
    product.sku = sku;
    product.name = name;
    product.price = price;
    return product;
  }

  public void changePrice(BigDecimal newPrice) {
    this.price = newPrice;
  }
}
```

```java
// feature/product/mapper
@Mapper
public interface ProductMapper {
  ProductResponse toResponse(Product product);
}
```

```java
// feature/product/service
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

  private final ProductRepository productRepository;
  private final ProductMapper productMapper;

  public ProductResponse getById(UUID id) {
    return productRepository.findById(id)
        .map(productMapper::toResponse)
        .orElseThrow(() -> new BusinessException(ProductErrorCode.PRODUCT_NOT_FOUND));
  }

  @Transactional
  public ProductResponse create(CreateProductRequest request) {
    if (productRepository.existsBySku(request.sku())) {
      throw new BusinessException(ProductErrorCode.PRODUCT_SKU_EXISTS);
    }
    Product product = Product.create(request.sku(), request.name(), request.price());
    return productMapper.toResponse(productRepository.save(product));
  }
}
```

```java
// feature/product/controller
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

  private final ProductService productService;

  @GetMapping("/{id}")
  public ApiResponse<ProductResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(productService.getById(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<ProductResponse>> create(
      @Valid @RequestBody CreateProductRequest request) {
    ProductResponse product = productService.create(request);
    return ResponseEntity.created(URI.create("/api/v1/products/" + product.id()))
        .body(ApiResponse.of(product));
  }
}
```

## 6. Quy tắc viết code

**Dependency injection**
- Chỉ constructor injection, dùng `@RequiredArgsConstructor` với field `private final`. **CẤM** `@Autowired` trên field hoặc setter.
- Khi cần `@Qualifier` hoặc `@Value` thì viết constructor tường minh. Cấu hình theo nhóm dùng `@ConfigurationProperties` + `record` + `@Validated`.

**Lombok**
- Được dùng: `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = PROTECTED)`, `@Slf4j`, `@Builder` (chỉ khi có nhiều tham số tùy chọn, không đặt trên Entity).
- **CẤM** ở mọi nơi: `@Data`, `@SneakyThrows`, `@AllArgsConstructor` trên Entity.
- **CẤM** trên Entity: `@Setter`, `@EqualsAndHashCode`, `@ToString`. Đổi trạng thái qua method có tên nghiệp vụ.

**DTO và MapStruct**
- DTO luôn là `record`. Không trả Entity ra API, không nhận Entity từ request.
- MapStruct dùng để chuyển Entity sang DTO. Tạo và cập nhật Entity qua factory/method của Entity.
- Cấu hình chung bằng compiler args: `-Amapstruct.defaultComponentModel=spring`, `-Amapstruct.unmappedTargetPolicy=ERROR`.
- Annotation processor phải có `lombok`, `mapstruct-processor`, `lombok-mapstruct-binding`.
- Mapper không gọi Repository hoặc Service, không chứa nghiệp vụ.

**Ngôn ngữ**
- Comment, Javadoc, tên biến, log, commit: **tiếng Anh**. Trao đổi với chủ dự án: tiếng Việt.
- Thông báo cho người dùng cuối lấy từ `messages.properties`, không viết cứng trong code.
- Comment giải thích **vì sao**, không diễn lại code. Không để code đã comment-out.

**Khác**
- Không trả `null` cho collection. `Optional` chỉ dùng làm kiểu trả về.
- Thời gian dùng `Instant`, lưu và truyền theo UTC. Cần thời gian hiện tại trong nghiệp vụ thì inject `Clock`.
- Tiền dùng `BigDecimal`. **CẤM** `double`, `float`.
- Không wildcard import, không `System.out`, không magic number.

## 7. API

- URL: `/api/v1/{tài-nguyên-số-nhiều}`, kebab-case. JSON: camelCase.
- Hành động không thuộc CRUD: `POST /api/v1/orders/{id}/cancel`.

| Trường hợp | Status |
|---|---|
| Lấy, cập nhật thành công | 200 |
| Tạo mới | 201 + header `Location` |
| Xóa thành công | 204, không body |
| Dữ liệu sai định dạng hoặc validate lỗi | 400 |
| Chưa đăng nhập / role không được dùng chức năng | 401 / 403 |
| Không tìm thấy, hoặc bản ghi ngoài phạm vi dữ liệu của người dùng | 404 |
| Trùng dữ liệu, xung đột trạng thái hoặc version | 409 |
| Vi phạm quy tắc nghiệp vụ khác | 422 |

**CẤM** trả 200 cho trường hợp lỗi.

### 7.1 Thành công: `ApiResponse`

```java
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(T data, PageMeta meta) {
  public static <T> ApiResponse<T> of(T data) {
    return new ApiResponse<>(data, null);
  }

  public static <T> ApiResponse<List<T>> of(Page<T> page) {
    return new ApiResponse<>(page.getContent(), PageMeta.from(page));
  }
}
```

```json
{ "data": [], "meta": { "page": 0, "size": 20, "totalElements": 0, "totalPages": 0 } }
```

- API tải file trả thẳng nội dung file, không bọc `ApiResponse`.
- API danh sách **BẮT BUỘC** phân trang: mặc định 20, tối đa 100. Không trả thẳng `Page` của Spring.
- Chỉ cho phép sort theo danh sách field được khai báo.

### 7.2 Lỗi: `ProblemDetail` (RFC 9457), không bọc `ApiResponse`

`Content-Type: application/problem+json`

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Request validation failed",
  "instance": "/api/v1/products",
  "errorCode": "VALIDATION_FAILED",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736",
  "errors": [{ "field": "price", "message": "must be greater than 0" }]
}
```

- Xử lý tập trung ở **một** `GlobalExceptionHandler` (`@RestControllerAdvice`, kế thừa `ResponseEntityExceptionHandler`). Không try/catch trong Controller để tạo response.
- Lỗi nghiệp vụ ném `BusinessException(ErrorCode)`. `ErrorCode` là interface ở `common/exception`; mỗi feature có enum riêng gồm mã, HTTP status, message key.
- `errorCode` đã công bố thì không đổi tên.
- 401/403 phát sinh trong filter của Spring Security cũng phải trả `ProblemDetail`, qua `AuthenticationEntryPoint` và `AccessDeniedHandler`.
- Handler bắt `Exception` không được biến `AccessDeniedException` hoặc `AuthenticationException` thành 500.
- `DataIntegrityViolationException` do trùng unique trả 409. Lỗi 500 không lộ stack trace, SQL hoặc tên class.

## 8. Database: PostgreSQL và Flyway

### 8.1 Đặt tên

Chữ thường, `snake_case`, không dấu ngoặc kép, không trùng từ khóa, tối đa 63 ký tự. Tên constraint theo mẫu mặc định của PostgreSQL.

| Đối tượng | Quy tắc | Ví dụ |
|---|---|---|
| Bảng | danh từ số nhiều | `order_items` |
| Bảng nối | tên hai bảng | `users_roles` |
| Cột | số ít | `created_at`, `is_active` |
| Khóa ngoại | `{bảng_số_ít}_id` | `order_id` |
| Primary key | `{table}_pkey` | `orders_pkey` |
| Foreign key | `{table}_{column}_fkey` | `order_items_order_id_fkey` |
| Unique | `{table}_{column}_key` | `products_sku_key` |
| Check | `{table}_{column}_check` | `products_price_check` |
| Index | `{table}_{column}_idx` | `orders_customer_id_idx` |

### 8.2 Kiểu dữ liệu

| Dữ liệu | Kiểu |
|---|---|
| Khóa chính | `uuid`, UUIDv7 sinh từ ứng dụng: `@UuidGenerator(style = UuidGenerator.Style.VERSION_7)` |
| Thời gian | `timestamptz` |
| Tiền | `numeric(19,2)` + cột mã tiền tệ nếu có nhiều loại tiền |
| Chuỗi | `varchar(n)` khi có giới hạn nghiệp vụ, còn lại `text` |
| Enum | `varchar` + `check`, Entity dùng `@Enumerated(EnumType.STRING)` |
| Dữ liệu động | `jsonb`, chỉ khi thật sự không có cấu trúc cố định |

Mọi Entity kế thừa `BaseEntity`: `id`, `createdAt`, `updatedAt`, `version` (`@Version`).

```sql
create table products (
    id          uuid           not null,
    sku         varchar(50)    not null,
    name        varchar(200)   not null,
    price       numeric(19, 2) not null,
    created_at  timestamptz    not null,
    updated_at  timestamptz    not null,
    version     bigint         not null,
    constraint products_pkey primary key (id),
    constraint products_sku_key unique (sku),
    constraint products_price_check check (price > 0)
);
```

### 8.3 Flyway

- Tên file: `V{yyyyMMddHHmm}__{description}.sql`, ví dụ `V202612231620__create_products_table.sql`.
- **CẤM** sửa hoặc xóa migration đã merge. Sai thì viết migration mới.
- `spring.jpa.hibernate.ddl-auto=validate` ở mọi môi trường. Flyway là nơi duy nhất thay đổi schema.
- Đổi tên hoặc xóa cột đang dùng làm qua nhiều lần release: thêm mới, chuyển dữ liệu, chuyển code, rồi mới xóa.
- Bảng lớn: tạo index bằng `create index concurrently`, trong file migration riêng chạy ngoài transaction.

### 8.4 JPA và transaction

- `spring.jpa.open-in-view=false`. Mọi quan hệ là `LAZY`.
- **CẤM** N+1: dùng `join fetch`, `@EntityGraph` hoặc projection. Không gọi query trong vòng lặp.
- Khóa ngoại và cột thường lọc/sort phải có index.
- `@Transactional` chỉ đặt ở Service: class để `readOnly = true`, method ghi để `@Transactional`.
- **CẤM** gọi HTTP hoặc gửi message/email bên trong transaction.
- Query phức tạp dùng `@Query` JPQL hoặc native với tham số bind. **CẤM** nối chuỗi SQL.

## 9. Bảo mật

**Chung**
- Mặc định từ chối: `anyRequest().authenticated()`. Endpoint public phải liệt kê tường minh.
- Phân quyền bằng `@PreAuthorize` ở Service, và **BẮT BUỘC** kiểm tra quyền sở hữu dữ liệu, không chỉ kiểm tra role.
- Validate mọi input bằng Bean Validation. Không đưa field nhạy cảm (`role`, `ownerId`, `status`) vào request nếu người dùng không được phép đổi.
- CORS khai báo origin cụ thể, không dùng `*` ở production. Chỉ tắt CSRF khi API stateless dùng Bearer token.
- Mật khẩu hash bằng `PasswordEncoder` của Spring Security. Có rate limit cho đăng nhập và quên mật khẩu.
- Secret lấy từ biến môi trường hoặc secret manager. Repo chỉ có `.env.example` với giá trị giả.
- Actuator chỉ public `health`. Tắt Swagger UI ở production.

**SMALL: JWT tự phát hành**
- Dùng `JwtEncoder`/`JwtDecoder` của Spring Security. Không thêm thư viện JWT khác, không tự viết filter parse token.
- Ký bằng khóa bất đối xứng (RS256), kiểm tra `iss`, `aud`, `exp`.
- Access token 15 phút. Refresh token 7 ngày, là chuỗi ngẫu nhiên, chỉ lưu hash trong database.
- Refresh token xoay vòng mỗi lần dùng. Phát hiện token cũ bị dùng lại thì thu hồi cả chuỗi token.

**LARGE: Keycloak (OAuth2/OIDC)**
- Service là resource server, kiểm tra JWT qua `issuer-uri` và kiểm tra `aud`. Không service nào tự quản lý mật khẩu.
- Client web/mobile dùng Authorization Code + PKCE. Gọi giữa các service dùng Client Credentials.
- Service vẫn tự kiểm tra token, không tin request chỉ vì đi qua gateway.

## 10. Microservices (chỉ khi `PROJECT_TYPE = LARGE`)

### 10.1 Cấu trúc repo

```text
{project}/
├── AGENTS.md
├── compose.yaml
├── docs/requirements/           # một bộ tài liệu cho toàn hệ thống
├── gateway/                     # Spring Cloud Gateway
├── services/
│   ├── product-service/         # bên trong giống hệt mục 4.1
│   └── order-service/
└── contracts/                   # OpenAPI và schema message, không chứa code nghiệp vụ
```

- Mỗi service build, test, deploy độc lập và có database riêng. **CẤM** đọc database của service khác.
- **CẤM** tạo module `shared`/`common` chứa entity, DTO hoặc nghiệp vụ dùng chung giữa các service.
- Tách service theo nghiệp vụ, không theo tầng kỹ thuật hoặc theo từng bảng.

### 10.2 Chọn cách giao tiếp

| Tình huống | Dùng |
|---|---|
| Cần kết quả ngay để trả lời người dùng | HTTP (HTTP Interface + `RestClient`) |
| Thông báo việc **đã xảy ra**, nhiều service quan tâm, cần đọc lại | Kafka (event) |
| Giao **một việc cần làm** cho một nhóm worker: gửi email, tạo file, retry có trì hoãn | RabbitMQ (command/task) |

Chỉ thêm Kafka hoặc RabbitMQ khi có use case thật. Một luồng nghiệp vụ không gửi cùng nội dung qua cả hai.

### 10.3 Kafka và RabbitMQ

- Topic: `{service}.{entity}.{event}.v1`, ví dụ `order.order.created.v1`. Event đặt tên thì quá khứ.
- Message có `messageId`, `occurredAt`, `schemaVersion`, `traceId`. Kafka key là ID của aggregate để giữ thứ tự.
- Message sinh ra từ thay đổi database **BẮT BUỘC** đi qua **outbox**: ghi bảng `outbox_events` cùng transaction, tiến trình khác gửi đi.
- Consumer **BẮT BUỘC** idempotent: lưu `messageId` đã xử lý trong cùng transaction với nghiệp vụ.
- Retry có giới hạn và backoff. Hết lượt thì vào dead-letter topic/queue và có cảnh báo.
- Thay đổi schema phải tương thích ngược. Không tương thích thì tạo `v2`.
- Giao dịch qua nhiều service dùng Saga với bước bù trừ. **CẤM** 2PC.

### 10.4 Gateway và Resilience4j

- Gateway lo định tuyến, CORS, rate limit và kiểm tra token cơ bản. Không chứa nghiệp vụ, không truy cập database.
- Mọi HTTP call ra ngoài **BẮT BUỘC** có connect timeout, read timeout và circuit breaker.
- Chỉ retry thao tác idempotent, tối đa 3 lần, có exponential backoff và jitter. `POST` cần `Idempotency-Key` mới được retry.
- Fallback phải đúng nghiệp vụ. Không trả dữ liệu giả hoặc rỗng để che lỗi.
- Dùng `spring-cloud-starter-circuitbreaker-resilience4j`. Không trộn với `@Retryable` của Spring trên cùng một lời gọi.

## 11. Testing

| Loại | Phạm vi | Công cụ |
|---|---|---|
| Unit | Service, logic trong Entity | JUnit + Mockito + AssertJ, **không** khởi động Spring |
| Repository | Query tự viết | `@DataJpaTest` + Testcontainers |
| Integration | API từ HTTP tới database | `@SpringBootTest` + `@AutoConfigureMockMvc` + Testcontainers |
| Architecture | Cấu trúc mục 4 | ArchUnit |

- Coverage dòng của package `service` **≥ 80%**, JaCoCo kiểm tra trong `./gradlew check`:

```kotlin
tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            element = "CLASS"
            includes = listOf("*.service.*")
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
tasks.check { dependsOn(tasks.jacocoTestCoverageVerification) }
```

- **CẤM** H2. Test dùng PostgreSQL thật qua Testcontainers với `@ServiceConnection`, cùng major version với production.
- Mỗi endpoint có tối thiểu: thành công, validate lỗi, không tìm thấy (nếu có), 401 và 403.
- Tên test: `methodName_condition_expectedResult`. Bố cục Given / When / Then.
- Sửa bug phải có test tái hiện bug đó.
- Test độc lập, chạy được theo thứ tự bất kỳ. Không `Thread.sleep`, dùng Awaitility. Không viết test chỉ để tăng coverage mà không assert.

## 12. Cấu hình, log và giám sát

- Cấu hình bằng YAML. `application.yml` giữ phần chung; khác biệt môi trường qua profile `local`, `prod` và biến môi trường.
- Log bằng `@Slf4j` với tham số `{}`. Production log JSON: `logging.structured.format.console=ecs`.
- `ERROR`: cần người xử lý. `WARN`: bất thường nhưng hệ thống tự xử lý được. `INFO`: mốc nghiệp vụ. `DEBUG`: chi tiết.
- **CẤM** log mật khẩu, token, số thẻ, dữ liệu cá nhân, toàn bộ request body. Một exception chỉ log một lần.
- Log có `traceId`. Bật Actuator với liveness và readiness probe. LARGE dùng thêm `spring-boot-starter-opentelemetry`.
- Bật `server.shutdown=graceful`.

## 13. Docker

- Dockerfile multi-stage: stage build dùng JDK 25, stage chạy dùng JRE 25. Tách layer để tận dụng cache:

```dockerfile
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN ./gradlew dependencies --no-daemon
COPY src ./src
RUN ./gradlew bootJar --no-daemon && cp build/libs/*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "application.jar"]
```

- Tắt task `jar` thường (`tasks.jar { enabled = false }`) để `build/libs` chỉ có một file jar.
- Container chạy bằng user không phải root. **CẤM** tag `latest`, **CẤM** đưa secret vào image. Có `.dockerignore`.
- `compose.yaml` dùng cho máy dev: PostgreSQL và những thành phần dự án thật sự dùng, có `healthcheck` và named volume. Clone về chạy được bằng `docker compose up -d` rồi `./gradlew bootRun`.

## 14. Git và CI/CD

**Git**
- Nhánh: `main` luôn deploy được; `feature/{ticket}-{mô-tả}`, `fix/...`, `hotfix/...`. Không push thẳng `main`.
- Commit theo Conventional Commits: `feat(product): add price history endpoint`. Mỗi commit một mục đích.
- Pull/Merge Request nhỏ, nêu lý do, cách kiểm tra, ảnh hưởng API và schema. Cần CI pass và ít nhất 1 người duyệt.
- AI chỉ commit hoặc push khi được yêu cầu. **CẤM** force push nhánh chung.

**Pipeline** (mặc định GitHub Actions; dùng GitLab thì giữ nguyên các bước trong `.gitlab-ci.yml`)

| Khi nào | Bước |
|---|---|
| Pull/Merge Request | `./gradlew check` (Spotless, unit, integration, ArchUnit, coverage), quét secret, quét lỗ hổng dependency |
| Merge vào `main` | Các bước trên, build image gắn tag commit SHA, quét image, push registry, deploy staging, smoke test |
| Tag `v*.*.*` | Deploy production **sau khi người có quyền bấm duyệt**, dùng lại đúng image đã qua staging |

- Lỗ hổng mức HIGH hoặc CRITICAL có bản vá thì chặn pipeline.
- Ghim version của action/image trong pipeline. Secret nằm trong kho secret của CI, quyền tối thiểu.
- Có cách rollback về image trước. Migration phải tương thích với phiên bản ứng dụng ngay trước đó.

## 15. Checklist trước khi báo hoàn thành

- [ ] Dự án/feature mới: đầu vào đạt PASS hoặc CONDITIONAL, kế hoạch đã được duyệt, bảng truy vết đã cập nhật
- [ ] Cấu trúc và tên đúng mục 4, giống feature mẫu
- [ ] Việc thuộc mục 1.2 đã được duyệt
- [ ] Không trả Entity ra API; thành công dùng `ApiResponse`, lỗi dùng `ProblemDetail`
- [ ] Có xuất file theo template: đủ bảng placeholder, test mở lại file, kiểm tra quyền xuất
- [ ] Input được validate; có kiểm tra quyền và quyền sở hữu dữ liệu
- [ ] Không N+1; danh sách có phân trang; cột cần thiết có index
- [ ] Migration mới, không sửa migration cũ
- [ ] Có unit test và integration test; coverage `service` ≥ 80%
- [ ] Không dùng API cũ ở mục 3.1; comment bằng tiếng Anh; không lộ secret
- [ ] `./gradlew check` pass
- [ ] API chạy thật khớp `docs/requirements/openapi.yaml` (nếu có)
- [ ] README, OpenAPI, `.env.example` đã cập nhật nếu có thay đổi liên quan

## 16. Duy trì bộ nguyên tắc

- Khi chủ dự án sửa cùng một lỗi của AI từ lần thứ hai, AI đề xuất thêm rule vào file này. Không tự sửa file khi chưa được đồng ý.
- Rule kiểm tra được bằng máy thì ưu tiên đưa vào ArchUnit, Spotless hoặc CI.
- Quyết định khác với file này ghi vào `docs/adr/` kèm lý do.
