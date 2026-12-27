package com.takatrail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistenceTest {
    @TempDir
    Path folder;
    private DatabaseManager database;
    private TransactionManager manager;
    private int userId;

    @BeforeEach
    void openDatabase() throws Exception {
        database = new DatabaseManager(folder.resolve("test.db"));
        database.initializeDatabase();
        manager = new TransactionManager(database);
        userId = database.createUser("Test User", "test", "hash", "salt").getId();
    }

    @Test
    void amountsAndBudgetSurviveSaveAndLoad() throws Exception {
        add("0.10");
        add("999999999999.99");
        database.saveBudget(new Budget(userId, new BigDecimal("0.30")));

        assertEquals(new BigDecimal("1000000000000.09"),
                manager.calculateTotalExpense(manager.getTransactionsForUser(userId)));
        assertEquals(new BigDecimal("0.30"), database.loadBudget(userId).getMonthlyLimit());
    }

    @Test
    void rowsWrittenByTheOldVersionLoadAsTwoPlaces() throws Exception {
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + folder.resolve("test.db"));
             var statement = connection.createStatement()) {
            statement.execute("INSERT INTO transactions(user_id, type, amount, date, category, description) VALUES("
                    + userId + ", 'EXPENSE', 0.30000000000000004, '2026-08-01', 'Food', '')");
        }
        assertEquals(new BigDecimal("0.30"), manager.getTransactionsForUser(userId).get(0).getAmount());
    }

    @Test
    void sampleBackupRestoresAndExportsAgain() throws Exception {
        FileManager files = new FileManager(database);
        var result = files.restoreData(userId, Path.of("sample-data", "sample_input_backup.txt").toFile());
        assertEquals(new FileManager.RestoreResult(5, 0, true), result);

        Path export = folder.resolve("export.txt");
        files.exportData(database.loadBudget(userId), manager.getTransactionsForUser(userId), export.toFile());
        assertEquals(Files.readAllLines(Path.of("sample-data", "sample_expected_export.txt")),
                Files.readAllLines(export));
    }

    @Test
    void badBackupAmountsAreSkipped() throws Exception {
        Path backup = folder.resolve("backup.txt");
        Files.write(backup, List.of("TAKATRAIL_BACKUP_V1", "BUDGET|NaN",
                "TRANSACTION|EXPENSE|abc|2026-08-01|Food|", "TRANSACTION|EXPENSE|-5|2026-08-01|Food|",
                "TRANSACTION|EXPENSE|0.001|2026-08-01|Food|", "TRANSACTION|EXPENSE|5.0|2026-08-01|Food|"));
        assertEquals(new FileManager.RestoreResult(1, 4, false),
                new FileManager(database).restoreData(userId, backup.toFile()));
    }

    @Test
    void invalidTypedAmountsExplainTheProblem() {
        assertEquals("Amount can have at most two decimal places.", messageFor("1.234"));
        assertEquals("Amount must be greater than zero.", messageFor("0"));
        assertEquals("Invalid amount. Please enter a number.", messageFor("ten"));
        assertEquals("Amount is too large.", messageFor("1e999999999"));
        assertEquals("Amount is required.", messageFor(" "));
    }

    private String messageFor(String amount) {
        return assertThrows(InvalidTransactionException.class, () -> add(amount)).getMessage();
    }

    private void add(String amount) throws Exception {
        manager.addTransaction(userId, "Expense", amount, "2026-08-01", "Food", "");
    }
}
