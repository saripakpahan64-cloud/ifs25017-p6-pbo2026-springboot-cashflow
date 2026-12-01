package org.delcom.ifs25017springbootcashflow.adapter.repository;

import org.delcom.ifs25017springbootcashflow.domain.entity.Role;
import org.delcom.ifs25017springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25017springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25017springbootcashflow.domain.entity.User;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoryTest {

    private JdbcUserRepository userRepository;
    private JdbcTransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        DataSource dataSource = createDataSource();
        SchemaInitializer.initialize(dataSource);
        userRepository = new JdbcUserRepository(dataSource);
        transactionRepository = new JdbcTransactionRepository(dataSource);
    }

    private DataSource createDataSource() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:jdbc_repo_" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    @Test
    void userCrudAndFinders() {
        User saved = userRepository.saveNew("andi", "hash", "Andi", Role.USER);
        assertTrue(saved.getId() > 0);

        assertTrue(userRepository.findByUsername("ANDI").isPresent());
        assertEquals(1, userRepository.findAll().size());
        assertTrue(userRepository.findById(saved.getId()).isPresent());
        assertTrue(userRepository.findBy(user -> user.getUsername().equals("andi")).size() == 1);

        saved.changeFullName("Andi Baru");
        saved.changePhotoPath("profiles/a.png");
        userRepository.update(saved);
        assertEquals("Andi Baru", userRepository.findById(saved.getId()).orElseThrow().getFullName());

        User viaSave = userRepository.save(new User(0, "budi", "h", "Budi", Role.USER, null));
        assertTrue(viaSave.getId() > 0);

        assertTrue(userRepository.deleteById(viaSave.getId()));
        assertFalse(userRepository.deleteById(viaSave.getId()));
        assertTrue(userRepository.findByUsername("tidakada").isEmpty());
        assertTrue(userRepository.findById(999).isEmpty());
    }

    @Test
    void transactionCrudAndFinders() {
        User owner = userRepository.saveNew("owner", "hash", "Owner", Role.USER);
        Transaction created = transactionRepository.save(owner.getId(), "Gaji", 5_000_000, TransactionType.INCOME);
        assertEquals("Gaji", created.getDescription());
        assertEquals(5_000_000, created.getAmount());
        assertEquals(TransactionType.INCOME, created.getType());
        Transaction expense = transactionRepository.save(owner.getId(), "Makan", 25_000, TransactionType.EXPENSE);
        assertEquals(TransactionType.EXPENSE, expense.getType());

        Transaction viaEntity = transactionRepository.save(
                new Transaction(0, owner.getId(), "Lain", 100, TransactionType.EXPENSE));
        assertTrue(viaEntity.getId() > 0);

        assertEquals(3, transactionRepository.findAll().size());
        assertEquals(3, transactionRepository.findByUserId(owner.getId()).size());
        assertTrue(transactionRepository.findById(created.getId()).isPresent());
        assertTrue(transactionRepository.findById(999).isEmpty());
        assertEquals(1, transactionRepository.findBy(tx -> tx.getDescription().equals("Gaji")).size());

        // daftar default: terbaru di atas
        List<Transaction> ordered = transactionRepository.findAll();
        assertEquals(viaEntity.getId(), ordered.get(0).getId());

        created.changeDescription("Gaji Baru");
        created.changeAmount(6_000_000);
        created.changeType(TransactionType.EXPENSE);
        created.changeProofPath("proofs/x.png");
        transactionRepository.update(created);
        Transaction updated = transactionRepository.findById(created.getId()).orElseThrow();
        assertEquals("Gaji Baru", updated.getDescription());
        assertEquals(6_000_000, updated.getAmount());
        assertEquals(TransactionType.EXPENSE, updated.getType());
        assertEquals("proofs/x.png", updated.getProofPath());

        assertTrue(transactionRepository.deleteById(created.getId()));
        assertFalse(transactionRepository.deleteById(created.getId()));
        List<Transaction> remaining = transactionRepository.findByUserId(owner.getId());
        assertEquals(2, remaining.size());
    }
}
