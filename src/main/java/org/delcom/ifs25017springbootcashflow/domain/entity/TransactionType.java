package org.delcom.ifs25017springbootcashflow.domain.entity;

/**
 * Jenis transaksi keuangan: pemasukan atau pengeluaran.
 */
public enum TransactionType {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    /** Label bahasa Indonesia untuk ditampilkan di UI. */
    public String label() {
        return label;
    }

    /**
     * Mengubah teks (INCOME/EXPENSE, Pemasukan/Pengeluaran) menjadi enum.
     * Mengembalikan null jika teks tidak dikenali.
     */
    public static TransactionType fromText(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim().toUpperCase();
        return switch (value) {
            case "INCOME", "PEMASUKAN" -> INCOME;
            case "EXPENSE", "PENGELUARAN" -> EXPENSE;
            default -> null;
        };
    }
}
