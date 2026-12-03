package com.example.finance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HtmlGeneratorTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldGenerateHtmlFile() throws IOException {

        List<Transaction> transactions = List.of(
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
                )
        );

        HtmlGenerator generator = new HtmlGenerator();

        Path output = tempDir.resolve("site/index.html");

        generator.generate(transactions, output);

        assertTrue(Files.exists(output));
        assertTrue(Files.size(output) > 0);

        String html = Files.readString(
                output,
                StandardCharsets.UTF_8
        );

        html = html.replace('\u00A0', ' ')
                   .replace('\u202F', ' ');

        assertTrue(html.contains("75 000"));
        assertTrue(html.contains("100 000"));
        assertTrue(html.contains("25 000"));
        assertTrue(html.contains("Квартира"));
    }

    @Test
    void shouldEscapeHtmlSpecialCharacters() throws IOException {

        List<Transaction> transactions = List.of(
                new Transaction(
                        "Покупка",
                        "Еда & напитки",
                        new BigDecimal("1000"),
                        TransactionType.EXPENSE
                )
        );

        HtmlGenerator generator = new HtmlGenerator();

        Path output = tempDir.resolve("index.html");

        generator.generate(transactions, output);

        String html = Files.readString(
                output,
                StandardCharsets.UTF_8
        );

        assertTrue(html.contains("Еда &amp; напитки"));
    }
}
