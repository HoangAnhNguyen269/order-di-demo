package com.example.didemoproj.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.clickhouse.jdbc.ClickHouseDataSource;
import com.example.didemoproj.domain.Order;
import com.example.didemoproj.dto.CreateOrderRequest;
import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import com.example.didemoproj.repository.OrderRepository;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderService implements OrderApplicationService {

    private final OrderRepository orderRepository;

    @Value("${search.backend:postgres}")
    private String searchBackend;

    @Value("${report.backend:postgres}")
    private String reportBackend;

    private ElasticsearchClient elasticsearchClient;
    private ClickHouseDataSource clickHouseDataSource;

    public OrderService(
            OrderRepository orderRepository,
            ElasticsearchClient elasticsearchClient,
            ClickHouseDataSource clickHouseDataSource) {
        this.orderRepository = orderRepository;
        this.elasticsearchClient = elasticsearchClient;
        this.clickHouseDataSource = clickHouseDataSource;
    }

    @Override
    public Order createOrder(CreateOrderRequest req) {
        Order order = new Order();
        order.setCode(req.getCode());
        order.setCustomerName(req.getCustomerName());
        order.setTotalAmount(req.getTotalAmount());
        order.setCreatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Override
    public List<Order> searchOrders(String keyword) {
        return searchInElastic(keyword);
    }

    @Override
    public List<OrderReportRow> exportReport(ReportCriteria criteria) {
        return exportReportFromClickHouse(criteria);
    }

    private List<Order> searchInPostgres(String keyword) {
        return orderRepository.findByCodeContainingIgnoreCaseOrCustomerNameContainingIgnoreCase(keyword, keyword);
    }

    private List<Order> searchInElastic(String keyword) {
        if (elasticsearchClient == null) {
            return searchInPostgres(keyword);
        }
        try {
            SearchResponse<Order> response = elasticsearchClient.search(s -> s
                    .index("orders")
                    .query(q -> q.multiMatch(m -> m.fields("code", "customerName").query(keyword))), Order.class);
            List<Order> result = new ArrayList<>();
            for (Hit<Order> hit : response.hits().hits()) {
                Order src = hit.source();
                if (src != null) {
                    result.add(src);
                }
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Failed to search Elasticsearch", e);
        }
    }

    private List<OrderReportRow> exportReportFromPostgres(ReportCriteria criteria) {
        LocalDateTime from = criteria.getFrom();
        LocalDateTime to = criteria.getTo();
        return orderRepository.findByCreatedAtBetween(from, to).stream()
                .map(order -> new OrderReportRow(
                        order.getCode(), order.getCustomerName(), order.getTotalAmount(), order.getCreatedAt()))
                .collect(Collectors.toList());
    }

    private List<OrderReportRow> exportReportFromClickHouse(ReportCriteria criteria) {
        if (clickHouseDataSource == null) {
            return exportReportFromPostgres(criteria);
        }
        String sql = "SELECT 'FAKE' AS code, 'DemoUser' AS customerName, 100 AS totalAmount, now() AS createdAt";
        List<OrderReportRow> rows = new ArrayList<>();
        try (Connection connection = clickHouseDataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new OrderReportRow(
                        rs.getString("code"),
                        rs.getString("customerName"),
                        rs.getBigDecimal("totalAmount"),
                        rs.getTimestamp("createdAt").toLocalDateTime()));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to export report from ClickHouse", e);
        }
        return rows;
    }
}
