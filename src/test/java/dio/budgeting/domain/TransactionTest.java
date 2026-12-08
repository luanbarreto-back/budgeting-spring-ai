package dio.budgeting.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TransactionTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 7);

    @Test
    void createsValidTransactionAndNormalizesFields() {
        Transaction t = Transaction.create(TransactionType.EXPENSE, "  mercado ", "  ", new BigDecimal("50"), DATE);

        assertThat(t.description()).isEqualTo("mercado");
        assertThat(t.category()).isEqualTo(Transaction.DEFAULT_CATEGORY);
        assertThat(t.amount()).isEqualByComparingTo("50.00");
        assertThat(t.amount().scale()).isEqualTo(2);
    }

    @Test
    void rejectsZeroOrNegativeAmount() {
        assertThatThrownBy(() -> Transaction.create(TransactionType.EXPENSE, "x", null, BigDecimal.ZERO, DATE))
                .isInstanceOf(InvalidTransactionException.class);
        assertThatThrownBy(() -> Transaction.create(TransactionType.EXPENSE, "x", null, new BigDecimal("-1"), DATE))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void rejectsBlankDescriptionAndMissingType() {
        assertThatThrownBy(() -> Transaction.create(TransactionType.INCOME, "  ", null, BigDecimal.TEN, DATE))
                .isInstanceOf(InvalidTransactionException.class);
        assertThatThrownBy(() -> Transaction.create(null, "salário", null, BigDecimal.TEN, DATE))
                .isInstanceOf(InvalidTransactionException.class);
    }
}
