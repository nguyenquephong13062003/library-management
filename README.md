# Hệ thống quản lý thư viện

Quản lý đầu sách, độc giả, bản sao, mượn, trả, gia hạn, phạt trả trễ và nhắc hạn. Gồm 6 microservice Spring Boot sau một API Gateway, kèm CI/CD, giám sát và log tập trung.

[Kiến trúc và luồng nghiệp vụ](docs/architecture.md) · [Kịch bản demo](docs/demo.md) · [Yêu cầu và thiết kế](docs/requirements) · [Quyết định kỹ thuật](docs/adr) · [OpenAPI](contracts) · [Postman](postman)

## Chạy trên Linux

Cần Docker Engine 25 và Compose 2.24 trở lên, và RAM trống khoảng 8 GB (hoặc 5 GB nếu bỏ phần log). Không cần cài Java.

```bash
deploy/scripts/init-env.sh                 # tạo .env với mật khẩu ngẫu nhiên
docker compose build                       # lần đầu mất vài phút
docker compose up -d --wait
deploy/scripts/smoke-test.sh               # mọi dòng phải là "ok"
deploy/scripts/demo-flow.sh                # chạy thử cả luồng, cần jq
```

Máy ít RAM: xóa `:compose.logging.yaml` khỏi `COMPOSE_FILE` trong `.env`. Elasticsearch và Kibana dùng nhiều bộ nhớ nhất.

| Địa chỉ | Là gì | Đăng nhập |
|---|---|---|
| http://localhost:8080/api/v1 | API qua gateway | Token của Keycloak |
| http://localhost:8180 | Keycloak | `KEYCLOAK_ADMIN_USERNAME`, `KEYCLOAK_ADMIN_PASSWORD` |
| http://localhost:3001 | Grafana | `admin`, `GRAFANA_ADMIN_PASSWORD` |
| http://localhost:9090, http://localhost:9093 | Prometheus, Alertmanager | Không |
| http://localhost:5601 | Kibana | Không |

Mật khẩu nằm trong `.env`. Tài khoản demo dùng chung `DEMO_USER_PASSWORD`: `admin1` (quản trị), `librarian1` (thủ thư), `reader1` và `reader2` (độc giả).

Mọi cổng chỉ mở trên chính máy đó. Muốn mở ra ngoài, đặt một reverse proxy có TLS phía trước gateway và Keycloak, và sửa `KEYCLOAK_PUBLIC_URL`. Prometheus, Alertmanager và Kibana không có đăng nhập nên đừng mở; dùng SSH tunnel: `ssh -L 5601:localhost:5601 user@server`.

## Phát triển một service

Cần JDK 25 và Docker (test tự chạy PostgreSQL và Kafka bằng Testcontainers).

```bash
cd services/fine-service
./gradlew check            # test, định dạng, luật kiến trúc, độ phủ
./gradlew spotlessApply    # tự định dạng code
```

Chạy service ngoài Docker, ví dụ fine-service:

```bash
docker compose -f compose.yaml -f compose.dev.yaml up -d --wait fine-db kafka keycloak
export DB_URL=jdbc:postgresql://localhost:5435/fine
export DB_PASSWORD="$(sed -n 's/^FINE_DB_PASSWORD=//p' .env)"
cd services/fine-service && SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

Cổng: catalog 8101, member 8102, inventory 8103, circulation 8104, fine 8105, notification 8106. Cổng database trên máy nằm trong `compose.dev.yaml`. inventory-service và circulation-service cần thêm `SERVICE_CLIENT_SECRET`, lấy từ `INVENTORY_CLIENT_SECRET` và `CIRCULATION_CLIENT_SECRET`. Mô tả OpenAPI của service đang chạy ở `/v3/api-docs`, tắt ở môi trường prod.

Trước khi viết code, đọc [AGENTS.md](AGENTS.md). Đổi API thì sửa `contracts/` trước; `ContractIT` sẽ báo lỗi nếu code khác hợp đồng.

## Quy tắc nghiệp vụ

- Mượn tối đa 5 cuốn cùng lúc, mỗi lần 14 ngày. Gia hạn tối đa 2 lần, mỗi lần 7 ngày, không gia hạn khi đã quá hạn.
- Trả trễ bị phạt theo số ngày trễ nhân đơn giá, ban đầu 5.000 đồng mỗi ngày. Hệ thống chỉ ghi nhận khoản phạt, không thu tiền.
- Nhắc trước hạn 2 ngày và khi quá hạn, chạy lúc 08:00 giờ Việt Nam.

## CI/CD

| Workflow | Chạy khi | Việc |
|---|---|---|
| `ci.yml` | Mỗi pull request | Test, định dạng, kiến trúc, độ phủ, quét secret, kiểm tra hợp đồng và cảnh báo, build và quét image. Báo cáo test được giữ 30 ngày |
| `delivery.yml` | Merge vào `main` | Như trên, đẩy image tag SHA lên GHCR, deploy staging, smoke test |
| `release.yml` | Tag `v*.*.*` | Deploy production sau khi có người duyệt, dùng lại image đã qua staging |
| `rollback.yml` | Bấm tay | Chạy lại một SHA cũ |

Pipeline chặn lỗ hổng HIGH và CRITICAL đã có bản vá. Deploy hỏng hoặc smoke test không đạt thì `deploy.sh` tự quay về bản trước. Migration phải chạy được với cả bản ứng dụng ngay trước đó, vì rollback không quay lùi database.

### Cài đặt một lần

1. Trên GitHub, bật branch protection cho `main`: bắt buộc pull request và các check của `CI`.
2. Tạo environment `staging` và `production`. Với `production`, thêm *Required reviewers*.
3. Ở mỗi environment, thêm secret `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_SSH_KEY`, và `DEPLOY_KNOWN_HOSTS` (kết quả của `ssh-keyscan <host>`, đã đối chiếu với server).
4. Trên server: cài Docker, tạo thư mục `/opt/library-management` thuộc về user deploy (đổi được bằng biến `DEPLOY_PATH`). Chép `.env.example` và `deploy/scripts/init-env.sh` vào đúng chỗ rồi chạy `init-env.sh`.
5. Tạo repository variable `DEPLOY_ENABLED` bằng `true`. Trước đó, `delivery.yml` chỉ build và đẩy image.

## Cảnh báo

`ServiceDown`, `HighErrorRate` (trên 5% lỗi 5xx), `HighLatency` (p95 trên 1 giây), `DeadLetters` (sự kiện không xử lý được), `OutboxStuck` (sự kiện chưa gửi được lên Kafka). Cảnh báo hiện ở Alertmanager và Grafana. Muốn nhận qua email hoặc chat, thêm receiver vào `deploy/alertmanager/alertmanager.yml`.

## Giới hạn đã biết

- Mỗi thành phần chạy một bản trên một máy, nên máy hỏng thì cả hệ thống ngừng. Chưa có sao lưu database tự động.
- Client `library-postman` cho đăng nhập bằng mật khẩu để demo và smoke test. Có độc giả thật thì phải tắt client này, xóa tài khoản demo và đổi cách smoke test đăng nhập.
- Realm Keycloak chỉ được nạp lần đầu. Sửa `library-realm.json` sau đó không có tác dụng; phải sửa trong giao diện quản trị.
