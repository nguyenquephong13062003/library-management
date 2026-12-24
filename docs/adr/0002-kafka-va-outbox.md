# ADR 0002: Chỉ dùng Kafka, gửi sự kiện qua outbox

Ngày 23/12/2026. Trạng thái: chủ dự án đã duyệt trong `plan.md`.

- Đề tài cho chọn RabbitMQ hoặc Kafka. Chọn Kafka vì giữ được thứ tự theo phiếu mượn và cho phép đọc lại sự kiện.
- circulation-service ghi sự kiện vào `outbox_events` trong cùng transaction với phiếu mượn, rồi job gửi lên Kafka. Kafka ngừng thì mượn và trả vẫn chạy, sự kiện được gửi sau.
- Kafka có thể giao một sự kiện nhiều lần. Service nhận ghi `messageId` vào `processed_messages` nên chỉ xử lý một lần.
- Sự kiện xử lý lỗi sau các lần thử lại được chuyển sang topic `<topic>.<service>.dlt` và phát cảnh báo `DeadLetters`.
