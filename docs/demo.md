# Kịch bản demo

Chuẩn bị: hệ thống đang chạy đủ ba file Compose (xem README). Mục 1 và 2 cần repository GitHub, các mục khác chạy ngay trên máy.

| # | Nội dung | Cách làm | Kết quả mong đợi |
|---|---|---|---|
| 1 | Test hỏng thì chặn pipeline | Tạo nhánh, đổi `loan-days: 14` thành `15` trong `application.yml` của circulation-service, mở pull request | Job `Check services/circulation-service` đỏ, không build image, không merge được |
| 2 | Deploy tự động | Merge một thay đổi hợp lệ vào `main` | Image mang tag SHA trên GHCR, staging chạy bản mới, smoke test đạt |
| 3 | Luồng nghiệp vụ | `deploy/scripts/demo-flow.sh` | Mượn, gia hạn, trả trễ 3 ngày, phạt 15.000 đồng |
| 4 | Số liệu | Mở Grafana, dashboard *Library: overview* rồi *Library: one service* | Request, độ trễ, tỷ lệ lỗi, CPU, bộ nhớ, JVM |
| 5 | Truy vết | Lấy `correlationId` ở dòng cuối của mục 3, mở Kibana, *Discover*, *Open*, *Library: application logs*, tìm `correlationId:"demo-..."` | Log của gateway và mọi service tham gia, theo thứ tự thời gian |
| 6 | Tắt một service | `docker compose stop fine-service`, trả một phiếu trễ hạn, chờ hơn 1 phút | Trả sách vẫn được, `/fines` trả 503, cảnh báo `ServiceDown` ở http://localhost:9093 |
| 7 | Phục hồi | `docker compose start fine-service` | Khoản phạt của mục 6 tự xuất hiện, cảnh báo tắt |
| 8 | Bản hỏng và rollback | Xem dưới | Hệ thống tự quay về bản cũ |

## Mục 8 trên máy cá nhân

```bash
# Gắn tag "good" cho bản đang chạy và tạo bản "bad" có fine-service không khởi động được
for s in gateway {catalog,member,inventory,circulation,fine,notification}-service; do
  docker tag library/$s:dev library/$s:good
  docker tag library/$s:dev library/$s:bad
done
docker build -t library/fine-service:bad - <<'EOF'
FROM library/fine-service:dev
ENV SPRING_FLYWAY_LOCATIONS=classpath:db/does-not-exist SPRING_FLYWAY_FAIL_ON_MISSING_LOCATIONS=true
EOF

export SKIP_PULL=true                 # image nằm sẵn trên máy
deploy/scripts/deploy.sh good
deploy/scripts/deploy.sh bad          # hỏng, tự quay về good, exit code 1
cat deploy/history.log
```

Trên server, dùng workflow **Rollback** với SHA của bản muốn quay về, hoặc `deploy/scripts/rollback.sh` để về bản ngay trước.

## Bằng chứng đã chạy ngày 23/12/2026

- [Kết quả test](evidence/test-report.md)
- [Kết quả quét image và secret](evidence/security-scan.md)
- [Deploy hỏng và tự rollback](evidence/rollback.txt)
- [Grafana, toàn hệ thống](evidence/grafana-overview.png), [Grafana, một service](evidence/grafana-service.png), [Kibana, một Correlation ID](evidence/kibana-correlation-id.png)
