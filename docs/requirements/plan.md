# Kế hoạch, 23/12/2026 (đã duyệt)

Loại dự án: LARGE. Package gốc: `com.library`. Java 25, Spring Boot 4.2.x, Spring Cloud 2026.0.x. Đầu vào: PASS, không có phương án tạm.

Theo mục 1.2 của AGENTS.md, duyệt kế hoạch này là duyệt cả schema trong `er-model.md`, API trong `contracts/` và dependency dưới đây.

## Cấu trúc: monorepo

```text
library-management/
├── gateway/                    Spring Cloud Gateway: định tuyến, rate limit, kiểm tra token
├── services/{catalog,member,inventory,circulation,fine,notification}-service/
├── contracts/                  OpenAPI và schema sự kiện
├── deploy/                     Keycloak realm, Prometheus, Grafana, Fluent Bit, script deploy và rollback
├── postman/
├── compose.yaml                hạ tầng và ứng dụng
├── compose.monitoring.yaml     Prometheus, Alertmanager, Grafana
├── compose.logging.yaml        Fluent Bit, Elasticsearch, Kibana
└── .github/workflows/
```

Chọn monorepo vì một người phát triển và các hợp đồng thay đổi cùng nhau. Mỗi service vẫn có Gradle Wrapper, build, image và database riêng.

## Thứ tự làm

| Bước | Nội dung | Xong khi |
|---|---|---|
| 1 | catalog-service đầy đủ, làm mẫu cho các service khác | `./gradlew check` pass |
| 2 | member-service, inventory-service | check pass |
| 3 | circulation-service: mượn, trả, gia hạn, outbox, job | check pass, có test hai người cùng mượn bản sao cuối |
| 4 | fine-service, notification-service | check pass, có test nhận trùng sự kiện |
| 5 | gateway, Keycloak, Compose | Luồng mượn, gia hạn, trả trễ chạy thật qua gateway |
| 6 | Monitoring, cảnh báo service down, log EFK với Correlation ID | Truy được một request trên Kibana |
| 7 | GitHub Actions: check, Trivy, GHCR, deploy, smoke test, rollback | Cú pháp workflow hợp lệ; chạy thật cần repository và server |
| 8 | README, sơ đồ, Postman, ADR | Clone về làm theo được |

## Dependency

- Service: webmvc, validation, data-jpa, flyway, security-oauth2-resource-server, actuator, opentelemetry, micrometer-registry-prometheus, springdoc-openapi, MapStruct, Lombok, driver PostgreSQL.
- Chỉ nơi cần: kafka (circulation, inventory, fine, notification); security-oauth2-client và circuitbreaker-resilience4j (circulation, inventory).
- Gateway: spring-cloud-starter-gateway, circuitbreaker-resilience4j, Redis cho rate limit.
- Test và chất lượng: JUnit, Mockito, AssertJ, Awaitility, Testcontainers, ArchUnit, Spotless, JaCoCo.
- Hạ tầng: PostgreSQL 18, Kafka, Keycloak, Redis, Prometheus, Alertmanager, Grafana, Fluent Bit, Elasticsearch, Kibana.

## Bảng truy vết

| Yêu cầu | Entity | Service | Endpoint / job | Role | Migration | Test |
|---|---|---|---|---|---|---|
| BR-001, 004, 005 Đầu sách, tìm kiếm | books, books_authors, books_categories | catalog | API-001 đến 006 | ADMIN, LIBRARIAN; xem: tất cả | create_catalog_tables | BookControllerIT |
| BR-002 Tác giả | authors | catalog | API-007 đến 011 | như trên | create_catalog_tables | AuthorControllerIT |
| BR-003 Thể loại | categories | catalog | API-012 đến 015 | như trên | create_catalog_tables | CategoryControllerIT |
| BR-006 đến 008 Độc giả, thẻ | members | member | API-016 đến 023 | ADMIN, LIBRARIAN; MEMBER: của mình | create_members_table | MemberControllerIT |
| BR-010 đến 012 Bản sao | book_copies | inventory | API-024 đến 030 | ADMIN, LIBRARIAN; khả dụng: tất cả | create_inventory_tables | BookCopyControllerIT |
| BR-013, 014 Không mượn vượt, không cấp trùng | copy_reservations | inventory | API-031 | SERVICE | create_inventory_tables | CopyReservationConcurrencyIT |
| BR-009, 015, 016, 020, 031 Mượn | loans, idempotency_keys | circulation | API-032 đến 034; job đối soát | ADMIN, LIBRARIAN | create_circulation_tables | LoanControllerIT |
| BR-017 Trả | loans, outbox_events, processed_messages | circulation, inventory | API-035; topic returned | ADMIN, LIBRARIAN | create_circulation_tables | LoanReturnIT |
| BR-018, 019, 021, 030 Gia hạn, hạn trả | loans, loan_renewals | circulation | API-036, 037 | ADMIN, LIBRARIAN; MEMBER: của mình | create_circulation_tables | LoanRenewalIT |
| BR-022 đến 025 Phạt | fine_policies, fines | fine | API-038 đến 041; topic returned | Đặt giá: ADMIN | create_fine_tables | FineCalculationIT |
| BR-026 đến 028 Thông báo | notifications | notification | API-042, 043; job nhắc hạn 08:00; topic due-soon, overdue | Của mình | create_notifications_table | NotificationIT |
| BR-029 Vai trò | members.user_id | tất cả | Keycloak realm | tất cả | - | Test 401, 403 ở mỗi endpoint |
| BR-032 Database riêng, message broker | outbox_events, processed_messages | tất cả | Job gửi outbox | - | theo từng service | OutboxPublisherIT |

## Cần từ chủ dự án ở bước 7

- Repository GitHub để chạy CI/CD và lưu image.
- Linux server có Docker để deploy thật. Địa chỉ và khóa SSH lưu trong GitHub Secrets, không gửi vào đây.
- Chạy đủ mọi thành phần, gồm Elasticsearch, ước tính ban đầu cần 12 đến 16 GB RAM. Đo thật ở bước 6: khoảng 6,5 GB, xem README.
