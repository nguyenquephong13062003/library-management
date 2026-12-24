# Đánh giá đầu vào, lần 1, 23/12/2026

Kết luận: **PASS** | Chất lượng: 100% (13/13 entity nghiệp vụ) | BLOCKER 0, MAJOR 0, MINOR 1

Người soạn và người đánh giá là cùng một AI, nên đánh giá này không hoàn toàn độc lập.

| # | Mã | Mức | Vị trí | Bằng chứng | Hậu quả nếu bỏ qua | Đề xuất | Quyết định |
|---|---|---|---|---|---|---|---|
| 1 | C10 | MINOR | Mọi bảng | Đề tài không nêu lượng dữ liệu | Có thể thiếu index khi dữ liệu lớn | Dùng giả định trong er-model.md | |

## Điểm đã xem kỹ

| Mã | Vị trí | Kết quả |
|---|---|---|
| Q2 | book_copies.status, loans.renewal_count, fines.amount | Có lặp, đã nêu lý do và cách đồng bộ |
| Q3 | loans.book_title, fines.daily_rate | Đã chụp lại |
| Q9 | loans và book_copies | Hai service; nối bằng giữ bản sao idempotent và job đối soát |
| M4, M5 | copy_reservations.loan_id, fines.loan_id | Có unique |
| X2 | loans, fines, notifications | Có cột tài khoản để lọc OWN |
| X4 | Mượn, trả, thẻ, bản sao | Khớp luồng trạng thái |
| X6 | Job nhắc hạn, outbox | Có cột đánh dấu đã xử lý |

X3 và X10 không áp dụng vì không có báo cáo và template.
