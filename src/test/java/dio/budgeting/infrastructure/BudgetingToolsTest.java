package dio.budgeting.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import dio.budgeting.InMemoryTransactionRepository;
import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.GetBalanceUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.infrastructure.ai.BudgetingTools;

/** Testa as tools exatamente como o modelo as chamaria — mas sem precisar da OpenAI. */
class BudgetingToolsTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-07T15:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final BudgetingTools tools = new BudgetingTools(
            new CreateTransactionUseCase(repository, clock),
            new ListTransactionsUseCase(repository, clock),
            new GetBalanceUseCase(repository, clock));

    @Test
    void registersAndQueriesThroughTools() {
        var saved = tools.registrarTransacao("EXPENSE", "mercado", "Alimentação", new BigDecimal("50"), null);
        assertThat(saved.data()).isEqualTo("2026-12-07");

        tools.registrarTransacao("receita", "salário", "Salário", new BigDecimal("3000"), "2026-12-05");

        assertThat(tools.consultarTransacoes(null, null, "EXPENSE", null)).hasSize(1);
        assertThat(tools.consultarSaldo(null, null).saldo()).isEqualByComparingTo("2950");
    }

    @Test
    void badInputFromTheModelBecomesClearError() {
        assertThatThrownBy(() -> tools.registrarTransacao("???", "x", null, BigDecimal.TEN, null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Tipo inválido");
        assertThatThrownBy(() -> tools.registrarTransacao("EXPENSE", "x", null, BigDecimal.TEN, "ontem"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("yyyy-MM-dd");
        assertThatThrownBy(() -> tools.registrarTransacao("EXPENSE", "x", null, new BigDecimal("-5"), null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
