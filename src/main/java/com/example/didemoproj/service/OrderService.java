package com.example.didemoproj.service;

import com.example.didemoproj.domain.Order;
import com.example.didemoproj.dto.CreateOrderRequest;
import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import com.example.didemoproj.service.backend.OrderPersistencePort;
import com.example.didemoproj.service.backend.OrderReportPort;
import com.example.didemoproj.service.backend.OrderSearchPort;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService implements OrderApplicationService {

    private final OrderPersistencePort orderPersistencePort;
    private final OrderSearchPort orderSearchPort;
    private final OrderReportPort orderReportPort;

    public OrderService(
            OrderPersistencePort orderPersistencePort,
            OrderSearchPort orderSearchPort,
            OrderReportPort orderReportPort) {
        this.orderPersistencePort = orderPersistencePort;
        this.orderSearchPort = orderSearchPort;
        this.orderReportPort = orderReportPort;
    }

    @Override
    public Order createOrder(CreateOrderRequest req) {
        Order order = new Order();
        order.setCode(req.getCode());
        order.setCustomerName(req.getCustomerName());
        order.setTotalAmount(req.getTotalAmount());
        order.setCreatedAt(LocalDateTime.now());
        return orderPersistencePort.saveOrder(order);
    }

    @Override
    public List<Order> searchOrders(String keyword) {
        return orderSearchPort.searchOrders(keyword);
    }

    @Override
    public List<OrderReportRow> exportReport(ReportCriteria criteria) {
        return orderReportPort.exportReport(criteria);
    }
}
