package org.delcom.ifs25017springbootcashflow.usecase;

import org.delcom.ifs25017springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25017springbootcashflow.domain.entity.Balance;
import org.delcom.ifs25017springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25017springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25017springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25017springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceUseCaseTest {

    private static final int USER_A = 1;
    private static final int USER_B = 2;

    private FinanceUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new FinanceUseCase(new TransactionRepository());
    }

    @Test
    void addAndGetTransactionsByUser() throws ValidationException {
        Transaction tx = useCase.addTransaction(USER_A, "  Gaji  ", 5_000_000, TransactionType.INCOME);
        assertEquals(1, tx.getId());
        assertEquals(USER_A, tx.getUserId());
        assertEquals("Gaji", tx.getDescription());
        assertEquals(1, useCase.getTransactionsByUser(USER_A).size());
        assertTrue(useCase.getTransactionsByUser(USER_B).isEmpty());
        assertEquals(1, useCase.getAllTransactions().size());
    }

    @Test
    void addTransactionValidatesInput() {
        assertThrows(ValidationException.class,
                () -> useCase.addTransaction(USER_A, " ", 100, TransactionType.INCOME));
        assertThrows(ValidationException.class,
                () -> useCase.addTransaction(USER_A, null, 100, TransactionType.INCOME));
        assertThrows(ValidationException.class,
                () -> useCase.addTransaction(USER_A, "Makan", 0, TransactionType.EXPENSE));
        assertThrows(ValidationException.class,
                () -> useCase.addTransaction(USER_A, "Makan", -10, TransactionType.EXPENSE));
        assertThrows(ValidationException.class,
                () -> useCase.addTransaction(USER_A, "Makan", 100, null));
    }

    @Test
    void parseAmountAcceptsDigitsAndSeparators() throws Exception {
        assertEquals(25000, useCase.parseAmount("25000"));
        assertEquals(1_500_000, useCase.parseAmount(" 1.500.000 "));
        assertEquals(1_500_000, useCase.parseAmount("1,500,000"));
    }

    @Test
    void parseAmountRejectsInvalid() {
        assertThrows(ValidationException.class, () -> useCase.parseAmount(null));
        assertThrows(ValidationException.class, () -> useCase.parseAmount("   "));
        assertThrows(ValidationException.class, () -> useCase.parseAmount("abc"));
        assertThrows(ValidationException.class, () -> useCase.parseAmount("0"));
        assertThrows(ValidationException.class, () -> useCase.parseAmount("-5000"));
    }

    @Test
    void balanceAddsIncomeAndSubtractsExpense() throws Exception {
        useCase.addTransaction(USER_A, "Gaji", 5_000_000, TransactionType.INCOME);
        useCase.addTransaction(USER_A, "Makan", 25_000, TransactionType.EXPENSE);
        useCase.addTransaction(USER_B, "Lain", 999, TransactionType.INCOME);

        Balance balance = useCase.getBalance(USER_A);
        assertEquals(2, balance.count());
        assertEquals(5_000_000, balance.totalIncome());
        assertEquals(25_000, balance.totalExpense());
        assertEquals(4_975_000, balance.balance());

        Balance empty = useCase.summarize(List.of());
        assertEquals(0, empty.count());
        assertEquals(0, empty.balance());
    }

    @Test
    void balanceStaysConsistentAfterRemove() throws Exception {
        Transaction income = useCase.addTransaction(USER_A, "Gaji", 1000, TransactionType.INCOME);
        useCase.addTransaction(USER_A, "Makan", 400, TransactionType.EXPENSE);
        assertEquals(600, useCase.getBalance(USER_A).balance());

        useCase.removeTransactionForUser(USER_A, income.getId());
        assertEquals(-400, useCase.getBalance(USER_A).balance());
    }

    @Test
    void removeTransactionSuccessAndNotFound() throws Exception {
        Transaction tx = useCase.addTransaction(USER_A, "Hapus", 100, TransactionType.EXPENSE);
        useCase.removeTransactionForUser(USER_A, tx.getId());
        assertTrue(useCase.getTransactionsByUser(USER_A).isEmpty());

        EntityNotFoundException ex =
                assertThrows(EntityNotFoundException.class, () -> useCase.removeTransaction(99));
        assertEquals(99, ex.getId());
    }

    @Test
    void removeTransactionRejectsOtherOwner() throws Exception {
        Transaction tx = useCase.addTransaction(USER_A, "Milik A", 100, TransactionType.EXPENSE);
        assertThrows(ValidationException.class, () -> useCase.removeTransactionForUser(USER_B, tx.getId()));
    }

    @Test
    void updateTransactionPartialAndValidation() throws Exception {
        Transaction tx = useCase.addTransaction(USER_A, "Lama", 100, TransactionType.EXPENSE);

        useCase.updateTransactionForUser(
                USER_A, tx.getId(), "Baru", 500L, TransactionType.INCOME, "proofs/a.png", false);
        Transaction updated = useCase.getTransactionsByUser(USER_A).get(0);
        assertEquals("Baru", updated.getDescription());
        assertEquals(500, updated.getAmount());
        assertEquals(TransactionType.INCOME, updated.getType());
        assertEquals("proofs/a.png", updated.getProofPath());

        useCase.updateTransactionForUser(USER_A, tx.getId(), null, null, null, null, true);
        assertNull(useCase.getTransactionsByUser(USER_A).get(0).getProofPath());

        useCase.updateTransaction(tx.getId(), "Hanya Keterangan", null, null, null, false);
        assertEquals("Hanya Keterangan", useCase.getTransactionsByUser(USER_A).get(0).getDescription());

        useCase.updateTransaction(tx.getId(), null, null, null, null, false);
        assertEquals("Hanya Keterangan", useCase.getTransactionsByUser(USER_A).get(0).getDescription());

        assertThrows(ValidationException.class,
                () -> useCase.updateTransaction(tx.getId(), "  ", null, null, null, false));
        assertThrows(ValidationException.class,
                () -> useCase.updateTransaction(tx.getId(), null, 0L, null, null, false));
        assertThrows(EntityNotFoundException.class,
                () -> useCase.updateTransaction(999, "X", null, null, null, false));
        assertThrows(ValidationException.class, () ->
                useCase.updateTransactionForUser(USER_B, tx.getId(), "X", null, null, null, false));
        assertThrows(EntityNotFoundException.class, () ->
                useCase.updateTransactionForUser(USER_A, 999, "X", null, null, null, false));
        assertThrows(EntityNotFoundException.class, () ->
                useCase.removeTransactionForUser(USER_A, 999));
    }

    @Test
    void searchAndSortTransactions() throws Exception {
        useCase.addTransaction(USER_A, "Alpha Gaji", 900, TransactionType.INCOME);
        useCase.addTransaction(USER_A, "Beta Makan", 100, TransactionType.EXPENSE);

        List<Transaction> search = useCase.searchTransactions(USER_A, "alpha");
        assertEquals(1, search.size());
        assertEquals("Alpha Gaji", search.get(0).getDescription());

        List<Transaction> descAsc = useCase.sortTransactions(USER_A, SortOption.DESCRIPTION_ASC);
        assertEquals("Alpha Gaji", descAsc.get(0).getDescription());

        List<Transaction> amountAsc = useCase.sortTransactions(USER_A, SortOption.AMOUNT_ASC);
        assertEquals("Beta Makan", amountAsc.get(0).getDescription());
    }

    @Test
    void listTransactionsFiltersAndDefaultsToNewest() throws Exception {
        Transaction first = useCase.addTransaction(USER_A, "Pertama", 1000, TransactionType.INCOME);
        Transaction second = useCase.addTransaction(USER_A, "Kedua", 200, TransactionType.EXPENSE);

        List<Transaction> newest = useCase.getTransactionsByUser(USER_A);
        assertEquals(second.getId(), newest.get(0).getId());

        List<Transaction> income = useCase.listTransactions(
                USER_A, null, TransactionTypeFilter.INCOME, SortOption.NEWEST_FIRST);
        assertEquals(1, income.size());
        assertEquals(first.getId(), income.get(0).getId());

        List<Transaction> expense = useCase.listTransactions(
                USER_A, null, TransactionTypeFilter.EXPENSE, SortOption.NEWEST_FIRST);
        assertEquals(1, expense.size());
        assertEquals("Kedua", expense.get(0).getDescription());

        List<Transaction> keyword = useCase.listTransactions(
                USER_A, "ked", TransactionTypeFilter.EXPENSE, SortOption.DESCRIPTION_ASC);
        assertEquals(1, keyword.size());

        List<Transaction> blankKeyword = useCase.listTransactions(
                USER_A, "   ", TransactionTypeFilter.ALL, SortOption.OLDEST_FIRST);
        assertEquals(2, blankKeyword.size());

        List<Transaction> defaults = useCase.listTransactions(USER_A, null, null, null);
        assertEquals(second.getId(), defaults.get(0).getId());
        assertEquals(2, defaults.size());
    }
}
