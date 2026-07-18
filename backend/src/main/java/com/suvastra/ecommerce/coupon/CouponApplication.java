package com.suvastra.ecommerce.coupon;

import java.math.BigDecimal;

/** Result of successfully validating a coupon against a cart/order subtotal. */
public record CouponApplication(Coupon coupon, BigDecimal discountAmount) {
}
