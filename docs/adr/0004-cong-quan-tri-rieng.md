# ADR 0004: Health và Prometheus ở cổng quản trị riêng

Ngày 23/12/2026.

AGENTS.md chỉ cho `health` công khai. Prometheus cần đọc `/actuator/prometheus` mà không có token của người dùng.

Quyết định: đặt actuator ở cổng 9090, chỉ mở `health` và `prometheus`. Compose không publish cổng này ra máy chủ và gateway không định tuyến tới, nên bên ngoài không đọc được số liệu. Khi chuyển sang hạ tầng khác, phải giữ cổng này trong mạng nội bộ.
