package com.example.didemoproj.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderReportRow {

    private String code;
    private String customerName;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}
