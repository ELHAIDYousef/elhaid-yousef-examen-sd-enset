package net.elhaidyousef.transferservice.events;

import lombok.Getter;
import net.elhaidyousef.transferservice.enums.TransferStatus;
import net.elhaidyousef.transferservice.enums.TransferType;

import java.time.Instant;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
public class TransferCreatedEvent extends BaseEvent<String> {
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private Instant date;
    private TransferType type;
    private TransferStatus status;

    public TransferCreatedEvent(String id, String beneficiaryId, String sourceRib, double amount, String description,
                                Instant date, TransferType type, TransferStatus status) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }
}
