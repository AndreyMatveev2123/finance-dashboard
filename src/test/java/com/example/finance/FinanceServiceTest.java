package com.example.finance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FinanceServiceTest {

    private FinanceService service;
    private List<Transaction> transactions;

    @BeforeEach
    void setUp() {

        service = new FinanceService();

        transactions = List.of(
                new Transaction(
                        "Зарплата",
                        "Работа",
                        new BigDecimal("100000"),
                        TransactionType.INCOME
                ),
                new Transaction(
                        "Аренда",
                        "Квартира",
                        new BigDecimal("25000"),
                        TransactionType.EXPENSE
                ),
                new Transaction(
                        "Продукты",
                        "Еда",
                        new BigDecimal("15000"),
                        TransactionType.EXPENSE
                ),
                new Transaction(
                        "Ресторан",
                        "Еда",
                        new BigDecimal("5000"),
                        TransactionType.EXPENSE
                )
        );
    }

    @Test
    void shouldCalculateIncome() {

        assertEquals(
                new BigDecimal("100000"),
                service.calculateIncome(transactions)
        );
    }

    @Test
    void shouldCalculateExpenses() {

        assertEquals(
                new BigDecimal("45000"),
                service.calculateExpenses(transactions)
        );
    }

    @Test
    void shouldCalculateBalance() {

        assertEquals(
                new BigDecimal("55001"),
                service.calculateBalance(transactions)
        );
    }

    @Test
    void shouldGroupExpensesByCategory() {

        Map<String, BigDecimal> result =
                service.expensesByCategory(transactions);

        assertEquals(2, result.size());

        assertEquals(
                new BigDecimal("25000"),
                result.get("Квартира")
        );

        assertEquals(
                new BigDecimal("20000"),
                result.get("Еда")
        );

        assertFalse(result.containsKey("Работа"));
    }

    @Test
    void shouldCalculateSavingsRate() {

        assertEquals(
                new BigDecimal("55.00"),
                service.calculateSavingsRate(transactions)
        );
    }

    @Test
    void shouldFindLargestExpenseCategory() {

        assertEquals(
                "Квартира",
                service.largestExpenseCategory(transactions)
        );
    }

    @Test
    void shouldReturnZeroForEmptyTransactions() {

        List<Transaction> empty = List.of();

        assertEquals(
                BigDecimal.ZERO,
                service.calculateIncome(empty)
        );

        assertEquals(
                BigDecimal.ZERO,
                service.calculateExpenses(empty)
        );

        assertEquals(
                BigDecimal.ZERO,
                service.calculateBalance(empty)
        );

        assertTrue(
                service.expensesByCategory(empty).isEmpty()
        );
    }

    @Test
    void shouldHandleZeroIncome() {

        List<Transaction> expensesOnly = List.of(
                new Transaction(
                        "Продукты",
                        "Еда",
                        new BigDecimal("5000"),
                        TransactionType.EXPENSE
                )
        );

        assertEquals(
                BigDecimal.ZERO,
                service.calculateSavingsRate(expensesOnly)
        );
    }

    @Test
    void shouldCalculateNegativeBalance() {

        List<Transaction> expensesOnly = List.of(
                new Transaction(
                        "Продукты",
                        "Еда",
                        new BigDecimal("5000"),
                        TransactionType.EXPENSE
                )
        );

        assertEquals(
                new BigDecimal("-5000"),
                service.calculateBalance(expensesOnly)
        );
    }
}
