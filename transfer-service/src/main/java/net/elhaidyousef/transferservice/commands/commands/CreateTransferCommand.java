package net.elhaidyousef.transferservice.commands.commands;

import lombok.Getter;
import net.elhaidyousef.transferservice.enums.TransferType;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
public class CreateTransferCommand extends BaseCommand<String> {
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private TransferType type;

    public CreateTransferCommand(String id, String beneficiaryId, String sourceRib, double amount,
                                 String description, TransferType type) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.type = type;
    }
}
