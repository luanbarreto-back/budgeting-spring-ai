package dio.budgeting.infrastructure.web;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dio.budgeting.application.BalanceSummary;
import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.GetBalanceUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;
import jakarta.validation.Valid;

/** Adaptador HTTP: só traduz requisição/resposta e delega para os use cases. */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final CreateTransactionUseCase createTransaction;
    private final ListTransactionsUseCase listTransactions;
    private final GetBalanceUseCase getBalance;

    public TransactionController(CreateTransactionUseCase createTransaction,
                                 ListTransactionsUseCase listTransactions,
                                 GetBalanceUseCase getBalance) {
        this.createTransaction = createTransaction;
        this.listTransactions = listTransactions;
        this.getBalance = getBalance;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody CreateTransactionRequest request) {
        Transaction created = createTransaction.execute(new CreateTransactionUseCase.Command(
                request.type(), request.description(), request.category(), request.amount(), request.date()));
        return ResponseEntity
                .created(URI.create("/api/transactions/" + created.id().value()))
                .body(TransactionResponse.from(created));
    }

    @GetMapping
    public List<TransactionResponse> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category) {
        return listTransactions.execute(new ListTransactionsUseCase.Query(from, to, type, category)).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @GetMapping("/balance")
    public BalanceSummary balance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return getBalance.execute(from, to);
    }
}
