package dio.budgeting.domain;

import java.time.LocalDate;
import java.util.List;

/** Contrato de persistência. A implementação (JPA) fica na infraestrutura. */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    /** Transações com data entre {@code from} e {@code to}, ambas inclusivas, da mais antiga para a mais nova. */
    List<Transaction> findBetween(LocalDate from, LocalDate to);
}
