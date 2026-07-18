package com.suvastra.ecommerce.order.dto;

import com.suvastra.ecommerce.order.ReturnRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReturnRequestCreateRequest {

    @NotNull(message = "Order item is required")
    private Long orderItemId;

    @NotNull(message = "Request type is required")
    private ReturnRequestType requestType;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String comments;

    /** Required when requestType = EXCHANGE. */
    private Long exchangeVariantId;
}
