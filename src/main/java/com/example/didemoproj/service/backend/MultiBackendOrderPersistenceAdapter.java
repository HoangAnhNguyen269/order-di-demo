package com.example.didemoproj.service.backend;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import com.clickhouse.jdbc.ClickHouseDataSource;
import com.example.didemoproj.domain.Order;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.ZoneOffset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class MultiBackendOrderPersistenceAdapter implements OrderPersistencePort {

    private static final Logger log = LoggerFactory.getLogger(MultiBackendOrderPersistenceAdapter.class);

    private final JpaOrderPersistenceAdapter jpaAdapter;
    private final ElasticsearchClient elasticsearchClient;
    private final ClickHouseDataSource clickHouseDataSource;

    public MultiBackendOrderPersistenceAdapter(
            JpaOrderPersistenceAdapter jpaAdapter,
            ElasticsearchClient elasticsearchClient,
            ClickHouseDataSource clickHouseDataSource) {
        this.jpaAdapter = jpaAdapter;
        this.elasticsearchClient = elasticsearchClient;
        this.clickHouseDataSource = clickHouseDataSource;
    }

    @Override
    public Order saveOrder(Order order) {
        Order saved = jpaAdapter.saveOrder(order);
        try {
            indexToElasticsearch(saved);
        } catch (Exception e) {
            log.warn("Failed to sync order {} to Elasticsearch", saved.getId(), e);
        }
        try {
            insertIntoClickHouse(saved);
        } catch (Exception e) {
            log.warn("Failed to sync order {} to ClickHouse", saved.getId(), e);
        }
        return saved;
    }

    private void indexToElasticsearch(Order order) throws Exception {
        if (elasticsearchClient == null) {
            return;
        }
        IndexRequest<Order> request = IndexRequest.of(i -> i
                .index("orders")
                .id(order.getId() != null ? order.getId().toString() : null)
                .document(order));
        IndexResponse response = elasticsearchClient.index(request);
        log.info("Indexed order {} into Elasticsearch with result: {}", order.getId(), response.result());
    }

    private void insertIntoClickHouse(Order order) throws SQLException {
        if (clickHouseDataSource == null) {
            return;
        }
        String sql = "INSERT INTO orders_report (code, customer_name, total_amount, created_at) VALUES (?, ?, ?, ?)";
        try (Connection connection = clickHouseDataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, order.getCode());
            ps.setString(2, order.getCustomerName());
            BigDecimal amount = order.getTotalAmount();
            ps.setBigDecimal(3, amount);
            Timestamp createdAt = order.getCreatedAt() != null
                    ? Timestamp.from(order.getCreatedAt().atOffset(ZoneOffset.UTC).toInstant())
                    : Timestamp.from(java.time.Instant.now());
            ps.setTimestamp(4, createdAt);
            ps.executeUpdate();
            log.info("Inserted order {} into ClickHouse orders_report", order.getId());
        }
    }
}
