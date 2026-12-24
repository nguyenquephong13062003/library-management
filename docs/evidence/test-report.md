# Báo cáo test

Chạy `./gradlew check` ở từng module ngày 23/12/2026, JDK 25. `check` gồm định dạng (Spotless), unit test, integration test với PostgreSQL và Kafka thật (Testcontainers), test đối chiếu với OpenAPI, luật kiến trúc (ArchUnit) và mức phủ tối thiểu 80% cho các lớp service (JaCoCo).

| Module | Số test | Thất bại | Bỏ qua | Phủ dòng, toàn module |
|---|---:|---:|---:|---:|
| gateway | 8 | 0 | 0 | 93% |
| catalog-service | 66 | 0 | 0 | 93% |
| member-service | 38 | 0 | 0 | 91% |
| inventory-service | 43 | 0 | 0 | 86% |
| circulation-service | 54 | 0 | 0 | 89% |
| fine-service | 35 | 0 | 0 | 89% |
| notification-service | 25 | 0 | 0 | 83% |
| **Tổng** | **269** | **0** | **0** | |
