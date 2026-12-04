package dio.budgeting.application.output;

import dio.budgeting.domain.Category;

public record CategoryTotalOutput(String category, double total) {
    public static CategoryTotalOutput of(Category category, long amountInCents) {
        return new CategoryTotalOutput(category.name(), TransactionOutput.centsToReais(amountInCents));
    }
}
