# ADR 0003: Mỗi service có bản `common` riêng

Ngày 23/12/2026.

Phần bảo mật, xử lý lỗi, phân trang và Correlation ID gần giống nhau ở 6 service. AGENTS.md mục 10.1 cấm module chung chứa entity, DTO hoặc nghiệp vụ. Phần lặp lại này là kỹ thuật thuần túy nên về lý có thể tách thành thư viện, nhưng khi đó mọi service phải nâng cấp cùng lúc.

Quyết định: giữ bản riêng ở từng service. Hệ quả: sửa một lỗi trong `common` phải sửa ở cả 6 nơi. Nên tách thành thư viện có phiên bản khi phần này thay đổi thường xuyên.
