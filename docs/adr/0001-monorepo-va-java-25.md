# ADR 0001: Monorepo, Java 25

Ngày 23/12/2026. Trạng thái: chủ dự án đã duyệt trong `plan.md`.

- **Monorepo.** Một người phát triển, hợp đồng API và sự kiện thay đổi cùng lúc với service. Mỗi service vẫn có Gradle Wrapper, Dockerfile, database và image riêng, nên tách repository sau này không phải sửa code.
- **Một `IMAGE_TAG` chung cho cả hệ thống.** Mỗi commit tạo đủ 7 image cùng tag SHA. Deploy và rollback chỉ cần nhớ một giá trị. Đổi lại, mỗi lần deploy đều khởi động lại mọi service.
- **Java 25** theo AGENTS.md, là bản LTS mới hơn Java 21 trong đề tài.
