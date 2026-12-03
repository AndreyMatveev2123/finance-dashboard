package com.example.finance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class FinanceService {

    public BigDecimal calculateIncome(List<Transaction> transactions) {

        return transactions.stream()
                .filter(t -> t.type() == TransactionType.INCOME)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateExpenses(List<Transaction> transactions) {

        return transactions.stream()
                .filter(t -> t.type() == TransactionType.EXPENSE)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateBalance(List<Transaction> transactions) {

        return calculateIncome(transactions)
                .subtract(calculateExpenses(transactions));
    }

    public Map<String, BigDecimal> expensesByCategory(
            List<Transaction> transactions) {

        Map<String, BigDecimal> result = new LinkedHashMap<>();

        for (Transaction transaction : transactions) {

            if (transaction.type() == TransactionType.EXPENSE) {

                result.merge(
                        transaction.category(),
                        transaction.amount(),
                        BigDecimal::add
                );
            }
        }

        return result;
    }

    public BigDecimal calculateSavingsRate(
            List<Transaction> transactions) {

        BigDecimal income = calculateIncome(transactions);

        if (income.signum() == 0) {
            return BigDecimal.ZERO;
        }

        return calculateBalance(transactions)
                .multiply(BigDecimal.valueOf(100))
                .divide(income, 2, RoundingMode.HALF_UP);
    }

    public String largestExpenseCategory(
            List<Transaction> transactions) {

        return expensesByCategory(transactions)
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");
    }
}
