package net.elhaidyousef.transferservice.commands.exceptions;

/**
 *
 * @author Yousef ELHAID
 */
public class InvalidAmountException extends RuntimeException {
    public InvalidAmountException(String message) {
        super(message);
    }
}
