package org.delcom.ifs25017springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AiGeneratedTransactionTest {

    @Test
    void createsValidAiGeneratedTransaction() {
        AiGeneratedTransaction tx = new AiGeneratedTransaction("  Gaji bulanan  ", 5_000_000, TransactionType.INCOME);

        assertEquals("Gaji bulanan", tx.description());
        assertEquals(5_000_000, tx.amount());
        assertEquals(TransactionType.INCOME, tx.type());
    }

    @Test
    void rejectsEmptyOrNullDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction(null, 100, TransactionType.INCOME));
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("   ", 100, TransactionType.INCOME));
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("Makan", 0, TransactionType.EXPENSE));
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("Makan", -5, TransactionType.EXPENSE));
    }

    @Test
    void rejectsNullType() {
        assertThrows(IllegalArgumentException.class, () -> new AiGeneratedTransaction("Makan", 100, null));
    }
}
