package com.suvastra.ecommerce.order.dto;

import com.suvastra.ecommerce.order.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderStatusUpdateRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus orderStatus;

    private String trackingNumber;

    private String courierName;

    private String remarks;
}
