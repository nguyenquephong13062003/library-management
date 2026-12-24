# Tự kiểm tra API v1.0.0, theo ER v1.0.0, 23/12/2026

- 43 endpoint, 8 use case, 3 vai trò người dùng và 1 vai trò nội bộ. BLOCKER 0, MAJOR 0, MINOR 0.
- Sáu file OpenAPI đã qua `openapi-spec-validator`. Danh mục endpoint và `x-permissions` sinh từ cùng một nguồn nên giống nhau.
- BR không có endpoint riêng: BR-025 (không thu tiền), BR-029 và BR-030 (thể hiện ở quyền), BR-032 (kiến trúc).

## Thay đổi

| Kịch bản | Khả năng | Loại | Kết luận |
|---|---|---|---|
| Đổi đơn giá phạt | Cao | A | Đạt |
| Thêm thể loại | Trung bình | A | Đạt |
| Đổi điều kiện gia hạn | Thấp | A | Lỗi trả bằng errorCode |
| Thêm vai trò | Thấp | B | Chấp nhận |
| Thêm trạng thái phiếu | Thấp | B | Kiểu string, client xử lý giá trị lạ |
| Một phiếu nhiều cuốn | Thấp | C | Giới hạn đã biết |

## Lạm dụng

| Tình huống | Phản ứng |
|---|---|
| Đổi id sang phiếu, khoản phạt, thông báo của người khác | 404, lọc theo tài khoản trong token ngay trong query |
| Gửi thêm field như status, dueOn, amount | Không có trong request nên bị bỏ qua |
| Gọi hành động sai trạng thái | 409 |
| Bấm hai lần, mất mạng | Idempotency-Key khi mượn; khóa phiên bản khi trả và gia hạn |
| Lọc bằng memberId của người khác | Bộ lọc luôn kết hợp với phạm vi OWN, trả danh sách rỗng |
| Gọi liên tục | Rate limit ở gateway; đăng nhập do Keycloak bảo vệ |
| Gọi thẳng API giữ bản sao | Cần vai trò SERVICE, gateway không định tuyến |
