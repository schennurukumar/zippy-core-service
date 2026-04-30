package com.zippy_core_service.task;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String status;
    private Long customerId;
    private Double latitude;
    private Double longitude;
    private String address;
}