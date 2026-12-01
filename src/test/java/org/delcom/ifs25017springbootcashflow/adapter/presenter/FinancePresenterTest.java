package org.delcom.ifs25017springbootcashflow.adapter.presenter;

import org.delcom.ifs25017springbootcashflow.domain.entity.Balance;
import org.delcom.ifs25017springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinancePresenterTest {

    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 11, 1, 8, 0);

    private FinancePresenter presenter;

    @BeforeEach
    void setUp() {
        presenter = new FinancePresenter();
    }

    private Transaction income() {
        return new Transaction(1, 1, "Gaji", 1_000_000, TransactionType.INCOME, null, CREATED);
    }

    private Transaction expense() {
        return new Transaction(2, 1, "Makan", 25_000, TransactionType.EXPENSE, null, CREATED);
    }

    @Test
    void formatMoneyUsesThousandSeparatorAndTwoDecimals() {
        assertEquals("Rp 1,000,000.00", presenter.formatMoney(1_000_000));
        assertEquals("Rp 0.00", presenter.formatMoney(0));
        assertEquals("Rp 4,975,000.00", presenter.formatMoney(4_975_000));
    }

    @Test
    void formatTransactionMatchesReferenceFormat() {
        assertEquals("[1] Gaji | Rp 1,000,000.00 | [Pemasukan]", presenter.format(income()));
        assertEquals("[2] Makan | Rp 25,000.00 | [Pengeluaran]", presenter.format(expense()));
        assertEquals("Pengeluaran", presenter.formatType(expense()));
        assertEquals("01/11/2026 08:00", presenter.formatCreatedAt(income()));
    }

    @Test
    void formatBalanceShowsSaldo() {
        assertEquals("Saldo: Rp 4,975,000.00", presenter.formatBalance(new Balance(2, 5_000_000, 25_000)));
    }

    @Test
    void formatListEmptyAndFilled() {
        String empty = presenter.formatList(List.of(), "Header:", "- kosong");
        assertEquals("Header:\n- kosong", empty);

        String filled = presenter.formatList(List.of(income()), "Header:", "- kosong");
        assertTrue(filled.contains("[1] Gaji | Rp 1,000,000.00 | [Pemasukan]"));
    }

    @Test
    void showMessages() {
        Transaction tx = income();
        assertTrue(presenter.showTransactions(List.of()).contains("belum tersedia"));
        assertTrue(presenter.showTransactions(List.of(tx)).contains("Gaji"));
        assertTrue(presenter.showSearchResults(List.of(), "x").contains("tidak ditemukan"));
        assertTrue(presenter.showSearchResults(List.of(tx), "Gaji").contains("Hasil Pencarian"));
        assertTrue(presenter.showSortedTransactions(List.of(tx)).contains("Terurut"));
        assertTrue(presenter.showAddSuccess(tx).contains("Berhasil menambah"));
        assertEquals("Berhasil menghapus transaksi.", presenter.showRemoveSuccess());
        assertEquals("[!] Gagal menghapus transaksi dengan ID: 9.", presenter.showRemoveFailed(9));
        assertEquals("Berhasil mengubah transaksi.", presenter.showUpdateSuccess());
        assertEquals("[!] Gagal mengubah transaksi dengan ID: 8.", presenter.showUpdateFailed(8));
        assertEquals("[!] Pilihan tidak dimengerti.", presenter.showInvalidChoice());
        assertEquals("[!] ID tidak valid!", presenter.showInvalidId());
        assertEquals("[!] Pilihan tidak valid!", presenter.showInvalidSortOption());
        assertTrue(presenter.showInvalidAmount().contains("angka"));
        assertEquals("[!] keterangan kosong", presenter.showValidationError("keterangan kosong"));
    }
}
