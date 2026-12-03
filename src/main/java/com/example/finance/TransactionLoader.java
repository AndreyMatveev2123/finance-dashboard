package com.example.finance;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class TransactionLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Transaction> load() throws IOException {

        try (InputStream input = TransactionLoader.class
                .getResourceAsStream("/transactions.json")) {

            if (input == null) {
                throw new IOException("transactions.json not found");
            }

            return objectMapper.readValue(
                    input,
                    new TypeReference<List<Transaction>>() {}
            );
        }
    }
}
