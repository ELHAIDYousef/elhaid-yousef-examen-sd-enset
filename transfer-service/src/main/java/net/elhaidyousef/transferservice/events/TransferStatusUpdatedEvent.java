package net.elhaidyousef.transferservice.events;

import lombok.Getter;
import net.elhaidyousef.transferservice.enums.TransferStatus;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
public class TransferStatusUpdatedEvent extends BaseEvent<String> {
    private TransferStatus status;

    public TransferStatusUpdatedEvent(String id, TransferStatus status) {
        super(id);
        this.status = status;
    }
}
