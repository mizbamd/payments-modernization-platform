package io.reference.fintech.ledger.command;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String account) {
        super("Insufficient funds in account " + account);
    }
}
