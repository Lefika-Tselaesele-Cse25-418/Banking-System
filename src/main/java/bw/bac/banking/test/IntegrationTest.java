package bw.bac.banking.test;

import bw.bac.banking.controller.*;
import bw.bac.banking.dao.Database;
import bw.bac.banking.model.BankingException;

import java.util.List;

/**
 * Integration test: controller -> model -> DAO -> database, then a fresh AppContext
 * (simulating an app restart) to prove the data really was persisted. Uses an in-memory database.
 */
public class IntegrationTest {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        Database.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");

        AppContext ctx = new AppContext();
        LoginController login = new LoginController(ctx);
        AccountController acc = new AccountController(ctx);

        // 1. Register and log in
        login.register("Test", "User", "Gaborone", "tuser", "secret1", "Test Co", "Plot 1");
        check("Login succeeds", "Test User".equals(login.login("tuser", "secret1")));
        check("Wrong password rejected", throwsBanking(() -> login.login("tuser", "wrong")));

        // 2. Open the three account types
        acc.openAccount("Savings", "1000");
        acc.openAccount("Investment", "600");
        acc.openAccount("Cheque", "0");
        List<AccountRow> rows = acc.getAccountRows();
        check("Three accounts opened", rows.size() == 3);
        String sav = rows.get(0).getAccountNumber(), inv = rows.get(1).getAccountNumber(), chq = rows.get(2).getAccountNumber();
        check("Investment below BWP500 rejected", throwsBanking(() -> acc.openAccount("Investment", "100")));

        // 3. Deposits / withdrawals / rules
        acc.deposit(chq, "500");
        acc.withdraw(chq, "200");
        check("Savings withdrawal blocked", throwsBanking(() -> acc.withdraw(sav, "10")));
        check("Overdraw blocked", throwsBanking(() -> acc.withdraw(chq, "99999")));
        check("Negative deposit blocked", throwsBanking(() -> acc.deposit(sav, "-5")));

        // 4. Interest: savings 0.05%, investment 5%
        acc.processInterests();
        check("Savings balance 1000.50", balance(acc, sav).equals("1000.50"));
        check("Investment balance 630.00", balance(acc, inv).equals("630.00"));
        check("Cheque balance 300.00 (no interest)", balance(acc, chq).equals("300.00"));

        // 5. Persistence: new context re-reads everything from the database
        AppContext fresh = new AppContext();
        LoginController login2 = new LoginController(fresh);
        AccountController acc2 = new AccountController(fresh);
        login2.login("tuser", "secret1");
        check("Accounts reloaded from DB", acc2.getAccountRows().size() == 3);
        check("Balances persisted", balance(acc2, sav).equals("1000.50") && balance(acc2, inv).equals("630.00")
                && balance(acc2, chq).equals("300.00"));
        check("Transaction history persisted", acc2.getStatement(chq).contains("WITHDRAWAL"));

        System.out.println("\nResult: " + passed + " passed, " + failed + " failed");
    }

    private static String balance(AccountController ac, String number) {
        for (AccountRow r : ac.getAccountRows()) if (r.getAccountNumber().equals(number)) return r.getBalance();
        return "n/a";
    }

    private static boolean throwsBanking(Runnable r) {
        try { r.run(); return false; } catch (BankingException e) { return true; }
    }

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
}
