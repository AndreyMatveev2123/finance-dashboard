package com.example.finance;

import java.math.BigDecimal;

public record Transaction(
        String description,
        String category,
        BigDecimal amount,
        TransactionType type
) {
    public Transaction {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Требуется описание");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория обязательна");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }

        if (type == null) {
            throw new IllegalArgumentException("Требуется указать тип транзакции");
        }
    }
}
