#!/usr/bin/env bash
set -e

# Init script without depending on the Spring Boot application.
# It directly seeds Postgres, Elasticsearch, and ClickHouse.

POSTGRES_CONTAINER=demo-postgres
CLICKHOUSE_CONTAINER=demo-clickhouse
ELASTIC_URL="http://localhost:9200"

echo "=== [1] Kiểm tra container Postgres ==="
docker ps --format '{{.Names}}' | grep -q "${POSTGRES_CONTAINER}" || {
  echo "Postgres container ${POSTGRES_CONTAINER} chưa chạy."
  exit 1
}

echo "=== [2] Kiểm tra container ClickHouse ==="
docker ps --format '{{.Names}}' | grep -q "${CLICKHOUSE_CONTAINER}" || {
  echo "ClickHouse container ${CLICKHOUSE_CONTAINER} chưa chạy."
  exit 1
}

###############################################################################
# POSTGRES: CREATE TABLE + INSERT DATA
###############################################################################
echo "=== [3] Tạo bảng Postgres orders nếu chưa có ==="
docker exec -i "${POSTGRES_CONTAINER}" psql -U orders -d orders <<'EOF'
CREATE TABLE IF NOT EXISTS orders (
  id SERIAL PRIMARY KEY,
  code VARCHAR(255),
  customer_name VARCHAR(255),
  total_amount NUMERIC(18, 2),
  created_at TIMESTAMP
);
EOF

echo "=== [4] Chèn dữ liệu vào Postgres ==="
docker exec -i "${POSTGRES_CONTAINER}" psql -U orders -d orders <<'EOF'
INSERT INTO orders (code, customer_name, total_amount, created_at) VALUES
  ('ORD-1001', 'Alice',   150000, NOW()),
  ('ORD-1002', 'Bob',     230000, NOW()),
  ('ORD-1003', 'Charlie',  99000, NOW()),
  ('ORD-1004', 'Dora',    450000, NOW()),
  ('ORD-1005', 'Eve',     120000, NOW())
ON CONFLICT DO NOTHING;
EOF

###############################################################################
# CLICKHOUSE: CREATE TABLE + INSERT SAME DATA
###############################################################################
echo "=== [5] Tạo bảng ClickHouse orders_report nếu chưa có ==="
docker exec "${CLICKHOUSE_CONTAINER}" clickhouse-client -q "
CREATE TABLE IF NOT EXISTS orders_report (
  code String,
  customer_name String,
  total_amount Decimal(18,2),
  created_at DateTime
)
ENGINE = MergeTree()
ORDER BY (created_at, code);
"

echo "=== [6] Chèn dữ liệu vào ClickHouse ==="

docker exec "${CLICKHOUSE_CONTAINER}" clickhouse-client -q "
INSERT INTO orders_report (code, customer_name, total_amount, created_at)
VALUES ('ORD-1001','Alice',150000,now());
"

docker exec "${CLICKHOUSE_CONTAINER}" clickhouse-client -q "
INSERT INTO orders_report (code, customer_name, total_amount, created_at)
VALUES ('ORD-1002','Bob',230000,now());
"

docker exec "${CLICKHOUSE_CONTAINER}" clickhouse-client -q "
INSERT INTO orders_report (code, customer_name, total_amount, created_at)
VALUES ('ORD-1003','Charlie',99000,now());
"

docker exec "${CLICKHOUSE_CONTAINER}" clickhouse-client -q "
INSERT INTO orders_report (code, customer_name, total_amount, created_at)
VALUES ('ORD-1004','Dora',450000,now());
"

docker exec "${CLICKHOUSE_CONTAINER}" clickhouse-client -q "
INSERT INTO orders_report (code, customer_name, total_amount, created_at)
VALUES ('ORD-1005','Eve',120000,now());
"

###############################################################################
# ELASTICSEARCH: CREATE INDEX + INSERT DOCUMENTS
###############################################################################
echo "=== [7] Tạo index Elasticsearch 'orders' nếu chưa có ==="

# Kiểm tra Elasticsearch có up không
ES_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "${ELASTIC_URL}" || echo "000")
if [ "$ES_STATUS" != "200" ]; then
  echo "Không kết nối được Elasticsearch tại ${ELASTIC_URL}, HTTP status = ${ES_STATUS}"
  echo "Hãy kiểm tra container demo-elasticsearch, port 9200, và xpack.security.enabled=false."
  exit 1
fi

# Lúc này chắc chắn ES up, mới kiểm tra index
INDEX_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "${ELASTIC_URL}/orders" || echo "000")

if [ "$INDEX_STATUS" = "200" ]; then
  echo "Index 'orders' đã tồn tại, bỏ qua tạo mới."
elif [ "$INDEX_STATUS" = "404" ]; then
  echo "Index 'orders' chưa tồn tại, tạo mới..."
  curl -s -X PUT "${ELASTIC_URL}/orders" \
    -H "Content-Type: application/json" \
    -d '{
      "mappings": {
        "properties": {
          "code": { "type": "keyword" },
          "customerName": { "type": "text" },
          "totalAmount": { "type": "scaled_float", "scaling_factor": 100 },
          "createdAt": { "type": "date" }
        }
      }
    }' > /dev/null
  echo "Đã tạo index 'orders'."
else
  echo "Gặp lỗi khi kiểm tra index 'orders', HTTP status = ${INDEX_STATUS}"
  exit 1
fi

echo "=== [8] Thêm documents vào Elasticsearch ==="

insert_es() {
  curl -s -X POST "${ELASTIC_URL}/orders/_doc" \
    -H "Content-Type: application/json" \
    -d "$1" > /dev/null
}

insert_es '{"code":"ORD-1001","customerName":"Alice","totalAmount":150000,"createdAt":"2024-01-01T10:00:00"}'
insert_es '{"code":"ORD-1002","customerName":"Bob","totalAmount":230000,"createdAt":"2024-01-02T10:00:00"}'
insert_es '{"code":"ORD-1003","customerName":"Charlie","totalAmount":99000,"createdAt":"2024-01-03T10:00:00"}'
insert_es '{"code":"ORD-1004","customerName":"Dora","totalAmount":450000,"createdAt":"2024-01-04T10:00:00"}'
insert_es '{"code":"ORD-1005","customerName":"Eve","totalAmount":120000,"createdAt":"2024-01-05T10:00:00"}'

echo "=== [9] Hoàn tất! ==="
echo "Bạn có thể kiểm tra:"
echo "  - PostgreSQL: docker exec -it demo-postgres psql -U orders -d orders -c \"select * from orders\""
echo "  - ClickHouse: docker exec -it demo-clickhouse clickhouse-client -q \"select * from orders_report\""
echo "  - Elasticsearch: curl ${ELASTIC_URL}/orders/_search?pretty"