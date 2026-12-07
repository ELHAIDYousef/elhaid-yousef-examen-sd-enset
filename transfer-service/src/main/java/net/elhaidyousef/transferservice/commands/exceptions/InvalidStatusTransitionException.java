package net.elhaidyousef.transferservice.commands.exceptions;

/**
 *
 * @author Yousef ELHAID
 */
public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
