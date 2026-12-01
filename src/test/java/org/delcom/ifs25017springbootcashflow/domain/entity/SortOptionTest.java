package org.delcom.ifs25017springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortOptionTest {

    @Test
    void sortsByDescriptionAscendingAndDescending() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction(1, 1, "Beta", 100, TransactionType.EXPENSE));
        list.add(new Transaction(2, 1, "Alpha", 100, TransactionType.EXPENSE));

        list.sort(SortOption.DESCRIPTION_ASC.comparator());
        assertEquals("Alpha", list.get(0).getDescription());

        list.sort(SortOption.DESCRIPTION_DESC.comparator());
        assertEquals("Beta", list.get(0).getDescription());
    }

    @Test
    void sortsByAmount() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction(1, 1, "Kecil", 100, TransactionType.EXPENSE));
        list.add(new Transaction(2, 1, "Besar", 900, TransactionType.INCOME));

        list.sort(SortOption.AMOUNT_DESC.comparator());
        assertEquals("Besar", list.get(0).getDescription());

        list.sort(SortOption.AMOUNT_ASC.comparator());
        assertEquals("Kecil", list.get(0).getDescription());
    }

    @Test
    void sortsByNewestAndOldest() {
        LocalDateTime older = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime newer = LocalDateTime.of(2026, 1, 2, 8, 0);

        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction(1, 1, "Lama", 100, TransactionType.EXPENSE, null, older));
        list.add(new Transaction(2, 1, "Baru", 100, TransactionType.EXPENSE, null, newer));

        list.sort(SortOption.NEWEST_FIRST.comparator());
        assertEquals("Baru", list.get(0).getDescription());

        list.sort(SortOption.OLDEST_FIRST.comparator());
        assertEquals("Lama", list.get(0).getDescription());
    }

    @Test
    void labelsAreReadable() {
        assertEquals("Terbaru", SortOption.NEWEST_FIRST.label());
        assertEquals("Terlama", SortOption.OLDEST_FIRST.label());
        assertEquals("Jumlah terbesar", SortOption.AMOUNT_DESC.label());
        assertEquals("Jumlah terkecil", SortOption.AMOUNT_ASC.label());
        assertEquals("Keterangan A-Z", SortOption.DESCRIPTION_ASC.label());
        assertEquals("Keterangan Z-A", SortOption.DESCRIPTION_DESC.label());
    }
}
