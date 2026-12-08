package dio.budgeting.domain;

import java.util.Objects;
import java.util.UUID;

/** Identificador fortemente tipado: evita misturar o ID de uma transação com qualquer outro UUID. */
public record TransactionId(UUID value) {

    public TransactionId {
        Objects.requireNonNull(value, "O id da transação é obrigatório");
    }

    public static TransactionId generate() {
        return new TransactionId(UUID.randomUUID());
    }

    public static TransactionId of(String value) {
        return new TransactionId(UUID.fromString(value));
    }
}
