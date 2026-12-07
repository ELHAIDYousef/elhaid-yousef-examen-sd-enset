package net.elhaidyousef.transferservice.enums;

/**
 *
 * @author Yousef ELHAID
 */
public enum TransferStatus {
    PENDING, EXECUTED, REJECTED, CANCELED;

    public boolean canTransitionTo(TransferStatus next) {
        return this == PENDING && next != PENDING;
    }
}
