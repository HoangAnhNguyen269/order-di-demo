package com.example.didemoproj.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportCriteria {

    private LocalDateTime from;
    private LocalDateTime to;
}
