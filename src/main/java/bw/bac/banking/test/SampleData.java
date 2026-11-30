package bw.bac.banking.test;

import bw.bac.banking.controller.*;
import bw.bac.banking.model.BankingException;

/** Inserts 10 sample customers (with accounts) into the database. Run once before the demo. */
public class SampleData {
    public static void main(String[] args) {
        AppContext ctx = new AppContext();
        LoginController login = new LoginController(ctx);
        AccountController accounts = new AccountController(ctx);

        String[][] people = {
            {"Thabo", "Mokoena", "Plot 123, Gaborone", "thabo", "Sefalana Holdings", "Broadhurst, Gaborone"},
            {"Neo", "Kgosi", "Plot 45, Francistown", "neo", "", ""},
            {"Lerato", "Molefe", "Block 8, Gaborone", "lerato", "Choppies", "Main Mall, Gaborone"},
            {"Kabelo", "Sebego", "Plot 77, Maun", "kabelo", "", ""},
            {"Boitumelo", "Dube", "Plot 9, Palapye", "boitumelo", "Debswana", "Orapa"},
            {"Tshepo", "Ramotswe", "Plot 31, Serowe", "tshepo", "", ""},
            {"Onkabetse", "Phiri", "Block 3, Lobatse", "onkabetse", "Botswana Railways", "Lobatse"},
            {"Masego", "Tau", "Plot 12, Kanye", "masego", "", ""},
            {"Gorata", "Seretse", "Plot 56, Gaborone", "gorata", "FNB Botswana", "Fairgrounds, Gaborone"},
            {"Kagiso", "Modise", "Plot 88, Molepolole", "kagiso", "Mascom", "Gaborone"}
        };

        for (String[] p : people) {
            try {
                login.register(p[0], p[1], p[2], p[3], "pass1234", p[4], p[5]);
                login.login(p[3], "pass1234");
                accounts.openAccount("Savings", "1000");
                accounts.openAccount("Investment", "500");
                if (!p[4].isEmpty()) {
                    accounts.openAccount("Cheque", "0");
                    String chq = accounts.getAccountRows().get(2).getAccountNumber();
                    accounts.deposit(chq, "5000");
                }
                login.logout();
                System.out.println("Added " + p[0] + " " + p[1]);
            } catch (BankingException e) {
                System.out.println("Skipped " + p[0] + ": " + e.getMessage());
                login.logout();
            }
        }
        System.out.println("Sample data done. Log in with any username above and password: pass1234");
    }
}
