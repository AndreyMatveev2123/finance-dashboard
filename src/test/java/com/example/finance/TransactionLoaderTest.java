package com.example.finance;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionLoaderTest {

    @Test
    void shouldLoadTransactionsFromJson() throws IOException {

        TransactionLoader loader = new TransactionLoader();

        List<Transaction> transactions = loader.load();

        assertNotNull(transactions);
        assertEquals(6, transactions.size());
    }

    @Test
    void shouldDeserializeTransactionFields() throws IOException {

        TransactionLoader loader = new TransactionLoader();

        List<Transaction> transactions = loader.load();

        Transaction first = transactions.get(0);

        assertFalse(first.description().isBlank());
        assertFalse(first.category().isBlank());

        assertEquals(
                new BigDecimal("100000"),
                first.amount()
        );

        assertEquals(
                TransactionType.INCOME,
                first.type()
        );
    }
}
