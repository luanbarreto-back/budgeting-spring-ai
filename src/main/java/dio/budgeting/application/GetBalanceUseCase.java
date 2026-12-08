package dio.budgeting.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;

/** Calcula receitas, despesas, saldo e despesas por categoria de um período. */
@Service
public class GetBalanceUseCase {

    private final TransactionRepository repository;
    private final Clock clock;

    public GetBalanceUseCase(TransactionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public BalanceSummary execute(LocalDate from, LocalDate to) {
        DateRange range = DateRange.resolve(from, to, clock);
        List<Transaction> transactions = repository.findBetween(range.from(), range.to());

        BigDecimal income = sum(transactions, TransactionType.INCOME);
        BigDecimal expense = sum(transactions, TransactionType.EXPENSE);

        Map<String, BigDecimal> expenseByCategory = transactions.stream()
                .filter(t -> t.type() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::category, TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)));

        return new BalanceSummary(range.from(), range.to(), income, expense,
                income.subtract(expense), expenseByCategory);
    }

    private static BigDecimal sum(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(t -> t.type() == type)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
