package com.suvastra.ecommerce.common.exception;

/**
 * Raised when a request is well-formed but violates a domain rule
 * (e.g. insufficient stock, expired coupon, invalid order state transition).
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
