package org.delcom.ifs25017springbootcashflow.adapter.presenter;

import org.delcom.ifs25017springbootcashflow.domain.entity.Balance;
import org.delcom.ifs25017springbootcashflow.domain.entity.Transaction;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Presenter yang memformat data dari use case menjadi teks siap tampil.
 * Format uang (Rp 1,000,000.00) bukan tanggung jawab entity, sehingga
 * dipusatkan di sini dan dipakai notifikasi, kartu ringkasan, dan grid.
 */
public class FinancePresenter {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Memformat satu transaksi menjadi baris teks untuk ditampilkan. */
    public String format(Transaction tx) {
        return String.format(
                "[%d] %s | %s | [%s]",
                tx.getId(),
                tx.getDescription(),
                formatMoney(tx.getAmount()),
                formatType(tx)
        );
    }

    /** Memformat jumlah uang menjadi "Rp 1,000,000.00". */
    public String formatMoney(long amount) {
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "Rp " + decimalFormat.format(amount);
    }

    /** Label jenis transaksi (Pemasukan / Pengeluaran). */
    public String formatType(Transaction tx) {
        return tx.getType().label();
    }

    /** Memformat tanggal dibuat. */
    public String formatCreatedAt(Transaction tx) {
        return tx.getCreatedAt().format(DATE_TIME_FORMAT);
    }

    /** Memformat saldo: "Saldo: Rp 4,975,000.00". */
    public String formatBalance(Balance balance) {
        return "Saldo: " + formatMoney(balance.balance());
    }

    /**
     * Memformat daftar transaksi menjadi teks multi-baris.
     * Mengembalikan pesan kosong jika list tidak berisi data.
     */
    public String formatList(List<Transaction> transactions, String header, String emptyMessage) {
        StringBuilder builder = new StringBuilder(header);
        if (transactions.isEmpty()) {
            builder.append('\n').append(emptyMessage);
            return builder.toString();
        }
        String body = transactions.stream()
                .map(this::format)
                .collect(Collectors.joining("\n"));
        builder.append('\n').append(body);
        return builder.toString();
    }

    /** Memformat daftar semua transaksi. */
    public String showTransactions(List<Transaction> transactions) {
        return formatList(transactions, "Daftar Transaksi:", "- Data transaksi belum tersedia!");
    }

    /** Memformat hasil pencarian berdasarkan kata kunci. */
    public String showSearchResults(List<Transaction> transactions, String keyword) {
        return formatList(transactions, "Hasil Pencarian: \"" + keyword + "\"", "- Transaksi tidak ditemukan!");
    }

    /** Memformat daftar transaksi yang sudah diurutkan. */
    public String showSortedTransactions(List<Transaction> transactions) {
        return formatList(transactions, "Daftar Transaksi (Terurut):", "- Data transaksi belum tersedia!");
    }

    /** Pesan sukses setelah menambah transaksi. */
    public String showAddSuccess(Transaction tx) {
        return "Berhasil menambah transaksi: " + format(tx);
    }

    /** Pesan sukses setelah menghapus transaksi. */
    public String showRemoveSuccess() {
        return "Berhasil menghapus transaksi.";
    }

    /** Pesan gagal saat menghapus transaksi. */
    public String showRemoveFailed(int id) {
        return String.format("[!] Gagal menghapus transaksi dengan ID: %d.", id);
    }

    /** Pesan sukses setelah mengubah transaksi. */
    public String showUpdateSuccess() {
        return "Berhasil mengubah transaksi.";
    }

    /** Pesan gagal saat mengubah transaksi. */
    public String showUpdateFailed(int id) {
        return String.format("[!] Gagal mengubah transaksi dengan ID: %d.", id);
    }

    /** Pesan saat pilihan tidak dikenali. */
    public String showInvalidChoice() {
        return "[!] Pilihan tidak dimengerti.";
    }

    /** Pesan saat ID yang dimasukkan tidak valid. */
    public String showInvalidId() {
        return "[!] ID tidak valid!";
    }

    /** Pesan saat opsi pengurutan tidak valid. */
    public String showInvalidSortOption() {
        return "[!] Pilihan tidak valid!";
    }

    /** Pesan saat jumlah yang dimasukkan tidak valid. */
    public String showInvalidAmount() {
        return "[!] Jumlah tidak valid (harus angka lebih dari 0)!";
    }

    /** Pesan validasi umum dari domain. */
    public String showValidationError(String message) {
        return "[!] " + message;
    }
}
