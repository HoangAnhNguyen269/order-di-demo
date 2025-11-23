package com.example.didemoproj.service.backend;

import com.example.didemoproj.dto.OrderReportRow;
import com.example.didemoproj.dto.ReportCriteria;
import java.util.List;

public interface OrderReportPort {
    List<OrderReportRow> exportReport(ReportCriteria criteria);
}
