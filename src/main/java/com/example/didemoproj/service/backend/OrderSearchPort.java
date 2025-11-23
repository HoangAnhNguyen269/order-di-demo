package com.example.didemoproj.service.backend;

import com.example.didemoproj.domain.Order;
import java.util.List;

public interface OrderSearchPort {
    List<Order> searchOrders(String keyword);
}
