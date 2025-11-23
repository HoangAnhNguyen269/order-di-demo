package com.example.didemoproj.repository;

import com.example.didemoproj.domain.Order;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCodeContainingIgnoreCaseOrCustomerNameContainingIgnoreCase(String code, String customerName);

    List<Order> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);
}
