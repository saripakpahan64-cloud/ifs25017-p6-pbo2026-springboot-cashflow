package org.delcom.ifs25017springbootcashflow.usecase;

import org.delcom.ifs25017springbootcashflow.domain.entity.Balance;
import org.delcom.ifs25017springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25017springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25017springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25017springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25017springbootcashflow.domain.repository.ITransactionRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Use case yang menangani logika bisnis aplikasi cashflow.
 * Tidak melakukan I/O — hanya memproses data dan melempar checked exception
 * domain jika operasi tidak valid atau data tidak ditemukan.
 */
public class FinanceUseCase {
    /** Port repository yang di-inject dari luar (Dependency Inversion). */
    private final ITransactionRepository transactionRepository;

    public FinanceUseCase(ITransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /** Mengambil semua transaksi milik satu pengguna, terbaru di atas. */
    public List<Transaction> getTransactionsByUser(int userId) {
        return listTransactions(userId, null, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    /**
     * Mengambil transaksi pengguna dengan pencarian keterangan, filter tipe, dan urutan.
     * Keyword kosong/null diabaikan. Filter/sort null memakai default (semua + terbaru).
     */
    public List<Transaction> listTransactions(
            int userId,
            String keyword,
            TransactionTypeFilter typeFilter,
            SortOption sortOption
    ) {
        TransactionTypeFilter filter = typeFilter == null ? TransactionTypeFilter.ALL : typeFilter;
        SortOption sort = sortOption == null ? SortOption.NEWEST_FIRST : sortOption;

        Stream<Transaction> stream = transactionRepository.findByUserId(userId).stream()
                .filter(filter::matches);

        if (keyword != null && !keyword.isBlank()) {
            String lowerKeyword = keyword.trim().toLowerCase();
            stream = stream.filter(tx -> tx.getDescription().toLowerCase().contains(lowerKeyword));
        }

        return stream.sorted(sort.comparator()).toList();
    }

    /** Mengambil semua transaksi yang tersedia (admin). */
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    /**
     * Menghitung ringkasan keuangan (jumlah, pemasukan, pengeluaran, saldo)
     * dari seluruh transaksi milik satu pengguna.
     */
    public Balance getBalance(int userId) {
        return summarize(transactionRepository.findByUserId(userId));
    }

    /** Menghitung ringkasan keuangan dari daftar transaksi tertentu. */
    public Balance summarize(List<Transaction> transactions) {
        long income = 0;
        long expense = 0;
        for (Transaction tx : transactions) {
            if (tx.isIncome()) {
                income += tx.getAmount();
            } else {
                expense += tx.getAmount();
            }
        }
        return new Balance(transactions.size(), income, expense);
    }

    /**
     * Mengubah teks jumlah menjadi angka positif.
     * Melempar {@link ValidationException} jika kosong, bukan angka, atau tidak positif.
     */
    public long parseAmount(String text) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Jumlah tidak boleh kosong");
        }
        String cleaned = text.trim().replace(".", "").replace(",", "");
        long value;
        try {
            value = Long.parseLong(cleaned);
        } catch (NumberFormatException ex) {
            throw new ValidationException("Jumlah harus berupa angka");
        }
        if (value <= 0) {
            throw new ValidationException("Jumlah harus lebih dari 0");
        }
        return value;
    }

    /** Menambahkan transaksi baru setelah validasi. */
    public Transaction addTransaction(int userId, String description, long amount, TransactionType type)
            throws ValidationException {
        validateDescription(description);
        validateAmount(amount);
        validateType(type);
        return transactionRepository.save(userId, description.trim(), amount, type);
    }

    /** Menghapus transaksi berdasarkan ID; melempar exception jika tidak ditemukan. */
    public void removeTransaction(int id) throws EntityNotFoundException {
        boolean deleted = transactionRepository.deleteById(id);
        if (!deleted) {
            throw new EntityNotFoundException(id);
        }
    }

    /** Menghapus transaksi milik pengguna tertentu. */
    public void removeTransactionForUser(int userId, int id) throws EntityNotFoundException, ValidationException {
        Transaction tx = requireOwnedTransaction(userId, id);
        removeTransaction(tx.getId());
    }

    /**
     * Mengubah keterangan, jumlah, tipe, dan/atau bukti transaksi.
     * Parameter {@code null} berarti field tersebut tidak diubah
     * (kecuali {@code clearProof=true} untuk menghapus bukti).
     */
    public void updateTransaction(
            int id,
            String description,
            Long amount,
            TransactionType type,
            String proofPath,
            boolean clearProof
    ) throws EntityNotFoundException, ValidationException {
        Optional<Transaction> found = transactionRepository.findById(id);
        if (found.isEmpty()) {
            throw new EntityNotFoundException(id);
        }

        Transaction tx = found.get();
        applyUpdates(tx, description, amount, type, proofPath, clearProof);
        transactionRepository.update(tx);
    }

    public void updateTransactionForUser(
            int userId,
            int id,
            String description,
            Long amount,
            TransactionType type,
            String proofPath,
            boolean clearProof
    ) throws EntityNotFoundException, ValidationException {
        Transaction tx = requireOwnedTransaction(userId, id);
        applyUpdates(tx, description, amount, type, proofPath, clearProof);
        transactionRepository.update(tx);
    }

    /** Mencari transaksi pengguna yang keterangannya mengandung kata kunci (case-insensitive), terbaru di atas. */
    public List<Transaction> searchTransactions(int userId, String keyword) {
        return listTransactions(userId, keyword, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    /** Mengurutkan transaksi pengguna sesuai kriteria {@link SortOption} yang dipilih. */
    public List<Transaction> sortTransactions(int userId, SortOption option) {
        return listTransactions(userId, null, TransactionTypeFilter.ALL, option);
    }

    private Transaction requireOwnedTransaction(int userId, int id)
            throws EntityNotFoundException, ValidationException {
        Optional<Transaction> found = transactionRepository.findById(id);
        if (found.isEmpty()) {
            throw new EntityNotFoundException(id);
        }
        Transaction tx = found.get();
        if (tx.getUserId() != userId) {
            throw new ValidationException("Transaksi tidak milik pengguna ini");
        }
        return tx;
    }

    private void applyUpdates(
            Transaction tx,
            String description,
            Long amount,
            TransactionType type,
            String proofPath,
            boolean clearProof
    ) throws ValidationException {
        if (description != null) {
            validateDescription(description);
            tx.changeDescription(description.trim());
        }
        if (amount != null) {
            validateAmount(amount);
            tx.changeAmount(amount);
        }
        if (type != null) {
            tx.changeType(type);
        }
        if (clearProof) {
            tx.changeProofPath(null);
        } else if (proofPath != null) {
            tx.changeProofPath(proofPath);
        }
    }

    private void validateDescription(String description) throws ValidationException {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Keterangan transaksi tidak boleh kosong");
        }
    }

    private void validateAmount(long amount) throws ValidationException {
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih dari 0");
        }
    }

    private void validateType(TransactionType type) throws ValidationException {
        if (type == null) {
            throw new ValidationException("Tipe transaksi tidak boleh kosong");
        }
    }
}
