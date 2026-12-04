package dio.budgeting.infrastructure.http.response;

import dio.budgeting.application.output.SpendingSummaryOutput;

import java.util.List;

public record SpendingSummaryResponse(List<CategoryTotal> categories, double total) {
    public record CategoryTotal(String category, double total) {
    }

    public static SpendingSummaryResponse from(SpendingSummaryOutput output) {
        var categories = output.categories().stream()
                .map(category -> new CategoryTotal(category.category(), category.total()))
                .toList();
        return new SpendingSummaryResponse(categories, output.total());
    }
}
