# Kết quả quét bảo mật

Quét ngày 23/12/2026 bằng Trivy 0.77.0 và Gitleaks 8.30.1, cùng phiên bản với pipeline.

| Image | CRITICAL | HIGH | MEDIUM | LOW |
|---|---:|---:|---:|---:|
| catalog-service | 0 | 0 | 58 | 5 |
| circulation-service | 0 | 0 | 58 | 5 |
| fine-service | 0 | 0 | 58 | 5 |
| gateway | 0 | 0 | 58 | 5 |
| inventory-service | 0 | 0 | 58 | 5 |
| member-service | 0 | 0 | 58 | 5 |
| notification-service | 0 | 0 | 58 | 5 |

Trước khi sửa có lỗ hổng mức HIGH ở image nền (glibc, shadow, pebble) và hai thư viện nén của Kafka client (lz4-java, snappy-java). Đã xử lý bằng cách cập nhật gói hệ điều hành khi build, bỏ pebble và nâng phiên bản hai thư viện.

Gitleaks: không tìm thấy secret nào. Một cảnh báo nhầm ở `compose.yaml` (địa chỉ database của Keycloak) được đánh dấu bỏ qua ngay tại dòng đó.
