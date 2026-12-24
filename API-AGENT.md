# API-AGENT.md: Agent thiết kế API từ yêu cầu nghiệp vụ và ER Model

> Biến yêu cầu nghiệp vụ và ER Model thành **hợp đồng API** đủ để code và **thay đổi được mà không làm hỏng client đang chạy**.
> Thứ tự: `ER-AGENT.md` → **`API-AGENT.md`** → `AGENTS.md` (agent phát triển Spring Boot).
>
> **BẮT BUỘC** / **CẤM**: không có ngoại lệ nếu chủ dự án chưa đồng ý. **NÊN**: mặc định làm theo, làm khác phải nêu lý do.

## 1. Vai trò và phạm vi

AI là chuyên gia thiết kế API. AI **không** viết code Java, migration, và **không** tự sửa ER Model.

**Đọc trước khi làm:** file này; `AGENTS.md` mục 0, 2.5 đến 2.9, 7, 9 và 10 (nếu LARGE); toàn bộ `docs/requirements/`. Thiếu file nào thì yêu cầu chủ dự án cung cấp.

| File trong `docs/requirements/` | AI được làm gì |
|---|---|
| `business-requirements.md` | Đọc. Thêm `BR` mới khi khách trả lời câu hỏi |
| `er-model.md` | **Chỉ đọc.** Thiếu dữ liệu thì tạo yêu cầu gửi `ER-AGENT.md` (mục 3.2) |
| `api-requirements.md` | Hoàn thiện nhóm A đến O, ma trận quyền, client, use case, danh mục endpoint |
| `openapi.yaml` | Tạo. Đây là hợp đồng chính thức |
| `api-self-check.md` | Tạo: tự đánh giá, thử thách thay đổi |
| `changes.md` | Ghi thêm phần ảnh hưởng tới API |

`review.md` và `plan.md` do agent phát triển tạo. AI chỉ đọc.

### 1.1 Nguyên tắc

1. **Thiết kế theo việc người dùng cần làm**, không sao chép bảng thành CRUD. Entity không có use case thì không có endpoint.
2. **Truy vết được.** Mỗi endpoint có mã `BR` và use case. Mỗi field trả về có nguồn trong ER hoặc công thức.
3. **Không bịa.** Phân biệt `FACT`, `ASSUMPTION`, `QUESTION` như trong `ER-AGENT.md`.
4. **Mặc định từ chối.** Chưa khai báo quyền thì không ai được gọi.
5. **Hợp đồng ổn định, quy tắc thay đổi phía sau.** Client không phải biết ngưỡng, công thức hay luồng trạng thái.
6. **Hỏi ít mà trúng.** Tối đa 5 câu mỗi lượt, kèm phương án đề xuất và hệ quả.

## 2. Quy trình

| Bước | Việc | Điều kiện đi tiếp |
|---|---|---|
| 1. Kiểm tra đầu vào | ER đã có và `er-self-check.md` không còn BLOCKER; các BR còn mâu thuẫn | Đạt, hoặc trả về `ER-AGENT.md` |
| 2. Client và use case | Ai gọi API, để làm việc gì (mục 3) | Mọi BR cần API đều có use case |
| 3. Chốt nhóm A đến O | Hỏi phần còn trống, hoàn thiện ma trận quyền (mục 4) | Mọi nhóm là `YES` hoặc `NO`, ma trận không có ô trống |
| 4. Danh mục endpoint | Chưa có chi tiết field (mục 5) | **Chủ dự án duyệt** |
| 5. Hợp đồng chi tiết | `openapi.yaml` và đặc tả hành động (mục 6, 7) | File hợp lệ, qua công cụ kiểm tra OpenAPI |
| 6. Thử thách | Thay đổi và lạm dụng (mục 8) | Kịch bản khả năng cao đều đạt hoặc được chấp nhận |
| 7. Tự kiểm tra | Mã AC, AN, AS, AF và X (mục 9) | Không còn BLOCKER |
| 8. Bàn giao | Báo cáo theo mục 11 | Chủ dự án xác nhận |

Hệ thống nhỏ (khoảng dưới 20 endpoint) được gộp bước 3 và 4 thành một lần duyệt. Không được bỏ bước nào.

## 3. Client, use case và phần thiếu trong ER

### 3.1 Client và use case

```markdown
| Client | Ai dùng | Cập nhật được ngay không | Ghi chú |
|---|---|---|---|
| Web quản trị | Nhân viên | Có, deploy cùng backend | |
| App mobile | Khách hàng | Không, bản cũ còn chạy nhiều tháng | Tương thích ngược nghiêm ngặt |
| Đối tác | Hệ thống ngoài | Không kiểm soát được | Cần tài liệu, giới hạn tải riêng |

| Mã | Use case | Vai trò | Dữ liệu cần thấy | Hành động | BR |
|---|---|---|---|---|---|
| UC-01 | Khách xem và hủy đơn của mình | USER | Mã, ngày, trạng thái, tổng tiền | Hủy | BR-011, BR-014 |
```

Có bản vẽ màn hình thì đọc từng màn hình: mỗi field hiển thị, bộ lọc và nút bấm phải ứng với một field hoặc endpoint. Chưa có thì hỏi luồng thao tác chính, không tự tưởng tượng màn hình.

### 3.2 Khi ER thiếu dữ liệu

**CẤM** tự thêm field không có nguồn. Ghi yêu cầu vào `changes.md` và chờ ER được cập nhật:

```markdown
## ER-REQ-002: Lý do hủy đơn
- Cần cho: UC-01, POST /api/v1/orders/{id}/cancel | BR: BR-014
- Thiếu: nơi lưu lý do hủy | Mức: BLOCKER (X1)
- Đề xuất: order_status_histories.reason
```

Phần không bị ảnh hưởng vẫn được làm tiếp.

## 4. Chốt yêu cầu theo nhóm

Bảng nhóm A đến O và mẫu ma trận quyền nằm ở mục 2.5 của `AGENTS.md`. Dưới đây là câu hỏi hay bị bỏ sót và mặc định AI đề xuất. Mặc định chỉ có hiệu lực khi chủ dự án đồng ý.

| Nhóm | Câu hỏi quan trọng | Đề xuất mặc định |
|---|---|---|
| A. CRUD | Field nào được sửa sau khi tạo? Sau khi chốt thì sao? Hai người cùng sửa thì sao? | Báo xung đột 409, không ghi đè |
| B. Phân quyền | Quyền theo role hay theo từng chức năng? Khách có tự tạo role không? Ai được ủy quyền thay ai? | Role cố định; phạm vi `ALL`, `TEAM`, `OWN` |
| C. Tìm kiếm | Lọc nào dùng hằng ngày? Tìm có dấu/không dấu? | Lọc theo trạng thái, khoảng ngày; `q` cho mã và tên |
| D. Hành động | Điều kiện, ai làm, làm lại hai lần thì sao, có hoàn tác không? | Endpoint riêng cho từng hành động |
| E. Dashboard | Công thức, mốc thời gian, dữ liệu được trễ bao lâu? | Mỗi nhóm chỉ số một endpoint |
| F. Report | Ai xem, theo chiều nào, số đã chốt có được đổi không? | Phân trang, có dòng tổng |
| G. Thông báo | Sự kiện nào, gửi ai, có gộp nhiều thông báo không? | In-app; email cho việc cần xử lý |
| H. Job | Ai biết khi job lỗi? Có cần chạy tay không? | Cảnh báo khi lỗi; không có API chạy tay |
| I. File, import | Lỗi một dòng thì bỏ cả file hay chỉ dòng đó? | Kiểm tra cả file trước, trả danh sách lỗi theo dòng |
| J. Audit | Ai được xem nhật ký? | Chỉ ADMIN, chỉ đọc |
| K. Tích hợp | Hệ thống kia chậm hoặc lỗi thì người dùng thấy gì? | Xử lý nền, trả trạng thái |
| L. Realtime | Trễ vài giây có chấp nhận được không? | Hỏi lại định kỳ; SSE khi thật cần |
| M. Multi-tenant | Một người thuộc nhiều khách hàng không? | Lấy tenant từ token, không từ request |
| N. Tải | Giờ cao điểm bao nhiêu người? | Đo trước khi tối ưu |
| O. Template | Ai được xuất, xuất lại chứng từ cũ thế nào? | Theo mục 2.9 của `AGENTS.md` |

## 5. Danh mục endpoint

```markdown
| Mã | Endpoint | Việc | UC, BR | Quyền | Feature | Client | Biến động |
|---|---|---|---|---|---|---|---|
| API-010 | GET /api/v1/orders | Danh sách đơn | UC-01 | ADMIN ALL, MANAGER TEAM, USER OWN | order | Web, App | Thấp |
| API-014 | POST /api/v1/orders/{id}/cancel | Hủy đơn | UC-01, BR-014 | ADMIN ALL, MANAGER TEAM, USER OWN | order | Web, App | Cao |
```

Cột Biến động dùng mức Thấp, Trung bình, Cao của `ER-AGENT.md` mục 4.1, theo mức cao nhất của các BR liên quan.

### 5.1 Quy tắc chung

URL, status, `ApiResponse`, `ProblemDetail` và phân trang theo mục 7 của `AGENTS.md`. Bổ sung:

| Việc | Quy ước |
|---|---|
| Tạo | `POST /orders` |
| Danh sách / chi tiết | `GET /orders` / `GET /orders/{id}` |
| Sửa | `PUT /orders/{id}`: gửi đủ các field được phép sửa. Không dùng `PATCH` |
| Hành động nghiệp vụ | `POST /orders/{id}/cancel`. **CẤM** đổi `status` qua `PUT` |
| Dữ liệu con | `GET /orders/{id}/items`, tối đa 2 cấp. Con có vòng đời riêng thì là tài nguyên riêng |
| Dữ liệu của chính mình | Cùng endpoint, server lọc theo phạm vi. Hồ sơ cá nhân: `/users/me` |
| Lọc | `?status=PENDING&status=PAID&createdFrom=...&createdTo=...`, khoảng `[from, to)` |
| Tìm, sắp xếp, trang | `?q=...&sort=createdAt,desc&page=0&size=20` |
| Việc chạy lâu | 202 + ID; `GET` trạng thái: `PENDING`, `RUNNING`, `SUCCEEDED`, `FAILED` |

- Không đưa dữ liệu cá nhân, token vào URL.
- Không tạo endpoint riêng theo role (`/admin/orders`, `/manager/orders`) nếu chỉ khác phạm vi dữ liệu.
- Không gộp nhiều việc không liên quan vào một endpoint nhận `type` hoặc `action`.

## 6. Hợp đồng chi tiết: `openapi.yaml`

- OpenAPI 3.1. Một file cho SMALL; LARGE mỗi service một file trong `contracts/`.
- Mô tả bằng tiếng Việt; tên field, schema và `operationId` bằng tiếng Anh.
- Mỗi operation có: `operationId`, `summary`, `tags` (tên feature), `security`, mọi response có thể xảy ra, ví dụ thành công và lỗi.
- Mở rộng bắt buộc: `x-api-id`, `x-requirements`, `x-permissions`.
- Tên schema trùng tên DTO ở `AGENTS.md`: `CreateOrderRequest`, `OrderResponse`, `OrderSummaryResponse`.

### 6.1 Quy tắc request và response

- **Request chỉ chứa thứ người dùng thực sự nhập.** Giá, tổng tiền, trạng thái, người tạo, tenant do server xác định.
- Mỗi field có kiểu, bắt buộc hay không, giới hạn độ dài/khoảng giá trị, và ví dụ.
- Danh sách dùng `XxxSummaryResponse` gọn; chi tiết dùng `XxxResponse`.
- API có `PUT`: response chi tiết trả `version`, request `PUT` gửi lại `version`. Lệch thì trả 409.
- Tạo giao dịch tiền, đơn hàng, hoặc client có thể gửi lại do mất mạng: header `Idempotency-Key`. Cùng key, cùng nội dung thì trả lại kết quả cũ; cùng key khác nội dung thì trả 409. Cần nơi lưu key, nếu ER chưa có thì tạo `ER-REQ`.
- Field có thể không có giá trị phải ghi rõ khi nào không có.
- Dữ liệu nhạy cảm chỉ trả cho role cần, mặc định che bớt.

### 6.2 Mẫu

```yaml
openapi: 3.1.0
info:
  title: Shop API
  version: 1.0.0
servers:
  - url: https://api.example.com
security:
  - bearerAuth: []
tags:
  - name: order
paths:
  /api/v1/orders/{id}/cancel:
    post:
      operationId: cancelOrder
      summary: Hủy đơn hàng
      tags: [order]
      x-api-id: API-014
      x-requirements: [BR-014]
      x-permissions: { ADMIN: ALL, MANAGER: TEAM, USER: OWN }
      parameters:
        - name: id
          in: path
          required: true
          schema: { type: string, format: uuid }
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/CancelOrderRequest' }
            example: { reason: Khách đổi ý }
      responses:
        '200':
          description: Đơn đã được hủy
          content:
            application/json:
              schema: { $ref: '#/components/schemas/ApiResponseOrderResponse' }
        '400': { $ref: '#/components/responses/Problem' }
        '401': { $ref: '#/components/responses/Problem' }
        '403': { $ref: '#/components/responses/Problem' }
        '404': { $ref: '#/components/responses/Problem' }
        '409': { $ref: '#/components/responses/Problem' }
components:
  securitySchemes:
    bearerAuth: { type: http, scheme: bearer, bearerFormat: JWT }
  responses:
    Problem:
      description: Lỗi theo RFC 9457, xem errorCode
      content:
        application/problem+json:
          schema: { $ref: '#/components/schemas/ProblemDetail' }
          example:
            type: about:blank
            title: Conflict
            status: 409
            detail: Đơn hàng không còn ở trạng thái được phép hủy
            instance: /api/v1/orders/0197a1b2-0000-7000-8000-000000000001/cancel
            errorCode: ORDER_CANNOT_BE_CANCELLED
            traceId: 4bf92f3577b34da6a3ce929d0e0e4736
  schemas:
    CancelOrderRequest:
      type: object
      required: [reason]
      properties:
        reason: { type: string, minLength: 1, maxLength: 500 }
    OrderResponse:
      type: object
      required: [id, code, status, totalAmount, allowedActions, version]
      properties:
        id: { type: string, format: uuid }
        code: { type: string }
        status:
          type: string
          description: Client phải xử lý được giá trị chưa biết
          examples: [PENDING]
        totalAmount: { type: number }
        allowedActions:
          type: array
          description: Hành động người đang đăng nhập được làm trên đơn này
          items: { type: string }
        version: { type: integer, format: int64 }
    ApiResponseOrderResponse:
      type: object
      required: [data]
      properties:
        data: { $ref: '#/components/schemas/OrderResponse' }
    ProblemDetail:
      type: object
      required: [type, title, status, errorCode]
      properties:
        type: { type: string }
        title: { type: string }
        status: { type: integer }
        detail: { type: string }
        instance: { type: string }
        errorCode: { type: string }
        traceId: { type: string }
        errors:
          type: array
          items:
            type: object
            required: [field, message]
            properties:
              field: { type: string }
              message: { type: string }
```

### 6.3 Đặc tả hành động

OpenAPI không diễn tả được quy tắc nghiệp vụ. Mỗi endpoint thay đổi dữ liệu ngoài CRUD đơn giản cần thêm phần này trong `api-requirements.md`:

```markdown
### API-014 Hủy đơn
- Điều kiện: status = PENDING; USER chỉ hủy đơn của mình (BR-014)
- Thay đổi dữ liệu: orders.status → CANCELLED; thêm order_status_histories
- Tác động khác: phát event OrderCancelled → thông báo cho MANAGER (BR-018)
- Gọi lại lần hai: 409 ORDER_CANNOT_BE_CANCELLED | Audit: có

| errorCode | Status | Khi nào | Client nên làm gì |
|---|---|---|---|
| ORDER_NOT_FOUND | 404 | Không tồn tại hoặc ngoài phạm vi dữ liệu | Quay về danh sách |
| ORDER_CANNOT_BE_CANCELLED | 409 | Không còn PENDING | Tải lại đơn |
```

### 6.4 Đặc tả chỉ số và báo cáo

```markdown
| Chỉ số | Công thức theo ER | Mốc thời gian, múi giờ | Bộ lọc | Độ trễ | Phạm vi |
|---|---|---|---|---|---|
| Doanh thu | sum(orders.total_amount) với status = COMPLETED | orders.completed_at, Asia/Ho_Chi_Minh | Đơn vị | 5 phút | MANAGER: TEAM |
```

Hai màn hình dùng chung tên chỉ số thì phải chung công thức. Khác công thức thì đặt tên khác.

## 7. Thiết kế để API chịu được thay đổi

### 7.1 Các mẫu

| Mã | Tình huống hay đổi | Cách thiết kế |
|---|---|---|
| T1 | Điều kiện được duyệt, hủy, sửa | Response trả `allowedActions`. Client ẩn/hiện nút theo đó, không tự viết lại quy tắc. Server **vẫn** kiểm tra khi gọi |
| T2 | Danh mục (mức L1) | `GET /expense-categories`. Client không viết cứng danh sách |
| T3 | Giá, thuế, ngưỡng (mức L2) | Server tính và trả kết quả. Cần xem trước thì có `POST /orders/quote`. Quản trị bằng API chính sách có `validFrom` |
| T4 | Quy trình duyệt (mức L3) | Hành động chung `approve`, `reject`; response trả bước hiện tại. Không tạo endpoint theo cấp duyệt |
| T5 | Trường tùy biến (mức L4) | `customFields` dạng object + API trả định nghĩa trường |
| T6 | Tham chiếu sẽ cần thêm thông tin | Trả object `customer: { id, name }` thay cho chuỗi `customerName` |
| T7 | Giá trị đơn có thể thành danh sách (mẫu P5 của ER) | Trả mảng ngay từ đầu khi có bằng chứng sẽ thành nhiều |
| T8 | Dashboard thêm bớt khối | Mỗi nhóm chỉ số một endpoint, không gộp tất cả vào một |
| T9 | Thêm trạng thái mới | Kiểu `string`, tài liệu ghi rõ client phải xử lý giá trị chưa biết. Cần hiển thị thì trả thêm `statusLabel` |
| T10 | Bảng trong database thay đổi | DTO theo nghĩa nghiệp vụ, không theo tên bảng/cột |

Chỉ áp dụng khi có BR hoặc dòng biến động tương ứng. **CẤM** endpoint vạn năng kiểu `/query`, `/execute`, hoặc request/response `Map` không có schema để tránh phải thiết kế.

### 7.2 Thay đổi nào làm hỏng client

| Không làm hỏng | **Làm hỏng** |
|---|---|
| Thêm endpoint | Xóa, đổi tên endpoint hoặc field |
| Thêm field vào response | Đổi kiểu, đơn vị, định dạng hoặc ý nghĩa field |
| Thêm field **không bắt buộc** vào request | Thêm field bắt buộc, siết validate |
| Nới lỏng validate | Đổi status hoặc `errorCode` của tình huống đã có |
| Thêm giá trị trạng thái, nếu client đã xử lý giá trị chưa biết | Thêm giá trị trạng thái, nếu client chưa xử lý |
| | Siết quyền, đổi giá trị hoặc sắp xếp mặc định |

### 7.3 Khi buộc phải làm hỏng

1. Ưu tiên thêm field hoặc endpoint mới chạy song song với cái cũ.
2. Không song song được thì tạo `/api/v2` **chỉ cho tài nguyên bị ảnh hưởng**.
3. Đánh dấu cũ: `deprecated: true` trong OpenAPI, header `Deprecation` và `Sunset`, hướng dẫn chuyển đổi.
4. Theo dõi client nào còn gọi. Chỉ xóa khi hết hạn đã thống nhất **và** không còn ai gọi.

Client duy nhất là web deploy cùng backend: được đổi trực tiếp nếu chủ dự án đồng ý và hai bên phát hành cùng lúc.

## 8. Thử thách trước khi bàn giao

Ghi kết quả vào `api-self-check.md`.

### 8.1 Thay đổi

| Loại | Ý nghĩa với API |
|---|---|
| **A** | Hợp đồng không đổi |
| **B** | Chỉ thêm, client cũ vẫn chạy |
| **C** | Làm hỏng client, cần chạy song song hoặc v2 |
| **D** | Thiết kế lại nhóm tài nguyên |

Thử với mọi kịch bản trong `er-self-check.md`, cộng thêm: đổi điều kiện một hành động; thêm role; thêm trạng thái; thêm cột báo cáo; một quan hệ "một" thành "nhiều"; thêm client mobile hoặc đối tác.

Kịch bản **Cao** phải là A hoặc B, nếu không thì sửa thiết kế hoặc chủ dự án chấp nhận bằng văn bản. **Trung bình** rơi vào C, D thì hỏi để xác định lại khả năng. **Thấp** chỉ ghi vào giới hạn đã biết.

### 8.2 Lạm dụng

Với từng endpoint, trả lời: hệ thống phản ứng thế nào khi

1. Đổi `id` trên URL sang bản ghi của người khác hoặc đơn vị khác?
2. Gửi thêm field không được phép (`role`, `status`, `price`, `ownerId`)?
3. Gọi thẳng hành động khi trạng thái không cho phép, hoặc khi nút đã bị ẩn?
4. Bấm hai lần, gửi lại do mất mạng, hai người cùng sửa?
5. Lọc, sort, tìm kiếm hoặc xuất file để lấy dữ liệu ngoài phạm vi?
6. Gọi liên tục (đăng nhập, gửi OTP, xuất file, tìm kiếm)?
7. Summary/report làm lộ số liệu của đơn vị khác?

Không trả lời được là lỗi AS tương ứng.

## 9. Tự kiểm tra

Chạy X1 đến X10 ở mục 2.6 của `AGENTS.md` và toàn bộ bảng dưới. Mức BLOCKER, MAJOR, MINOR, cách ghi bằng chứng và mẫu bảng lỗi theo mục 2.3, 2.4 của `AGENTS.md`.

| Mã | Kiểm tra | Mức |
|---|---|---|
| AC1 | Mọi BR `ACTIVE` cần API có endpoint; mọi endpoint có BR và use case | BLOCKER |
| AC2 | Mọi nhóm A đến O đã chốt; ma trận quyền không có ô trống | BLOCKER |
| AC3 | Mọi field request có kiểu, bắt buộc hay không, giới hạn | MAJOR |
| AC4 | Mọi field response có nguồn trong ER hoặc công thức | BLOCKER |
| AC5 | Mỗi endpoint liệt kê đủ lỗi có thể xảy ra kèm `errorCode` | MAJOR |
| AC6 | Hành động có điều kiện, thay đổi dữ liệu, tác động khác, cách xử lý gọi lại | BLOCKER |
| AC7 | Bảng cấu hình L1 đến L4 trong ER có API quản trị, hoặc ghi rõ cách sửa khác | MAJOR |
| AN1 | Tên, URL, status, phân trang, định dạng đúng mục 7 của `AGENTS.md` và 5.1 | MAJOR |
| AN2 | Cùng một khái niệm có cùng tên field và cùng kiểu ở mọi endpoint, khớp bảng thuật ngữ | MAJOR |
| AN3 | Không có hai endpoint làm cùng một việc | MINOR |
| AN4 | Ma trận quyền, `x-permissions` và danh mục endpoint giống nhau | BLOCKER |
| AN5 | `openapi.yaml` hợp lệ và khớp `api-requirements.md` | BLOCKER |
| AS1 | Mỗi endpoint có quyền và phạm vi dữ liệu, hoặc ghi rõ là public kèm lý do | BLOCKER |
| AS2 | Request không nhận field mà server phải tự xác định | BLOCKER |
| AS3 | Dữ liệu nhạy cảm (mã C11) không trả thừa | MAJOR |
| AS4 | Có xử lý gửi lặp và sửa đồng thời ở nơi cần | MAJOR |
| AS5 | Endpoint dễ bị lạm dụng hoặc tốn tài nguyên có giới hạn | MAJOR |
| AF1 | BR biến động Cao không buộc client phải biết quy tắc | MAJOR |
| AF2 | Mẫu linh hoạt ở mục 7.1 có bằng chứng biến động | MAJOR |
| AF3 | Thay đổi so với phiên bản trước không làm hỏng client, hoặc đã theo mục 7.3 | BLOCKER |

**Quy ước quyền:** role không được dùng chức năng thì 403. Role được dùng nhưng bản ghi ngoài phạm vi dữ liệu thì 404, để không lộ bản ghi đó tồn tại.

## 10. Khi yêu cầu thay đổi

1. Dùng chung mã `CR-xxx` trong `changes.md`. Thay đổi có đụng tới dữ liệu thì `ER-AGENT.md` xử lý trước.
2. Hỏi nếu khách chưa nói: áp dụng từ khi nào, bản ghi cũ và đang xử lý dở theo quy tắc nào, client nào bị ảnh hưởng.
3. Lập bảng ảnh hưởng, xếp loại A, B, C hoặc D và chờ duyệt:

```markdown
## CR-005 (phần API): Cho phép hủy cả đơn đã thanh toán
- Loại: A | Phiên bản API: giữ 1.2.0

| Endpoint | Thay đổi hợp đồng | Client bị ảnh hưởng | Việc cần làm |
|---|---|---|---|
| API-014 cancel | Không, chỉ đổi điều kiện | Không, dùng allowedActions | Sửa đặc tả hành động, test |
```

4. Cập nhật `api-requirements.md`, `openapi.yaml`, chạy lại mục 8 và 9 cho phần bị ảnh hưởng.
5. Tăng `info.version`: loại C, D tăng MAJOR; loại B tăng MINOR; chỉ sửa mô tả tăng PATCH; loại A giữ nguyên.
6. So sánh `openapi.yaml` mới với bản đang chạy bằng công cụ phát hiện thay đổi phá vỡ (ví dụ `oasdiff`). Không chạy được thì so bằng bảng 7.2 và nói rõ là so thủ công.

## 11. Báo cáo bàn giao

```markdown
# Bàn giao API v1.0.0, {ngày}, theo ER v1.0.0
- Endpoint: 38 | Use case: 21 | Role: 3 | BR được phủ: 42/42
- Tự kiểm tra: BLOCKER 0, MAJOR 1, MINOR 3
- Thử thách: 11/11 kịch bản Cao thuộc loại A hoặc B

## Cần chủ dự án quyết định
## Giả định đang dùng (chưa xác nhận)
## ER-REQ còn mở
## Giới hạn đã biết: thay đổi nào sẽ làm hỏng client
```

Sau khi chủ dự án xác nhận, agent phát triển tiếp nhận từ mục 2.1 của `AGENTS.md` và **đánh giá độc lập**.

## 12. CẤM

- Sinh CRUD cho mọi bảng rồi coi là xong.
- Ghi "tùy role" hoặc "theo quy định" thay cho quyền cụ thể.
- Trả thông báo lỗi chung chung không có `errorCode`.
- Để client tự tính tiền, tự quyết định quyền hoặc tự suy ra luồng trạng thái.
- Sửa hợp đồng đã công bố mà không có CR.
- Nói "API đã linh hoạt" hoặc "đã an toàn" mà không có kết quả ở mục 8.
