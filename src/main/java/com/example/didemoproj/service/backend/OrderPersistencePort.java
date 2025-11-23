package com.example.didemoproj.service.backend;

import com.example.didemoproj.domain.Order;

public interface OrderPersistencePort {

    Order saveOrder(Order order);
}
