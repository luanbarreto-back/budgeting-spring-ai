package dio.budgeting.infrastructure.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

public record TransactionResponse(
        UUID id,
        TransactionType type,
        String description,
        String category,
        BigDecimal amount,
        LocalDate date) {

    static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.id().value(), t.type(), t.description(), t.category(),
                t.amount(), t.date());
    }
}
