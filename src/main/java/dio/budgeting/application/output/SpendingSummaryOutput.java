package dio.budgeting.application.output;

import java.util.List;

public record SpendingSummaryOutput(List<CategoryTotalOutput> categories, double total) {
    public static SpendingSummaryOutput of(List<CategoryTotalOutput> categories, long totalInCents) {
        return new SpendingSummaryOutput(categories, TransactionOutput.centsToReais(totalInCents));
    }
}
