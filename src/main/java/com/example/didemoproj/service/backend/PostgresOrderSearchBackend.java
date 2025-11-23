package com.example.didemoproj.service.backend;

import com.example.didemoproj.domain.Order;
import com.example.didemoproj.repository.OrderRepository;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "search.backend", havingValue = "postgres", matchIfMissing = true)
public class PostgresOrderSearchBackend implements OrderSearchPort {

    private final OrderRepository orderRepository;

    public PostgresOrderSearchBackend(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public List<Order> searchOrders(String keyword) {
        return orderRepository.findByCodeContainingIgnoreCaseOrCustomerNameContainingIgnoreCase(keyword, keyword);
    }
}
