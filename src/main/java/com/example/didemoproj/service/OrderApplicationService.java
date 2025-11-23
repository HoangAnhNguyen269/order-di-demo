package com.example.didemoproj.service;

import com.example.didemoproj.domain.Order;
import com.example.didemoproj.dto.CreateOrderRequest;
import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import java.util.List;

public interface OrderApplicationService {

    Order createOrder(CreateOrderRequest req);

    List<Order> searchOrders(String keyword);

    List<OrderReportRow> exportReport(ReportCriteria criteria);
}
