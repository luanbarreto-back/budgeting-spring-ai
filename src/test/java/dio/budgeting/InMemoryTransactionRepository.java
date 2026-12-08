package dio.budgeting;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

/** Fake usado nos testes unitários: prova que os use cases não dependem de JPA. */
public class InMemoryTransactionRepository implements TransactionRepository {

    private final List<Transaction> storage = new ArrayList<>();

    @Override
    public Transaction save(Transaction transaction) {
        storage.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findBetween(LocalDate from, LocalDate to) {
        return storage.stream()
                .filter(t -> !t.date().isBefore(from) && !t.date().isAfter(to))
                .sorted(Comparator.comparing(Transaction::date))
                .toList();
    }
}
