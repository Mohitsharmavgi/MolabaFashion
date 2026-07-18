package com.suvastra.ecommerce.coupon;

import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.BusinessRuleException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.coupon.dto.CouponRequest;
import com.suvastra.ecommerce.coupon.dto.CouponResponse;
import com.suvastra.ecommerce.coupon.dto.CouponValidationResponse;
import com.suvastra.ecommerce.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CouponMapper couponMapper;

    @Transactional(readOnly = true)
    public PageResponse<CouponResponse> search(String keyword, Pageable pageable) {
        Page<Coupon> page = couponRepository.findByCodeContainingIgnoreCase(keyword == null ? "" : keyword, pageable);
        return PageResponse.from(page, page.getContent().stream().map(couponMapper::toResponse).toList());
    }

    @Transactional(readOnly = true)
    public CouponValidationResponse previewValidation(String code, Long userId, BigDecimal subtotal) {
        CouponApplication application = validate(code, userId, subtotal);
        return CouponValidationResponse.builder()
                .code(application.coupon().getCode())
                .discountAmount(application.discountAmount())
                .payableAmount(subtotal.subtract(application.discountAmount()))
                .build();
    }

    /**
     * Validates a coupon code against a user + cart subtotal and computes the discount amount.
     * Reused by the checkout flow (OrderService) so preview and actual-order discount always agree.
     */
    @Transactional(readOnly = true)
    public CouponApplication validate(String code, Long userId, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new BusinessRuleException("Invalid coupon code"));

        if (!coupon.isActive()) {
            throw new BusinessRuleException("This coupon is no longer active");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidTo())) {
            throw new BusinessRuleException("This coupon is not valid at this time");
        }
        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BusinessRuleException(
                    "This coupon requires a minimum order of ₹%.2f".formatted(coupon.getMinOrderAmount()));
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BusinessRuleException("This coupon has reached its usage limit");
        }
        long userUsageCount = couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), userId);
        if (userUsageCount >= coupon.getPerUserLimit()) {
            throw new BusinessRuleException("You have already used this coupon the maximum number of times");
        }

        BigDecimal discount = calculateDiscount(coupon, subtotal);
        return new CouponApplication(coupon, discount);
    }

    /** Persists a usage record and increments the coupon's used_count. Called once an order is placed. */
    @Transactional
    public void recordUsage(Coupon coupon, User user, Long orderId) {
        couponUsageRepository.save(CouponUsage.builder().coupon(coupon).user(user).orderId(orderId).build());
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);
    }

    @Transactional
    public CouponResponse create(CouponRequest request) {
        if (couponRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new BusinessRuleException("A coupon with this code already exists");
        }
        Coupon coupon = Coupon.builder()
                .code(request.getCode().toUpperCase())
                .description(request.getDescription())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .minOrderAmount(request.getMinOrderAmount())
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .usageLimit(request.getUsageLimit())
                .perUserLimit(request.getPerUserLimit())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .active(request.isActive())
                .build();
        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Transactional
    public CouponResponse update(Long id, CouponRequest request) {
        Coupon coupon = findById(id);
        if (!coupon.getCode().equalsIgnoreCase(request.getCode())
                && couponRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new BusinessRuleException("A coupon with this code already exists");
        }
        coupon.setCode(request.getCode().toUpperCase());
        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinOrderAmount(request.getMinOrderAmount());
        coupon.setMaxDiscountAmount(request.getMaxDiscountAmount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setPerUserLimit(request.getPerUserLimit());
        coupon.setValidFrom(request.getValidFrom());
        coupon.setValidTo(request.getValidTo());
        coupon.setActive(request.isActive());
        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Transactional
    public void delete(Long id) {
        couponRepository.delete(findById(id));
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount = coupon.getDiscountType() == DiscountType.PERCENTAGE
                ? subtotal.multiply(coupon.getDiscountValue()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
                : coupon.getDiscountValue();

        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private Coupon findById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Coupon", "id", id));
    }
}
