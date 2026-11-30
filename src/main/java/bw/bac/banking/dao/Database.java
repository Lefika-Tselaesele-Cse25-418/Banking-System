package bw.bac.banking.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Connection helper and schema creation (H2 embedded database - needs the h2 jar on the classpath). */
public final class Database {
    private static String url = "jdbc:h2:./data/bankdb";

    private Database() { }

    public static void setUrl(String newUrl) { url = newUrl; }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    public static void initSchema() {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS customers ("
                    + "customer_id VARCHAR(10) PRIMARY KEY, first_name VARCHAR(50) NOT NULL, "
                    + "surname VARCHAR(50) NOT NULL, address VARCHAR(120), username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password_hash VARCHAR(64) NOT NULL, employer_name VARCHAR(80), employer_address VARCHAR(120))");
            st.execute("CREATE TABLE IF NOT EXISTS accounts ("
                    + "account_number VARCHAR(12) PRIMARY KEY, account_type VARCHAR(12) NOT NULL, "
                    + "branch VARCHAR(50), balance DOUBLE NOT NULL, "
                    + "customer_id VARCHAR(10) NOT NULL, FOREIGN KEY (customer_id) REFERENCES customers(customer_id))");
            st.execute("CREATE TABLE IF NOT EXISTS transactions ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, account_number VARCHAR(12) NOT NULL, "
                    + "tx_type VARCHAR(20) NOT NULL, amount DOUBLE NOT NULL, balance_after DOUBLE NOT NULL, "
                    + "description VARCHAR(120), tx_time TIMESTAMP NOT NULL, "
                    + "FOREIGN KEY (account_number) REFERENCES accounts(account_number))");
        } catch (SQLException e) {
            throw new DataAccessException("Could not create database schema", e);
        }
    }
}
