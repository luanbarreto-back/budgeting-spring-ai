package dio.budgeting.application;

import java.time.Clock;
import java.time.LocalDate;

/** Período de consulta. Se não informado, assume o mês atual inteiro. */
public record DateRange(LocalDate from, LocalDate to) {

    public DateRange {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("A data inicial não pode ser depois da data final.");
        }
    }

    public static DateRange resolve(LocalDate from, LocalDate to, Clock clock) {
        LocalDate today = LocalDate.now(clock);
        LocalDate start = from != null ? from : (to != null ? to.withDayOfMonth(1) : today.withDayOfMonth(1));
        LocalDate end = to != null ? to : (from != null ? from.withDayOfMonth(from.lengthOfMonth())
                : today.withDayOfMonth(today.lengthOfMonth()));
        return new DateRange(start, end);
    }
}
