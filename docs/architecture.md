# Kiến trúc

## Các thành phần

```mermaid
flowchart LR
    client([Trình duyệt, Postman]) -->|đăng nhập| kc[Keycloak]
    client -->|token| gw[Gateway<br/>kiểm tra token, giới hạn tần suất]
    gw --- redis[(Redis)]
    gw --> cat[catalog-service] --> catdb[(catalog)]
    gw --> mem[member-service] --> memdb[(member)]
    gw --> inv[inventory-service] --> invdb[(inventory)]
    gw --> cir[circulation-service] --> cirdb[(circulation)]
    gw --> fin[fine-service] --> findb[(fine)]
    gw --> noti[notification-service] --> notidb[(notification)]
    cir -->|HTTP| cat
    cir -->|HTTP| mem
    cir -->|HTTP: giữ bản sao| inv
    inv -->|HTTP| cat
    cir ==>|sự kiện| kafka{{Kafka}}
    kafka ==>|đã trả| inv
    kafka ==>|đã trả| fin
    kafka ==>|sắp hạn, quá hạn| noti
```

| Service | Việc | Dữ liệu |
|---|---|---|
| gateway | Cửa vào duy nhất. Không chứa nghiệp vụ | Bộ đếm trong Redis |
| catalog-service | Đầu sách, tác giả, thể loại, tìm kiếm | books, authors, categories |
| member-service | Độc giả và thẻ thư viện | members |
| inventory-service | Bản sao vật lý, giữ và nhả bản sao | book_copies, copy_reservations |
| circulation-service | Mượn, trả, gia hạn, nhắc hạn | loans, loan_renewals, outbox_events |
| fine-service | Đơn giá và khoản phạt trả trễ | fine_policies, fines |
| notification-service | Thông báo trong ứng dụng | notifications |

Mỗi service có một PostgreSQL riêng. Không service nào đọc database của service khác. Cả gateway và từng service đều kiểm tra token; quyền theo vai trò được kiểm tra ở lớp Service.

## Mượn sách

```mermaid
sequenceDiagram
    actor L as Thủ thư
    participant C as circulation
    participant M as member
    participant B as catalog
    participant I as inventory
    L->>C: POST /loans (Idempotency-Key)
    C->>M: Thẻ còn hiệu lực?
    C->>B: Đầu sách còn cho mượn?
    C->>C: Lưu phiếu PENDING
    C->>I: Giữ một bản sao cho phiếu này
    alt Còn bản sao
        I-->>C: Bản sao đã giữ
        C->>C: BORROWED, hạn trả sau 14 ngày
        C-->>L: 201
    else Hết bản sao
        I-->>C: NO_COPY_AVAILABLE
        C->>C: REJECTED
        C-->>L: 422
    end
    Note over C,I: Mất kết nối giữa chừng thì phiếu vẫn PENDING.<br/>Job đối soát hỏi lại; giữ bản sao cho cùng một phiếu nhiều lần chỉ có tác dụng một lần.
```

Hai người cùng mượn bản sao cuối: inventory-service khóa dòng bản sao trong database nên chỉ một người giữ được.

## Trả trễ

```mermaid
sequenceDiagram
    actor L as Thủ thư
    participant C as circulation
    participant K as Kafka
    participant I as inventory
    participant F as fine
    L->>C: POST /loans/{id}/return
    C->>C: RETURNED và ghi outbox, cùng transaction
    C-->>L: 200
    C->>K: circulation.loan.returned.v1
    K->>I: Bản sao AVAILABLE
    K->>F: Trễ thì ghi khoản phạt: số ngày × đơn giá
```

## Giám sát và log

```mermaid
flowchart LR
    app[7 ứng dụng] -->|số liệu, 15 giây một lần| prom[Prometheus] --> graf[Grafana]
    prom --> am[Alertmanager]
    app -->|log JSON| docker[File log của Docker] --> fb[Fluent Bit] --> es[(Elasticsearch)] --> kib[Kibana]
```

Gateway gắn `X-Correlation-Id` cho mỗi yêu cầu. Giá trị này đi theo lời gọi HTTP và cả sự kiện Kafka, nên một lần tìm trong Kibana thấy toàn bộ đường đi.

## CI/CD

```mermaid
flowchart LR
    pr[Pull request] --> check[Test, định dạng, kiến trúc, độ phủ] --> scan[Build và quét image]
    main[Merge vào main] --> check
    scan -->|chỉ main| push[GHCR, tag là SHA] --> stg[Deploy staging] --> smoke{Smoke test}
    smoke -->|đạt| done([Xong])
    smoke -->|hỏng| back[Tự quay về bản trước]
    tag[Tag v1.2.3] --> ok[Người duyệt bấm Approve] --> prod[Deploy production, đúng image đã qua staging]
```
