package dio.budgeting.application;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;

@Service
public class ListTransactionsUseCase {

    /** Todos os campos são opcionais. Sem período, vale o mês atual. */
    public record Query(LocalDate from, LocalDate to, TransactionType type, String category) {
    }

    private final TransactionRepository repository;
    private final Clock clock;

    public ListTransactionsUseCase(TransactionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Transaction> execute(Query query) {
        DateRange range = DateRange.resolve(query.from(), query.to(), clock);
        String wantedCategory = TextNormalizer.normalize(query.category());

        return repository.findBetween(range.from(), range.to()).stream()
                .filter(t -> query.type() == null || t.type() == query.type())
                .filter(t -> wantedCategory.isEmpty()
                        || TextNormalizer.normalize(t.category()).equals(wantedCategory))
                .toList();
    }
}
