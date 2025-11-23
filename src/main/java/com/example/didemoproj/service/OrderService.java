package com.example.didemoproj.service;

import com.example.didemoproj.domain.Order;
import com.example.didemoproj.dto.CreateOrderRequest;
import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import com.example.didemoproj.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(CreateOrderRequest req) {
        Order order = new Order();
        order.setCode(req.getCode());
        order.setCustomerName(req.getCustomerName());
        order.setTotalAmount(req.getTotalAmount());
        order.setCreatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    public List<Order> searchOrders(String keyword) {
        return orderRepository.findByCodeContainingIgnoreCaseOrCustomerNameContainingIgnoreCase(keyword, keyword);
    }

    public List<OrderReportRow> exportReport(ReportCriteria criteria) {
        LocalDateTime from = criteria.getFrom();
        LocalDateTime to = criteria.getTo();
        return orderRepository.findByCreatedAtBetween(from, to).stream()
                .map(order -> new OrderReportRow(
                        order.getCode(), order.getCustomerName(), order.getTotalAmount(), order.getCreatedAt()))
                .collect(Collectors.toList());
    }
}
