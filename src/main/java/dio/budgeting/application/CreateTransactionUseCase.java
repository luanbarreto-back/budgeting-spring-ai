package dio.budgeting.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;

@Service
public class CreateTransactionUseCase {

    public record Command(TransactionType type, String description, String category,
                          BigDecimal amount, LocalDate date) {
    }

    private final TransactionRepository repository;
    private final Clock clock;

    public CreateTransactionUseCase(TransactionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public Transaction execute(Command command) {
        LocalDate date = command.date() != null ? command.date() : LocalDate.now(clock);
        Transaction transaction = Transaction.create(
                command.type(), command.description(), command.category(), command.amount(), date);
        return repository.save(transaction);
    }
}
