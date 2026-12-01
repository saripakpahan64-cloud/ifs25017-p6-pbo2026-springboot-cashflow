package org.delcom.ifs25017springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceTest {

    @Test
    void balanceIsIncomeMinusExpense() {
        Balance balance = new Balance(3, 5_000_000, 25_000);

        assertEquals(3, balance.count());
        assertEquals(4_975_000, balance.balance());
    }

    @Test
    void balanceCanBeNegative() {
        assertEquals(-500, new Balance(1, 0, 500).balance());
    }
}
