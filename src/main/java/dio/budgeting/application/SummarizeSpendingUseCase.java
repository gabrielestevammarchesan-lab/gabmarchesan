package dio.budgeting.application;

import dio.budgeting.application.output.CategoryTotalOutput;
import dio.budgeting.application.output.SpendingSummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class SummarizeSpendingUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeSpendingUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-spending", description = "Resume os gastos: total gasto em cada categoria e total geral, em reais")
    public SpendingSummaryOutput execute() {
        var transactions = transactionRepository.findAll();

        Map<Category, Long> totals = new EnumMap<>(Category.class);
        for (var transaction : transactions) {
            totals.merge(transaction.getCategory(), transaction.getAmount(), Long::sum);
        }

        var categories = totals.entrySet().stream()
                .map(entry -> CategoryTotalOutput.of(entry.getKey(), entry.getValue()))
                .toList();
        var total = transactions.stream().mapToLong(Transaction::getAmount).sum();

        return SpendingSummaryOutput.of(categories, total);
    }
}
