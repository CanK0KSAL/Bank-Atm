package com.canbey.bankatm.util;

import com.canbey.bankatm.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtil {

    private static final int SCALE = 2;

    private MoneyUtil() {
    }

    public static BigDecimal normalize(BigDecimal amount) {
        if (amount == null) {
            throw new ValidationException("Amount cannot be null.");
        }
        return amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal parse(String rawAmount) {
        if (rawAmount == null || rawAmount.isBlank()) {
            throw new ValidationException("Amount cannot be empty.");
        }

        try {
            return normalize(new BigDecimal(rawAmount.trim()));
        } catch (NumberFormatException ex) {
            throw new ValidationException("Amount must be a valid number.");
        }
    }

    public static void requirePositive(BigDecimal amount) {
        BigDecimal normalized = normalize(amount);
        if (normalized.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be greater than zero.");
        }
    }

    public static String format(BigDecimal amount) {
        return normalize(amount).toPlainString() + " PLN";
    }
}