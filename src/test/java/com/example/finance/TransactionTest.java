package com.example.finance;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void shouldCreateValidTransaction() {

        Transaction transaction = new Transaction(
                "Продукты",
                "Еда",
                new BigDecimal("1500"),
                TransactionType.EXPENSE
        );

        assertEquals("Продукты", transaction.description());
        assertEquals("Еда", transaction.category());
        assertEquals(new BigDecimal("1500"), transaction.amount());
        assertEquals(TransactionType.EXPENSE, transaction.type());
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        "Продукты",
                        "Еда",
                        new BigDecimal("-1500"),
                        TransactionType.EXPENSE
                )
        );
    }

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        "Продукты",
                        "Еда",
                        BigDecimal.ZERO,
                        TransactionType.EXPENSE
                )
        );
    }

    @Test
    void shouldRejectEmptyDescription() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        "",
                        "Еда",
                        new BigDecimal("1500"),
                        TransactionType.EXPENSE
                )
        );
    }

    @Test
    void shouldRejectEmptyCategory() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        "Продукты",
                        "",
                        new BigDecimal("1500"),
                        TransactionType.EXPENSE
                )
        );
    }

    @Test
    void shouldRejectNullType() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        "Продукты",
                        "Еда",
                        new BigDecimal("1500"),
                        null
                )
        );
    }
}
