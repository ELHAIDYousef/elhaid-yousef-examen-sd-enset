package net.elhaidyousef.transferservice.commands.exceptions;

/**
 *
 * @author Yousef ELHAID
 */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
