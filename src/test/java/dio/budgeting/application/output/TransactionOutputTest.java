package dio.budgeting.application.output;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionOutputTest {

    @Test
    void should_convertCentsToReais() {
        var output = TransactionOutput.from(new Transaction("Mercado", 2599, Category.GROCERIES));

        assertThat(output.value()).isEqualTo(25.99);
    }
}
