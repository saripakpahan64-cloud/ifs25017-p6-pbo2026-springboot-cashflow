package org.delcom.ifs25017springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransactionTypeTest {

    @Test
    void labelsAreReadable() {
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
    }

    @Test
    void fromTextParsesEnglishAndIndonesian() {
        assertEquals(TransactionType.INCOME, TransactionType.fromText("income"));
        assertEquals(TransactionType.INCOME, TransactionType.fromText(" Pemasukan "));
        assertEquals(TransactionType.EXPENSE, TransactionType.fromText("EXPENSE"));
        assertEquals(TransactionType.EXPENSE, TransactionType.fromText("pengeluaran"));
    }

    @Test
    void fromTextReturnsNullForUnknown() {
        assertNull(TransactionType.fromText(null));
        assertNull(TransactionType.fromText("lainnya"));
    }
}
