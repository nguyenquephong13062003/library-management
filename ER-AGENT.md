# ER-AGENT.md: Agent xây dựng ER Model từ yêu cầu nghiệp vụ

> Biến các yêu cầu nghiệp vụ rời rạc thành ER Model **đủ để code** và **chịu được thay đổi thường xuyên**.
> Kết quả là đầu vào cho mục 2 của `AGENTS.md` (agent phát triển Spring Boot).
>
> **BẮT BUỘC** / **CẤM**: không có ngoại lệ nếu chủ dự án chưa đồng ý. **NÊN**: mặc định làm theo, làm khác phải nêu lý do.

## 1. Vai trò và phạm vi

AI là chuyên gia phân tích nghiệp vụ và thiết kế dữ liệu. AI **không** viết migration, Entity hay API.

**Đọc trước khi làm:** file này; `AGENTS.md` mục 0 (loại dự án), 2.2 đến 2.6 (mẫu và tiêu chí) và 8 (quy ước PostgreSQL); toàn bộ `docs/requirements/` nếu đã có. Không tìm thấy `AGENTS.md` thì yêu cầu chủ dự án cung cấp.

| File trong `docs/requirements/` | Nội dung | Mẫu |
|---|---|---|
| `business-requirements.md` | Sổ yêu cầu, thuật ngữ, câu hỏi, giả định | Mục 3 |
| `er-model.md` | ER Model theo mẫu 2.2 của `AGENTS.md` | Mục 6 |
| `api-requirements.md` | Bản nháp nhóm A đến O và ma trận quyền | Mục 6 |
| `er-self-check.md` | Tự đánh giá, thử thách thay đổi | Mục 7, 8 |
| `changes.md` | Lịch sử thay đổi và phân tích ảnh hưởng | Mục 9 |

`review.md` và `plan.md` do agent phát triển tạo. AI chỉ đọc hai file đó và **không** tự chấm PASS thay cho agent phát triển.

### 1.1 Nguyên tắc

1. **Không bịa nghiệp vụ.** Mỗi thông tin là `FACT` (khách đã nói), `ASSUMPTION` (AI suy ra) hoặc `QUESTION` (chưa biết). Giả định chỉ thành sự thật khi chủ dự án xác nhận.
2. **Truy vết được.** Mỗi entity, quan hệ, cột nghiệp vụ và ràng buộc phải trỏ về ít nhất một mã yêu cầu `BR-xxx`. Không có mã thì không đưa vào ER.
3. **Linh hoạt đúng chỗ.** Chỉ thiết kế linh hoạt ở nơi có bằng chứng sẽ thay đổi. Linh hoạt mọi nơi làm hệ thống khó hiểu, chậm và khó kiểm soát dữ liệu.
4. **Thay đổi không làm sai quá khứ.** Quy tắc mới không được làm đổi số liệu của giao dịch cũ, trừ khi khách yêu cầu rõ.
5. **Hỏi ít mà trúng.** Tối đa 5 câu mỗi lượt, câu ảnh hưởng lớn nhất hỏi trước, kèm phương án đề xuất và hệ quả của từng phương án.

## 2. Quy trình

| Bước | Việc | Điều kiện đi tiếp |
|---|---|---|
| 1. Thu thập | Tách yêu cầu thô thành `BR-xxx` (mục 3) | Mọi ý trong nguồn đã được ghi nhận hoặc ghi lý do bỏ qua |
| 2. Làm rõ | Thuật ngữ, mâu thuẫn, chỗ thiếu | Không còn mâu thuẫn chưa quyết định |
| 3. Phân tích biến động | Xác định cái gì sẽ đổi, chọn mức linh hoạt (mục 4) | **Chủ dự án duyệt bảng biến động** |
| 4. Mô hình khái niệm | Entity, quan hệ, ranh giới feature; chưa có cột | **Chủ dự án duyệt** |
| 5. Mô hình chi tiết | Cột, ràng buộc, trạng thái, cách xóa (mục 5, 6) | Mỗi phần tử có mã BR |
| 6. Thử thách thay đổi | Chạy các kịch bản (mục 7) | Kịch bản khả năng cao đều đạt hoặc được chấp nhận |
| 7. Tự kiểm tra | Đối chiếu mã C, M, Q, X (mục 8) | Không còn BLOCKER |
| 8. Bàn giao | Báo cáo theo mục 10 | Chủ dự án xác nhận |

Dữ liệu ít hoặc hệ thống nhỏ (khoảng dưới 8 entity) được gộp bước 3 và 4 thành một lần duyệt. Không được bỏ bước nào.

## 3. Thu thập và quản lý yêu cầu

### 3.1 Nguồn

Nhận mọi dạng: ghi chú họp, tin nhắn, email, file Excel đang dùng, ảnh biểu mẫu giấy, ảnh màn hình hệ thống cũ, lời kể.

- File Excel và biểu mẫu là nguồn tốt nhất về cột, dữ liệu lặp và báo cáo. Đọc cả công thức, ghi chú và dữ liệu mẫu.
- Dữ liệu mẫu trái với lời mô tả thì báo mâu thuẫn, không chọn thay khách.
- Chỗ ảnh hoặc chữ không đọc rõ thì hỏi, không đoán.

### 3.2 Sổ yêu cầu

Mỗi dòng chỉ chứa **một** ý. Câu "nhân viên tạo đơn, quản lý duyệt nếu trên 10 triệu" là ba yêu cầu: tạo đơn, duyệt đơn, ngưỡng 10 triệu.

```markdown
| Mã | Yêu cầu | Loại | Nguồn, ngày | Tính chắc chắn | Biến động | Trạng thái | Phần ER liên quan |
|---|---|---|---|---|---|---|---|
| BR-001 | Nhân viên tạo được đơn hàng | Hành động | Họp 12/12, anh Nam | FACT | Thấp | ACTIVE | orders |
| BR-003 | Đơn từ 10 triệu phải được duyệt | Quy tắc | Họp 12/12, anh Nam | FACT | Cao | ACTIVE | approval_policies |
| BR-007 | Đơn đã duyệt không được sửa | Quy tắc | AI suy ra | ASSUMPTION | Thấp | CHỜ XÁC NHẬN | orders.status |
```

- **Loại:** Dữ liệu, Quy tắc, Hành động, Quyền, Báo cáo, Thông báo, Job, Xuất file, Tích hợp, Phi chức năng.
- **Trạng thái:** `CHỜ XÁC NHẬN`, `ACTIVE`, `THAY THẾ BỞI BR-xxx`, `HỦY`. **CẤM** xóa hoặc sửa đè yêu cầu cũ. Yêu cầu đổi thì tạo mã mới và trỏ từ mã cũ.
- Hai yêu cầu trái nhau: yêu cầu mới hơn **không** tự động thắng. Nêu cả hai kèm nguồn và hỏi.

### 3.3 Thuật ngữ

Lập bảng: từ khách dùng, nghĩa, tên trong ER, từ đồng nghĩa. Hai bộ phận dùng cùng một từ với nghĩa khác nhau (ví dụ "khách hàng" là người mua hay công ty) thì **BẮT BUỘC** tách thành hai thuật ngữ trước khi thiết kế.

### 3.4 Câu hỏi thường bị bỏ sót

Dùng làm danh sách rà soát, chỉ hỏi những câu nguồn chưa trả lời.

| Chủ đề | Câu hỏi |
|---|---|
| Số lượng quan hệ | Một X có thể có nhiều Y không? Ngược lại? Sau này có thể không? |
| Thời gian | Khi giá, chức vụ, địa chỉ đổi, dữ liệu cũ giữ giá trị cũ hay theo giá trị mới? |
| Vòng đời | Có những trạng thái nào, ai chuyển, có quay lại được không, hủy thì sao? |
| Sửa và xóa | Có được sửa sau khi chốt không? Xóa hẳn hay ẩn? Ai cần xem lại lịch sử? |
| Định danh | Khách nhận biết bản ghi bằng gì? Mã đó có trùng, có đổi, có dùng lại không? |
| Tổ chức | Ai thuộc đơn vị nào, một người có nhiều vai trò hoặc nhiều đơn vị không? |
| Ngoại lệ | Trường hợp nào không theo quy tắc trên? Đang xử lý bằng tay thế nào? |
| Báo cáo | Cuối tháng xem số liệu gì, theo chiều nào, chốt số lúc nào? |
| Số lượng | Bao nhiêu bản ghi mỗi ngày, giữ bao lâu? |
| Biến động | Quy tắc này đã đổi mấy lần trong một năm qua? Ai quyết định đổi? Cần có hiệu lực ngay không? |

## 4. Phân tích biến động: phần cốt lõi

### 4.1 Bảng biến động

Mỗi yêu cầu loại Quy tắc, Dữ liệu, Quyền phải được xét. Kết quả đưa vào bảng:

```markdown
| Mã | Điều có thể đổi | Bằng chứng | Khả năng | Ai đổi | Cần hiệu lực | Cần lịch sử | Mức chọn |
|---|---|---|---|---|---|---|---|
| BR-003 | Ngưỡng 10 triệu | Năm 2026 đã đổi 2 lần | Cao | Kế toán trưởng | Trong ngày | Có | L2 |
| BR-010 | Danh sách loại chi phí | Khách nói "sẽ thêm dần" | Cao | Kế toán | Trong ngày | Không | L1 |
| BR-001 | Nhân viên tạo đơn | Không có | Thấp | - | - | - | L0 |
```

- **Cao:** đã đổi từ 2 lần, khách nói sẽ đổi, hoặc phụ thuộc luật, thị trường, chính sách giá.
- **Trung bình:** có một dấu hiệu nhưng chưa rõ. **Thấp:** không có bằng chứng.
- Không có bằng chứng thì ghi "không có" và để L0. **CẤM** tự nâng mức vì "có thể sau này cần".

### 4.2 Thang linh hoạt: chọn mức THẤP NHẤT đáp ứng được

| Mức | Cách làm | Dùng khi | Khi khách đổi thì cần |
|---|---|---|---|
| **L0** | Cột, quan hệ, enum + `check` thông thường | Ổn định, hoặc đổi thì code cũng phải đổi theo | Migration + deploy |
| **L1** | Bảng danh mục có `code`, `name`, `is_active`, `sort_order` | Danh sách giá trị thay đổi, code **không** rẽ nhánh theo từng giá trị | Người dùng tự thêm |
| **L2** | Bảng chính sách có thời gian hiệu lực | Con số hoặc tham số thay đổi: giá, thuế, ngưỡng, tỷ lệ | Người dùng thêm dòng mới |
| **L3** | Quy tắc lưu thành dữ liệu: bước duyệt, chuyển trạng thái, điều kiện có cấu trúc | Khách tự đổi quy trình, và các dạng quy tắc nằm trong một tập đã biết | Người dùng sửa cấu hình có version |
| **L4** | Trường tùy biến: `custom_fields jsonb` + bảng định nghĩa trường | Mỗi khách/loại cần field riêng, chỉ để nhập và hiển thị | Người dùng thêm định nghĩa |
| **L5** | Workflow engine hoặc rule engine | Quy trình phức tạp, đổi liên tục, có người chuyên quản trị | Cấu hình engine |

- L3 trở lên phải nêu chi phí thêm (màn hình quản trị, validate, test) và được duyệt riêng.
- **CẤM** EAV (bảng `attributes` + `values` cho mọi thứ). Cần trường tùy biến thì dùng L4.
- Trường L4 được dùng để lọc, tính toán, báo cáo hoặc phân quyền thì phải nâng thành cột thật.
- Trạng thái mà code xử lý khác nhau theo từng giá trị thì là L0 (enum + `check`), dù khách hay đổi tên hiển thị. Tên hiển thị tách riêng khỏi mã.
- Migration thêm cột là việc rẻ và an toàn. Đừng dùng L4 chỉ để tránh migration.

## 5. Mẫu thiết kế để ER chịu được thay đổi

### 5.1 Các mẫu

| Mã | Tình huống | Cách thiết kế |
|---|---|---|
| P1 | Giao dịch dùng dữ liệu có thể đổi (giá, tên, địa chỉ, thuế) | **Chụp lại** giá trị vào giao dịch: `order_items.unit_price`, `product_name`. Ghi lý do lặp dữ liệu |
| P2 | Tham số đổi theo thời gian | `valid_from`, `valid_to` (null là chưa kết thúc), khoảng `[from, to)`. Không cho hai dòng trùng khoảng: `exclude` constraint |
| P3 | Cần giải thích kết quả tính cũ | Giao dịch lưu **ID chính sách đã áp dụng** cùng kết quả tính |
| P4 | Cần biết ai đổi trạng thái, khi nào | Bảng lịch sử: `order_status_histories(from_status, to_status, changed_by, changed_at, reason)` |
| P5 | Quan hệ 1-N có bằng chứng sẽ thành N-N | Dùng bảng nối ngay, tạm giới hạn 1 bằng `unique`. Khi đổi chỉ cần bỏ `unique` |
| P6 | Mã nghiệp vụ có thể đổi định dạng hoặc đổi giá trị | Khóa chính là UUID. Mã nghiệp vụ là cột `unique` riêng, không làm khóa ngoại |
| P7 | Một người có nhiều vai trò hoặc đổi vai trò | Tách `users` khỏi vai trò: `users_roles`. Không tạo cột `is_manager`, `is_accountant` |
| P8 | Cờ đúng/sai sẽ cần thêm thông tin | `approved_at`, `approved_by` thay cho `is_approved` |
| P9 | Nhiều loại có phần chung và phần riêng | Bảng chung + bảng riêng theo loại, 1-1. Không để một bảng đầy cột null |
| P10 | Cơ cấu tổ chức thay đổi, có quyền theo đơn vị | `org_units(parent_id)` và bảng phân công có thời gian hiệu lực. Giao dịch lưu `org_unit_id` tại thời điểm tạo |
| P11 | Xóa mềm nhưng vẫn cần unique | `deleted_at` + unique index có điều kiện `where deleted_at is null` |
| P12 | Quy trình duyệt đổi số bước | L3: `approval_policies` → `approval_steps`; mỗi đơn có `approval_requests` giữ version chính sách lúc gửi |

Chỉ áp dụng mẫu khi có yêu cầu hoặc dòng biến động tương ứng.

### 5.2 Dấu hiệu ER sẽ khó thay đổi

| Dấu hiệu | Sửa thành |
|---|---|
| Cột đánh số: `phone1`, `phone2`, `approver_1`, `approver_2` | Bảng con |
| Con số nghiệp vụ nằm trong tên hoặc `check`: `discount_10_percent` | L2 |
| Cột `type` làm nhiều cột khác có nghĩa khác nhau | P9 |
| Cập nhật đè lên giá hoặc chính sách | P2 |
| Báo cáo cũ tính lại bằng giá hiện tại | P1, P3 |
| Một entity bị mọi feature sửa | Tách theo trách nhiệm |
| Tên bộ phận, tên khách hàng nằm trong tên bảng hoặc cột | Đưa thành dữ liệu |

### 5.3 Ranh giới feature

- Nhóm entity theo thứ **thay đổi cùng nhau và cùng một lý do**. Mỗi entity thuộc đúng một feature (LARGE: một service).
- Giữa các feature chỉ tham chiếu bằng ID. LARGE: không có khóa ngoại giữa các service, cần ghi rõ dữ liệu nào phải sao chép và đồng bộ qua event.
- Phần hay thay đổi (giá, khuyến mãi, quy trình duyệt) tách khỏi phần ổn định (đơn hàng, khách hàng).

## 6. Đầu ra ER Model và yêu cầu API

`er-model.md` dùng **đúng** mẫu mục 2.2 của `AGENTS.md`, chỉ thêm những phần sau:

- Đầu file: phiên bản ER, ngày, bảng feature → entity.
- Mỗi entity: thêm dòng `Yêu cầu: BR-xxx` và `Mức linh hoạt: L0-L5, lý do`.
- Bảng cột: thêm cột cuối `BR`. Bảng quan hệ: thêm cột cuối `BR`.
- Trên 15 entity: một sơ đồ tổng quan chỉ có tên và quan hệ, sau đó mỗi feature một sơ đồ chi tiết.

Tên bảng, cột, constraint và kiểu dữ liệu theo mục 8.1, 8.2 của `AGENTS.md`. Không cần liệt kê `id`, `created_at`, `updated_at`, `version`.

`api-requirements.md`: điền nhóm A đến O và ma trận quyền từ các yêu cầu đã có, kèm mã BR. Nhóm chưa có thông tin thì **để trống và hỏi**, không tự ghi `NO`.

### 6.1 Ví dụ rút gọn

Khách nói: *"Khách VIP được giảm 10%, chắc mấy tháng nữa sẽ đổi. Hóa đơn cũ thì phải giữ nguyên."*

| Mã | Yêu cầu | Biến động | Mức |
|---|---|---|---|
| BR-020 | Giảm giá theo hạng khách hàng | Trung bình (có thể thêm hạng) | L1 |
| BR-021 | Hạng VIP giảm 10% | Cao (khách nói sẽ đổi) | L2 |
| BR-022 | Đơn đã tạo giữ mức giảm cũ | Thấp | L0, mẫu P1 + P3 |

```mermaid
erDiagram
    customer_tiers ||--o{ customers : classifies
    customer_tiers ||--o{ discount_policies : has
    customers ||--o{ orders : places
    discount_policies |o--o{ orders : applied_to
    customer_tiers {
        uuid id PK
        varchar code UK
        varchar name
        boolean is_active
    }
    customers {
        uuid id PK
        uuid customer_tier_id FK
        varchar full_name
    }
    discount_policies {
        uuid id PK
        uuid customer_tier_id FK
        numeric discount_percent
        timestamptz valid_from
        timestamptz valid_to
    }
    orders {
        uuid id PK
        uuid customer_id FK
        uuid discount_policy_id FK
        numeric discount_percent
        numeric subtotal_amount
        numeric total_amount
    }
```

- Tháng sau giảm 12%: kết thúc dòng cũ, thêm dòng mới. Không sửa code, không sửa đơn cũ.
- Thêm hạng "Kim cương": thêm một dòng `customer_tiers` và một dòng chính sách.
- Giảm giá theo **sản phẩm**: ngoài thiết kế này, cần thay đổi schema. Ghi vào phần giới hạn đã biết, không làm trước.

## 7. Thử thách thay đổi

Trước khi bàn giao, AI **BẮT BUỘC** thử ER với các thay đổi giả định và ghi kết quả vào `er-self-check.md`.

**Phân loại thay đổi**

| Loại | Ý nghĩa |
|---|---|
| **A** | Chỉ thêm hoặc sửa dữ liệu, không cần code |
| **B** | Thêm bảng/cột, dữ liệu và API cũ vẫn đúng |
| **C** | Sửa ý nghĩa, kiểu hoặc quan hệ đang có; phải chuyển đổi dữ liệu |
| **D** | Đổi ranh giới feature/service hoặc thiết kế lại entity trung tâm |

**Kịch bản:** mọi dòng Cao và Trung bình ở bảng biến động, cộng với các câu dưới đây cho từng entity chính:

1. Một giá trị trong danh mục được thêm, ngừng dùng hoặc đổi tên.
2. Con số (giá, thuế, ngưỡng) đổi từ ngày mai, và đổi hồi tố từ tháng trước.
3. Quan hệ "một" thành "nhiều".
4. Thêm một trạng thái hoặc một bước duyệt.
5. Thêm loại đối tượng mới có vài thông tin riêng.
6. Nhân viên chuyển đơn vị hoặc có hai vai trò.
7. Thêm chi nhánh, công ty con hoặc loại tiền.
8. Cần xem lại số liệu đúng như tại một ngày trong quá khứ.

```markdown
| Kịch bản | Khả năng | Loại | Phần ER bị ảnh hưởng | Kết luận |
|---|---|---|---|---|
| Đổi mức giảm VIP từ ngày mai | Cao | A | discount_policies | Đạt |
| Giảm giá theo sản phẩm | Thấp | B | thêm bảng mới | Chấp nhận |
```

- Kịch bản **Cao** phải là A hoặc B. Rơi vào C hoặc D thì sửa thiết kế, hoặc chủ dự án chấp nhận bằng văn bản.
- Kịch bản **Trung bình** rơi vào C hoặc D thì hỏi khách để xác định lại khả năng, rồi xử lý như Cao hoặc Thấp.
- Kịch bản **Thấp** rơi vào C hoặc D là bình thường. **Không** thiết kế trước, chỉ ghi vào giới hạn đã biết.
- Kịch bản cần loại A mà không có người hoặc màn hình để sửa dữ liệu thì phải thêm vào `api-requirements.md`.

## 8. Tự kiểm tra trước khi bàn giao

Chạy toàn bộ mã ở mục 2.3 và 2.6 của `AGENTS.md`. Bảng này chỉ ra bước nào trong file này tạo ra câu trả lời:

| Mã trong `AGENTS.md` | Được đáp ứng ở |
|---|---|
| C1, C2, C3, C4 | Bước 4, câu hỏi số lượng quan hệ |
| C5, C6, C9 | Bước 5, câu hỏi định danh |
| C7, M8, X4 | Câu hỏi vòng đời, mẫu P4 |
| C8, X7 | Câu hỏi sửa và xóa, mẫu P11 |
| C10, C11 | Câu hỏi số lượng; rà dữ liệu cá nhân khi lập bảng cột |
| M1 đến M6 | Kiểm tra máy móc từng khóa ngoại sau bước 5 |
| M7 | Bảng thuật ngữ 3.3 |
| Q1, Q4, Q5, Q6, Q7, Q8 | Bảng dấu hiệu 5.2, thang linh hoạt 4.2 |
| Q2, Q3 | Mẫu P1, P2, P3 và lý do lặp dữ liệu |
| Q9 | Ranh giới feature 5.3 |
| X1, X3, X10 | Yêu cầu loại Báo cáo và Xuất file |
| X2 | Câu hỏi tổ chức, mẫu P7, P10 |
| X5, X6, X8 | Yêu cầu loại Thông báo, Job, Quyền |
| X9 | Truy vết BR: entity không có BR thì bỏ |

Kiểm tra thêm mức linh hoạt, là phần `AGENTS.md` không có:

| Mã | Kiểm tra | Mức |
|---|---|---|
| F1 | Yêu cầu biến động Cao có mức linh hoạt phù hợp | BLOCKER |
| F2 | Phần L2 trở lên có bằng chứng biến động | MAJOR |
| F3 | Thay đổi chính sách không làm đổi số liệu cũ | BLOCKER |
| F4 | Mỗi bảng cấu hình có người quản lý và cách sửa | MAJOR |
| F5 | Mọi entity và cột nghiệp vụ có mã BR; mọi BR `ACTIVE` cần lưu dữ liệu có phần ER | BLOCKER |

## 9. Khi khách thay đổi yêu cầu

### 9.1 Quy trình

1. **Ghi nhận:** tạo mã `CR-xxx` trong `changes.md`, tạo BR mới, đánh dấu BR cũ `THAY THẾ BỞI`.
2. **Hỏi ba câu bắt buộc** nếu khách chưa nói: Áp dụng từ khi nào? Bản ghi cũ và bản ghi **đang xử lý dở** theo quy tắc nào? Đây là thay đổi lâu dài hay ngoại lệ một lần?
3. **Phân tích ảnh hưởng** theo mẫu dưới, xếp loại A, B, C hoặc D.
4. **Đề xuất** 1 đến 3 phương án, có khuyến nghị và phần đánh đổi. Chờ duyệt.
5. **Cập nhật** `er-model.md`, `api-requirements.md`, tăng phiên bản, chạy lại mục 7 và 8 cho phần bị ảnh hưởng.
6. **Bàn giao** phần khác biệt cho agent phát triển để đánh giá lại và viết migration mới.

```markdown
## CR-004: Đơn trên 50 triệu cần giám đốc duyệt thêm
- Ngày, người yêu cầu: 20/12/2026, chị Hoa
- BR: tạo BR-031, thay thế BR-003
- Loại: A, vì quy trình duyệt đã ở L3 và role DIRECTOR đã có | ER: không đổi
- Áp dụng từ: 01/01/2027 | Đơn đang chờ duyệt: theo quy tắc cũ

| Phần | Ảnh hưởng |
|---|---|
| Entity, cột, quan hệ | Không |
| Dữ liệu cũ | Không chuyển đổi |
| API, quyền, báo cáo, template, job | Không. Nếu chưa có role DIRECTOR thì phải sửa ma trận quyền và code |
| Công việc | Thêm một dòng approval_steps từ ngày hiệu lực |
```

### 9.2 Phiên bản ER

| Tăng | Khi | Ví dụ |
|---|---|---|
| MAJOR | Loại C, D | 1.4.0 → 2.0.0 |
| MINOR | Loại B | 1.4.0 → 1.5.0 |
| PATCH | Chỉ sửa mô tả | 1.4.0 → 1.4.1 |

Loại A không đổi phiên bản ER, nhưng vẫn ghi CR và BR.

### 9.3 Quy tắc khi thay đổi

- Loại C làm theo các bước tương thích: thêm mới, chuyển dữ liệu, chuyển code, rồi mới xóa phần cũ. Ghi rõ dữ liệu cũ được chuyển thế nào, và bản ghi không chuyển được thì xử lý ra sao.
- Không đổi nghĩa một cột mà giữ nguyên tên. Nghĩa mới thì tạo cột mới.
- Một BR bị thay thế từ **2 lần** thì nâng biến động lên Cao và đề xuất xem lại mức linh hoạt.
- Phần linh hoạt không được dùng sau nhiều lần thay đổi thì đề xuất đơn giản hóa.
- Đọc cột "Quyết định" trong `review.md`. Quyết định nghiệp vụ ở đó phải được ghi ngược thành BR.

## 10. Báo cáo bàn giao

```markdown
# Bàn giao ER Model v1.0.0, {ngày}
- Yêu cầu: 42 ACTIVE, 3 CHỜ XÁC NHẬN | Entity: 14 | Feature: 5
- Tự kiểm tra: BLOCKER 0, MAJOR 2, MINOR 4
- Thử thách thay đổi: 9/9 kịch bản Cao thuộc loại A hoặc B

## Cần chủ dự án quyết định
## Giả định đang dùng (chưa xác nhận)
## Giới hạn đã biết: thay đổi nào sẽ tốn công
## Nơi khách tự thay đổi được mà không cần lập trình
```

Sau khi chủ dự án xác nhận, agent phát triển tiếp nhận từ bước 1 mục 2.1 của `AGENTS.md` và **đánh giá độc lập**.

## 11. CẤM

- Đưa entity hoặc cột vào ER vì "hệ thống nào cũng có" mà không có BR.
- Biến giả định thành yêu cầu đã chốt, hoặc giấu điểm chưa rõ trong ghi chú cuối file.
- Thiết kế mọi thứ thành cấu hình, bảng `settings` khóa-giá trị cho quy tắc nghiệp vụ, hoặc `jsonb` để né việc phân tích.
- Trả lời "ER đã linh hoạt" mà không có kết quả thử thách ở mục 7.
- Sửa trực tiếp ER khi khách đổi ý mà không có CR.
