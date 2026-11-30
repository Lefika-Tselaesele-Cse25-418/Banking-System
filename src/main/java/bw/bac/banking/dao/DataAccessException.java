package bw.bac.banking.dao;

import bw.bac.banking.model.BankingException;

public class DataAccessException extends BankingException {
    public DataAccessException(String message, Throwable cause) {
        super(message + ": " + cause.getMessage());
    }
}
