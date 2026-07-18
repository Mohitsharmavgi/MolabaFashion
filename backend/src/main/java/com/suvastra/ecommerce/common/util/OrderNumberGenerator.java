package com.suvastra.ecommerce.common.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class OrderNumberGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** Format: SUV + yyyyMMdd + 6-digit random sequence, e.g. SUV20260718004821 */
    public String generate() {
        String datePart = LocalDateTime.now().format(DATE_FORMAT);
        int sequence = ThreadLocalRandom.current().nextInt(0, 999_999);
        return "SUV%s%06d".formatted(datePart, sequence);
    }
}
