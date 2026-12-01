package org.delcom.ifs25017springbootcashflow.adapter.repository;

import org.delcom.ifs25017springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionRepositoryTest {

    private TransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TransactionRepository();
    }

    @Test
    void saveAssignsIncrementalIds() {
        Transaction first = repository.save(1, "Satu", 100, TransactionType.INCOME);
        Transaction second = repository.save(1, "Dua", 200, TransactionType.EXPENSE);

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals(2, repository.findAll().size());
        assertEquals(2, repository.findByUserId(1).size());
        assertTrue(repository.findByUserId(2).isEmpty());
    }

    @Test
    void findByIdAndDelete() {
        Transaction tx = repository.save(1, "Hapus saya", 100, TransactionType.EXPENSE);

        Optional<Transaction> found = repository.findById(tx.getId());
        assertTrue(found.isPresent());
        assertEquals("Hapus saya", found.get().getDescription());

        assertTrue(repository.deleteById(tx.getId()));
        assertFalse(repository.deleteById(tx.getId()));
        assertTrue(repository.findById(tx.getId()).isEmpty());
    }

    @Test
    void findByPredicateAndUpdateNoOp() {
        repository.save(1, "Beli buku", 100, TransactionType.EXPENSE);
        repository.save(1, "Gaji", 900, TransactionType.INCOME);

        List<Transaction> incomes = repository.findBy(Transaction::isIncome);
        assertEquals(1, incomes.size());

        Transaction tx = incomes.get(0);
        tx.changeDescription("Gaji bulanan");
        repository.update(tx);

        assertEquals("Gaji bulanan", repository.findById(tx.getId()).orElseThrow().getDescription());
    }

    @Test
    void findAllReturnsDefensiveCopy() {
        repository.save(1, "A", 100, TransactionType.INCOME);
        List<Transaction> all = repository.findAll();
        all.clear();
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void saveEntityDirectly() {
        Transaction entity = new Transaction(99, 1, "Manual", 500, TransactionType.INCOME);
        repository.save(entity);
        assertTrue(repository.findById(99).isPresent());
    }
}
