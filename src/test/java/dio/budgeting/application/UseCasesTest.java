package dio.budgeting.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dio.budgeting.InMemoryTransactionRepository;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

class UseCasesTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    // "Hoje" fixo: 7 de dezembro de 2026
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-07T15:00:00Z"), ZONE);

    private CreateTransactionUseCase create;
    private ListTransactionsUseCase list;
    private GetBalanceUseCase balance;

    @BeforeEach
    void setUp() {
        var repository = new InMemoryTransactionRepository();
        create = new CreateTransactionUseCase(repository, clock);
        list = new ListTransactionsUseCase(repository, clock);
        balance = new GetBalanceUseCase(repository, clock);
    }

    private void add(TransactionType type, String description, String category, String amount, String date) {
        create.execute(new CreateTransactionUseCase.Command(type, description, category,
                new BigDecimal(amount), date == null ? null : LocalDate.parse(date)));
    }

    @Test
    void createWithoutDateUsesToday() {
        add(TransactionType.EXPENSE, "mercado", "Alimentação", "50", null);

        List<Transaction> all = list.execute(new ListTransactionsUseCase.Query(null, null, null, null));

        assertThat(all).hasSize(1);
        assertThat(all.get(0).date()).isEqualTo(LocalDate.of(2026, 12, 7));
    }

    @Test
    void listDefaultsToCurrentMonthAndFiltersByTypeAndCategoryIgnoringAccents() {
        add(TransactionType.EXPENSE, "mercado", "Alimentação", "50", "2026-12-02");
        add(TransactionType.EXPENSE, "uber", "Transporte", "20", "2026-12-03");
        add(TransactionType.INCOME, "salário", "Salário", "3000", "2026-12-05");
        add(TransactionType.EXPENSE, "cinema", "Lazer", "40", "2026-11-20"); // mês passado

        assertThat(list.execute(new ListTransactionsUseCase.Query(null, null, null, null))).hasSize(3);
        assertThat(list.execute(new ListTransactionsUseCase.Query(null, null, TransactionType.EXPENSE, null)))
                .hasSize(2);
        assertThat(list.execute(new ListTransactionsUseCase.Query(null, null, null, "alimentacao")))
                .extracting(Transaction::description).containsExactly("mercado");
    }

    @Test
    void balanceSumsIncomeExpenseAndGroupsExpensesByCategory() {
        add(TransactionType.INCOME, "salário", "Salário", "3000", "2026-12-01");
        add(TransactionType.EXPENSE, "mercado", "Alimentação", "50.50", "2026-12-02");
        add(TransactionType.EXPENSE, "feira", "Alimentação", "30", "2026-12-04");
        add(TransactionType.EXPENSE, "uber", "Transporte", "20", "2026-12-03");

        BalanceSummary summary = balance.execute(null, null);

        assertThat(summary.totalIncome()).isEqualByComparingTo("3000");
        assertThat(summary.totalExpense()).isEqualByComparingTo("100.50");
        assertThat(summary.balance()).isEqualByComparingTo("2899.50");
        assertThat(summary.expenseByCategory().get("Alimentação")).isEqualByComparingTo("80.50");
        assertThat(summary.expenseByCategory().get("Transporte")).isEqualByComparingTo("20");
    }

    @Test
    void invalidPeriodIsRejected() {
        assertThatThrownBy(() -> balance.execute(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
