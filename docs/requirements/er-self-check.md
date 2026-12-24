# Tự kiểm tra ER v1.0.0, 23/12/2026

BLOCKER 0, MAJOR 0, MINOR 1.

| # | Mã | Mức | Vị trí | Bằng chứng | Đề xuất |
|---|---|---|---|---|---|
| 1 | C10 | MINOR | Mọi bảng | Đề tài không nêu lượng dữ liệu | Dùng giả định trong er-model.md, không phân vùng bảng |

## Thử thách thay đổi

| Kịch bản | Khả năng | Loại | Phần ER bị ảnh hưởng | Kết luận |
|---|---|---|---|---|
| Đổi đơn giá phạt từ ngày mai | Cao | A | fine_policies | Đạt |
| Đổi đơn giá hồi tố | Thấp | C | fines | Chấp nhận, API không cho phép |
| Thêm, đổi tên, ngừng dùng thể loại | Trung bình | A | categories | Đạt |
| Đổi số ngày mượn, số lần gia hạn | Thấp | A | Chỉ cấu hình, phiếu cũ giữ due_on | Đạt |
| Một phiếu mượn nhiều cuốn | Thấp | C | loans, copy_reservations | Giới hạn đã biết |
| Thêm trạng thái "mất khi đang mượn" | Thấp | B | Check constraint của loans, book_copies | Chấp nhận |
| Đơn giá khác nhau theo thể loại | Thấp | B | fine_policies thêm cột | Chấp nhận |
| Nhiều chi nhánh | Thấp | C | book_copies, loans | Giới hạn đã biết |
| Một người có hai vai trò | Thấp | A | Keycloak | Đạt |
| Xem lại khoản phạt đúng như lúc tính | Thấp | A | fines lưu đơn giá và chính sách | Đạt |
