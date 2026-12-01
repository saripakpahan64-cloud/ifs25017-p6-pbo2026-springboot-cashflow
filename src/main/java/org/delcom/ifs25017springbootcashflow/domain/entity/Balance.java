package org.delcom.ifs25017springbootcashflow.domain.entity;

/**
 * Ringkasan keuangan: jumlah transaksi, total pemasukan, dan total pengeluaran.
 * Saldo dihitung dari selisih pemasukan dan pengeluaran.
 */
public record Balance(int count, long totalIncome, long totalExpense) {

    /** Saldo = total pemasukan - total pengeluaran (bisa negatif). */
    public long balance() {
        return totalIncome - totalExpense;
    }
}
