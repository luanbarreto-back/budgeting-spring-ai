package dio.budgeting.infrastructure.ai;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import dio.budgeting.application.BalanceSummary;
import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.GetBalanceUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

/**
 * Ferramentas que o modelo de linguagem pode chamar (Tool Calling).
 *
 * Repare que aqui NÃO há regra de negócio: cada método só traduz os parâmetros
 * que o modelo escolheu e delega para o mesmo use case que o REST usa.
 * Datas viajam como texto ISO (yyyy-MM-dd) para o modelo não errar o formato.
 */
@Component
public class BudgetingTools {

    public record ToolTransaction(String id, String tipo, String descricao, String categoria,
                                  BigDecimal valor, String data) {
        static ToolTransaction from(Transaction t) {
            return new ToolTransaction(t.id().value().toString(), t.type().name(), t.description(),
                    t.category(), t.amount(), t.date().toString());
        }
    }

    public record ToolBalance(String periodoInicio, String periodoFim, BigDecimal totalReceitas,
                              BigDecimal totalDespesas, BigDecimal saldo,
                              Map<String, BigDecimal> despesasPorCategoria) {
        static ToolBalance from(BalanceSummary s) {
            return new ToolBalance(s.from().toString(), s.to().toString(), s.totalIncome(),
                    s.totalExpense(), s.balance(), s.expenseByCategory());
        }
    }

    private final CreateTransactionUseCase createTransaction;
    private final ListTransactionsUseCase listTransactions;
    private final GetBalanceUseCase getBalance;

    public BudgetingTools(CreateTransactionUseCase createTransaction,
                          ListTransactionsUseCase listTransactions,
                          GetBalanceUseCase getBalance) {
        this.createTransaction = createTransaction;
        this.listTransactions = listTransactions;
        this.getBalance = getBalance;
    }

    @Tool(description = "Registra uma nova transação financeira do usuário: uma receita (entrada de dinheiro) "
            + "ou uma despesa (gasto). Use sempre que o usuário disser que gastou, pagou, comprou, recebeu ou ganhou algo.")
    public ToolTransaction registrarTransacao(
            @ToolParam(description = "INCOME para receita/entrada/ganho ou EXPENSE para despesa/gasto") String tipo,
            @ToolParam(description = "Descrição curta, por exemplo: mercado, uber, salário") String descricao,
            @ToolParam(description = "Categoria, por exemplo: Alimentação, Transporte, Moradia, Lazer, Saúde, Salário", required = false) String categoria,
            @ToolParam(description = "Valor em reais, número positivo, por exemplo 50.25") BigDecimal valor,
            @ToolParam(description = "Data no formato yyyy-MM-dd. Omita se o usuário não citou data (será hoje)", required = false) String data) {
        Transaction created = createTransaction.execute(new CreateTransactionUseCase.Command(
                parseType(tipo), descricao, categoria, valor, parseDate(data)));
        return ToolTransaction.from(created);
    }

    @Tool(description = "Lista transações financeiras do usuário em um período, com filtros opcionais de tipo e categoria. "
            + "Use para perguntas como 'quais foram meus gastos' ou 'o que comprei ontem'.")
    public List<ToolTransaction> consultarTransacoes(
            @ToolParam(description = "Data inicial yyyy-MM-dd. Omita para usar o início do mês atual", required = false) String dataInicio,
            @ToolParam(description = "Data final yyyy-MM-dd. Omita para usar o fim do mês atual", required = false) String dataFim,
            @ToolParam(description = "INCOME ou EXPENSE. Omita para trazer os dois", required = false) String tipo,
            @ToolParam(description = "Categoria para filtrar. Omita para trazer todas", required = false) String categoria) {
        TransactionType type = (tipo == null || tipo.isBlank()) ? null : parseType(tipo);
        return listTransactions
                .execute(new ListTransactionsUseCase.Query(parseDate(dataInicio), parseDate(dataFim), type, categoria))
                .stream()
                .map(ToolTransaction::from)
                .toList();
    }

    @Tool(description = "Calcula o total de receitas, o total de despesas, o saldo e as despesas por categoria de um período. "
            + "Use para perguntas como 'quanto gastei', 'qual meu saldo' ou 'quanto gastei com mercado'.")
    public ToolBalance consultarSaldo(
            @ToolParam(description = "Data inicial yyyy-MM-dd. Omita para usar o início do mês atual", required = false) String dataInicio,
            @ToolParam(description = "Data final yyyy-MM-dd. Omita para usar o fim do mês atual", required = false) String dataFim) {
        return ToolBalance.from(getBalance.execute(parseDate(dataInicio), parseDate(dataFim)));
    }

    // --- helpers: entradas do modelo são "sujas", então convertemos com mensagens claras ---

    static TransactionType parseType(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Tipo da transação não informado. Use INCOME ou EXPENSE.");
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "INCOME", "RECEITA", "ENTRADA" -> TransactionType.INCOME;
            case "EXPENSE", "DESPESA", "GASTO", "SAIDA", "SAÍDA" -> TransactionType.EXPENSE;
            default -> throw new IllegalArgumentException(
                    "Tipo inválido: '" + value + "'. Use INCOME ou EXPENSE.");
        };
    }

    static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data inválida: '" + value + "'. Use o formato yyyy-MM-dd.");
        }
    }
}
