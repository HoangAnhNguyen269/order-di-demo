package com.example.didemoproj.service.backend;

import com.example.didemoproj.domain.Order;
import com.example.didemoproj.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class JpaOrderPersistenceAdapter implements OrderPersistencePort {

    private final OrderRepository orderRepository;

    public JpaOrderPersistenceAdapter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
}
