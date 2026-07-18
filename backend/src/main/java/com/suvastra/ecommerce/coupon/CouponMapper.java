package com.suvastra.ecommerce.coupon;

import com.suvastra.ecommerce.coupon.dto.CouponResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CouponMapper {
    CouponResponse toResponse(Coupon coupon);
}
