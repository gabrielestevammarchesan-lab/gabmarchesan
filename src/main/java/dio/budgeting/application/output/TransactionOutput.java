package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;

public record TransactionOutput(String id, String description, String category, double value) {
    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(
                transaction.getId().uuid().toString(),
                transaction.getDescription(),
                transaction.getCategory().name(),
                centsToReais(transaction.getAmount()));
    }

    // O valor é armazenado em centavos: 2500 -> 25.00
    static double centsToReais(long amountInCents) {
        return BigDecimal.valueOf(amountInCents, 2).doubleValue();
    }
}
