package dio.budgeting.domain;

/** Violação de uma regra de negócio da transação. Vira HTTP 400 na camada web. */
public class InvalidTransactionException extends IllegalArgumentException {

    public InvalidTransactionException(String message) {
        super(message);
    }
}
