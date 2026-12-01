package org.delcom.ifs25017springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionTest {

    @Test
    void constructorDefaultsWithoutProof() {
        Transaction tx = new Transaction(1, 10, "Gaji", 5_000_000, TransactionType.INCOME);

        assertEquals(1, tx.getId());
        assertEquals(10, tx.getUserId());
        assertEquals("Gaji", tx.getDescription());
        assertEquals(5_000_000, tx.getAmount());
        assertEquals(TransactionType.INCOME, tx.getType());
        assertNull(tx.getProofPath());
        assertNotNull(tx.getCreatedAt());
        assertTrue(tx.isIncome());
        assertFalse(tx.isExpense());
    }

    @Test
    void fullConstructorHandlesNullDescription() {
        LocalDateTime created = LocalDateTime.of(2026, 11, 1, 8, 0);
        Transaction tx = new Transaction(2, 10, null, 1000, TransactionType.EXPENSE, "proofs/a.png", created);

        assertEquals("", tx.getDescription());
        assertEquals("proofs/a.png", tx.getProofPath());
        assertEquals(created, tx.getCreatedAt());
        assertTrue(tx.isExpense());
        assertFalse(tx.isIncome());
    }

    @Test
    void signedAmountDependsOnType() {
        Transaction income = new Transaction(1, 1, "Gaji", 1000, TransactionType.INCOME);
        Transaction expense = new Transaction(2, 1, "Makan", 400, TransactionType.EXPENSE);

        assertEquals(1000, income.signedAmount());
        assertEquals(-400, expense.signedAmount());
    }

    @Test
    void changeDescriptionAmountTypeAndProof() {
        Transaction tx = new Transaction(3, 10, "Lama", 100, TransactionType.EXPENSE);

        tx.changeDescription("Baru");
        tx.changeAmount(250);
        tx.changeType(TransactionType.INCOME);
        tx.changeProofPath("proofs/x.png");

        assertEquals("Baru", tx.getDescription());
        assertEquals(250, tx.getAmount());
        assertEquals(TransactionType.INCOME, tx.getType());
        assertEquals("proofs/x.png", tx.getProofPath());

        tx.changeDescription(null);
        assertEquals("", tx.getDescription());
    }
}
