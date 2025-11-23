package com.example.didemoproj.service.backend;

import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import com.example.didemoproj.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "report.backend", havingValue = "postgres", matchIfMissing = true)
public class PostgresOrderReportBackend implements OrderReportPort {

    private final OrderRepository orderRepository;

    public PostgresOrderReportBackend(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public List<OrderReportRow> exportReport(ReportCriteria criteria) {
        LocalDateTime from = criteria.getFrom();
        LocalDateTime to = criteria.getTo();
        return orderRepository.findByCreatedAtBetween(from, to).stream()
                .map(order -> new OrderReportRow(
                        order.getCode(), order.getCustomerName(), order.getTotalAmount(), order.getCreatedAt()))
                .collect(Collectors.toList());
    }
}
