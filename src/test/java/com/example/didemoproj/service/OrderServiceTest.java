package com.example.didemoproj.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.example.didemoproj.domain.Order;
import com.example.didemoproj.dto.CreateOrderRequest;
import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import com.example.didemoproj.service.backend.OrderPersistencePort;
import com.example.didemoproj.service.backend.OrderReportPort;
import com.example.didemoproj.service.backend.OrderSearchPort;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    @Test
    void createOrder_buildsOrderAndDelegatesToPersistencePort() {
        AtomicReference<Order> capturedOrder = new AtomicReference<>();
        OrderPersistencePort fakePersistencePort = order -> {
            capturedOrder.set(order);
            order.setId(123L);
            return order;
        };
        OrderSearchPort dummySearchPort = keyword -> List.of();
        OrderReportPort dummyReportPort = criteria -> List.of();
        OrderApplicationService service = new OrderService(fakePersistencePort, dummySearchPort, dummyReportPort);

        CreateOrderRequest req = new CreateOrderRequest();
        req.setCode("ORD-001");
        req.setCustomerName("Nguyen");
        req.setTotalAmount(new BigDecimal("1000"));

        Order result = service.createOrder(req);

        assertNotNull(result);
        assertEquals(123L, result.getId());
        assertEquals("ORD-001", result.getCode());
        assertEquals("Nguyen", result.getCustomerName());
        assertEquals(new BigDecimal("1000"), result.getTotalAmount());

        Order saved = capturedOrder.get();
        assertNotNull(saved);
        assertEquals("ORD-001", saved.getCode());
        assertEquals("Nguyen", saved.getCustomerName());
    }

    @Test
    void searchOrders_delegatesToSearchPort() {
        OrderPersistencePort dummyPersistencePort = order -> order;
        AtomicReference<String> capturedKeyword = new AtomicReference<>();
        Order expected = new Order();
        expected.setId(1L);
        expected.setCode("ORD-SEARCH");
        expected.setCustomerName("SearchUser");
        OrderSearchPort fakeSearchPort = keyword -> {
            capturedKeyword.set(keyword);
            return List.of(expected);
        };
        OrderReportPort dummyReportPort = criteria -> List.of();
        OrderApplicationService service = new OrderService(dummyPersistencePort, fakeSearchPort, dummyReportPort);

        List<Order> result = service.searchOrders("abc");

        assertEquals("abc", capturedKeyword.get());
        assertEquals(1, result.size());
        assertEquals("ORD-SEARCH", result.get(0).getCode());
        assertEquals("SearchUser", result.get(0).getCustomerName());
    }

    @Test
    void exportReport_delegatesToReportPort() {
        OrderPersistencePort dummyPersistencePort = order -> order;
        OrderSearchPort dummySearchPort = keyword -> List.of();
        ReportCriteria criteria = new ReportCriteria(
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 12, 31, 23, 59));
        OrderReportRow row = new OrderReportRow(
                "RPT-001",
                "ReportUser",
                new BigDecimal("999"),
                LocalDateTime.of(2024, 6, 1, 12, 0));
        AtomicReference<ReportCriteria> capturedCriteria = new AtomicReference<>();
        OrderReportPort fakeReportPort = c -> {
            capturedCriteria.set(c);
            return List.of(row);
        };
        OrderApplicationService service = new OrderService(dummyPersistencePort, dummySearchPort, fakeReportPort);

        List<OrderReportRow> result = service.exportReport(criteria);

        assertSame(criteria, capturedCriteria.get());
        assertEquals(1, result.size());
        assertEquals("RPT-001", result.get(0).getCode());
        assertEquals("ReportUser", result.get(0).getCustomerName());
    }
}
