# Hạ tầng demo Order

- **Yêu cầu**: cài đặt Docker và Docker Compose.
- **Khởi động**: chạy `docker compose up -d`.
- **Dừng**: chạy `docker compose down`.

## Dịch vụ
- **Postgres**: lưu trữ dữ liệu Order làm source of truth.
- **Elasticsearch**: phục vụ chức năng tìm kiếm nâng cao.
- **ClickHouse**: phục vụ nhu cầu báo cáo và phân tích.
