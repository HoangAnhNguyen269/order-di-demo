package com.example.didemoproj.service.backend;

import com.clickhouse.jdbc.ClickHouseDataSource;
import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "report.backend", havingValue = "clickhouse")
public class ClickHouseOrderReportBackend implements OrderReportPort {

    private final ClickHouseDataSource clickHouseDataSource;

    public ClickHouseOrderReportBackend(ClickHouseDataSource clickHouseDataSource) {
        this.clickHouseDataSource = clickHouseDataSource;
    }

    @Override
    public List<OrderReportRow> exportReport(ReportCriteria criteria) {
        if (clickHouseDataSource == null) {
            return List.of();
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
