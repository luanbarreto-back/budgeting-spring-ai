package dio.budgeting.infrastructure.web;

import java.math.BigDecimal;
import java.time.LocalDate;

import dio.budgeting.domain.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTransactionRequest(
        @NotNull(message = "type é obrigatório (INCOME ou EXPENSE)") TransactionType type,
        @NotBlank(message = "description é obrigatória") String description,
        String category,
        @NotNull(message = "amount é obrigatório") @Positive(message = "amount deve ser maior que zero") BigDecimal amount,
        LocalDate date) {
}
