package com.suvastra.ecommerce.order.dto;

import com.suvastra.ecommerce.order.ReturnRequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ReturnRequestStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private ReturnRequestStatus status;

    private BigDecimal refundAmount;
}
