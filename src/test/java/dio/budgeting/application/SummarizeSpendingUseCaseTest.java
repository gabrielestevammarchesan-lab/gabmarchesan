package dio.budgeting.application;

import dio.budgeting.application.output.CategoryTotalOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SummarizeSpendingUseCaseTest {

    @Test
    void should_sumSpending_byCategory_and_inTotal() {
        var repository = new InMemoryTransactionRepository();
        repository.save(new Transaction("Mercado", 2500, Category.GROCERIES));
        repository.save(new Transaction("Feira", 1050, Category.GROCERIES));
        repository.save(new Transaction("Farmácia", 4000, Category.PHARMA));

        var summary = new SummarizeSpendingUseCase(repository).execute();

        assertThat(summary.categories()).containsExactly(
                new CategoryTotalOutput("GROCERIES", 35.50),
                new CategoryTotalOutput("PHARMA", 40.00));
        assertThat(summary.total()).isEqualTo(75.50);
    }

    @Test
    void should_returnZero_when_thereAreNoTransactions() {
        var summary = new SummarizeSpendingUseCase(new InMemoryTransactionRepository()).execute();

        assertThat(summary.categories()).isEmpty();
        assertThat(summary.total()).isZero();
    }

    static class InMemoryTransactionRepository implements TransactionRepository {
        private final List<Transaction> transactions = new ArrayList<>();

        @Override
        public Transaction save(Transaction transaction) {
            transactions.add(transaction);
            return transaction;
        }

        @Override
        public List<Transaction> findAllByCategory(Category category) {
            return transactions.stream().filter(t -> t.getCategory() == category).toList();
        }

        @Override
        public List<Transaction> findAll() {
            return List.copyOf(transactions);
        }
    }
}
