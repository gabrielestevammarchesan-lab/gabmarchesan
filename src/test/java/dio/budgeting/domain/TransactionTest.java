package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {

    @Test
    void should_createTransaction_when_dataIsValid() {
        var transaction = new Transaction("Mercado", 2500, Category.GROCERIES);

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getAmount()).isEqualTo(2500);
    }

    @Test
    void should_reject_when_descriptionIsBlank() {
        assertThatThrownBy(() -> new Transaction("  ", 2500, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("descrição");
    }

    @Test
    void should_reject_when_amountIsZeroOrNegative() {
        assertThatThrownBy(() -> new Transaction("Mercado", 0, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("valor");
        assertThatThrownBy(() -> new Transaction("Mercado", -100, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void should_reject_when_categoryIsMissing() {
        assertThatThrownBy(() -> new Transaction("Mercado", 2500, null))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("categoria");
    }
}
