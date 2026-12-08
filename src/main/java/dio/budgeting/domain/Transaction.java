package dio.budgeting.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Transação financeira. As regras de validade vivem aqui, no domínio, para valerem
 * tanto para o REST quanto para o Tool Calling da IA.
 */
public record Transaction(
        TransactionId id,
        TransactionType type,
        String description,
        String category,
        BigDecimal amount,
        LocalDate date) {

    public static final String DEFAULT_CATEGORY = "Outros";

    public Transaction {
        Objects.requireNonNull(id, "O id da transação é obrigatório");

        if (type == null) {
            throw new InvalidTransactionException("O tipo da transação é obrigatório (INCOME ou EXPENSE).");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidTransactionException("A descrição da transação é obrigatória.");
        }
        if (amount != null) {
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidTransactionException("O valor da transação deve ser maior que zero.");
        }
        if (date == null) {
            throw new InvalidTransactionException("A data da transação é obrigatória.");
        }

        description = description.trim();
        category = (category == null || category.isBlank()) ? DEFAULT_CATEGORY : category.trim();
    }

    public static Transaction create(TransactionType type, String description, String category,
                                     BigDecimal amount, LocalDate date) {
        return new Transaction(TransactionId.generate(), type, description, category, amount, date);
    }
}
