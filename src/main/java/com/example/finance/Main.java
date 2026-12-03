package com.example.finance;

import java.io.IOException;
import java.util.List;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {

        TransactionLoader loader = new TransactionLoader();
        FinanceService service = new FinanceService();

        List<Transaction> transactions = loader.load();

        System.out.println("=== Персональный Финансовый дашборд ===");

        System.out.println(
                "Транзакции: " + transactions.size());

        System.out.println(
                "Доход: " + service.calculateIncome(transactions));

        System.out.println(
                "Расходы: " + service.calculateExpenses(transactions));

        System.out.println(
                "Баланс: " + service.calculateBalance(transactions));

        System.out.println(
                "Норма сбережений: "
                        + service.calculateSavingsRate(transactions) + "%");

        System.out.println(
                "Категория наибольших расходов: "
                        + service.largestExpenseCategory(transactions));

        System.out.println("Расходы по категориям:");

        service.expensesByCategory(transactions)
                .forEach((category, amount) -> System.out.println(category + ": " + amount));
        HtmlGenerator generator = new HtmlGenerator();

        Path output = Path.of("target/site/index.html");

        generator.generate(transactions, output);

        System.out.println(
                "HTML-отчёт создан: " + output.toAbsolutePath());
    }
}
