package com.zippy_core_service.task;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateTaskRequest {
    private String title;
    private String description;
    private BigDecimal price;
    private Double latitude;
    private Double longitude;
    private String address;
    private LocalDateTime scheduledTime;
}