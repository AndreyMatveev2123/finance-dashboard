package com.example.finance;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.text.NumberFormat;

public class HtmlGenerator {

    private final FinanceService service = new FinanceService();

    public void generate(List<Transaction> transactions, Path output)
            throws IOException {

        BigDecimal income = service.calculateIncome(transactions);
        BigDecimal expenses = service.calculateExpenses(transactions);
        BigDecimal balance = service.calculateBalance(transactions);
        BigDecimal savingsRate = service.calculateSavingsRate(transactions);

        String largestCategory =
                service.largestExpenseCategory(transactions);

        Map<String, BigDecimal> categories =
                service.expensesByCategory(transactions);

        StringBuilder categoryRows = new StringBuilder();

        for (Map.Entry<String, BigDecimal> entry : categories.entrySet()) {

            BigDecimal percent = expenses.signum() == 0
                    ? BigDecimal.ZERO
                    : entry.getValue()
                           .multiply(BigDecimal.valueOf(100))
                           .divide(expenses, 2, RoundingMode.HALF_UP);

            categoryRows.append("""
                <div class="category">
                    <div class="category-header">
                        <span>%s</span>
                        <strong>%s</strong>
                    </div>
                    <div class="progress">
                        <div class="bar" style="width: %s%%"></div>
                    </div>
                </div>
                """.formatted(
                    escapeHtml(entry.getKey()),
                    formatMoney(entry.getValue()),
                    percent.toPlainString()
            ));
        }

        String html = """
            <!DOCTYPE html>
            <html lang="ru">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport"
                      content="width=device-width, initial-scale=1.0">

                <title>Финансовый дашборд</title>

                <style>
                    * {
                        box-sizing: border-box;
                    }

                    body {
                        margin: 0;
                        background: #f1f5f9;
                        color: #0f172a;
                        font-family: Arial, sans-serif;
                    }

                    main {
                        max-width: 900px;
                        margin: 40px auto;
                        padding: 20px;
                    }

                    h1 {
                        margin-bottom: 5px;
                    }

                    .subtitle {
                        color: #64748b;
                        margin-bottom: 30px;
                    }

                    .balance {
                        background: #172554;
                        color: white;
                        border-radius: 20px;
                        padding: 30px;
                        margin-bottom: 20px;
                    }

                    .balance strong {
                        font-size: 40px;
                    }

                    .grid {
                        display: grid;
                        grid-template-columns: repeat(2, 1fr);
                        gap: 20px;
                        margin-bottom: 20px;
                    }

                    .card {
                        background: white;
                        border-radius: 16px;
                        padding: 24px;
                        box-shadow: 0 4px 20px rgba(0,0,0,0.04);
                    }

                    .card h2 {
                        font-size: 18px;
                        margin-top: 0;
                    }

                    .amount {
                        font-size: 28px;
                        font-weight: bold;
                        overflow-wrap: anywhere;
                    }

                    .income {
                        color: #15803d;
                    }

                    .expense {
                        color: #dc2626;
                    }

                    .category {
                        margin: 20px 0;
                    }

                    .category-header {
                        display: flex;
                        justify-content: space-between;
                        gap: 12px;
                        margin-bottom: 10px;
                    }

                    .progress {
                        height: 10px;
                        background: #e2e8f0;
                        border-radius: 10px;
                        overflow: hidden;
                    }

                    .bar {
                        height: 100%%;
                        background: #2563eb;
                        border-radius: 10px;
                    }

                    .categories {
                        margin-bottom: 20px;
                    }

                    footer {
                        text-align: center;
                        color: #64748b;
                        font-size: 13px;
                        margin-top: 30px;
                    }

                    @media (max-width: 600px) {
                        .grid {
                            grid-template-columns: 1fr;
                        }

                        main {
                            margin: 10px auto;
                        }
                    }
                </style>
            </head>

            <body>
                <main>
                    <h1>Финансовый дашборд</h1>
                    <p class="subtitle">Обзор личных финансов</p>

                    <section class="balance">
                        <p>Текущий баланс</p>
                        <strong>%s</strong>
                        <p>Всего операций: %d</p>
                    </section>

                    <div class="grid">
                        <section class="card">
                            <h2>Доходы</h2>
                            <div class="amount income">%s</div>
                        </section>

                        <section class="card">
                            <h2>Расходы</h2>
                            <div class="amount expense">%s</div>
                        </section>
                    </div>

                    <section class="card categories">
                        <h2>Расходы по категориям</h2>
                        %s
                    </section>

                    <div class="grid">
                        <section class="card">
                            <h2>Норма сбережений</h2>
                            <div class="amount">%s%%</div>
                        </section>

                        <section class="card">
                            <h2>Крупнейшая категория расходов</h2>
                            <div class="amount">%s</div>
                        </section>
                    </div>

                    <footer>
                        Java 17 · Maven · GitHub Actions
                        · Демонстрационные данные
                    </footer>
                </main>
            </body>
            </html>
            """.formatted(
                formatMoney(balance),
                transactions.size(),
                formatMoney(income),
                formatMoney(expenses),
                categoryRows.toString(),
                savingsRate.toPlainString().replace('.', ','),
                escapeHtml(largestCategory)
        );

        Files.createDirectories(output.toAbsolutePath().getParent());

        Files.writeString(
                output,
                html,
                StandardCharsets.UTF_8
        );
    }

    private String formatMoney(BigDecimal amount) {

        NumberFormat formatter =
                NumberFormat.getNumberInstance(
                        Locale.forLanguageTag("ru-RU")
                );

        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(2);

        return formatter.format(amount) + " ₽";
    }

    private String escapeHtml(String value) {

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
