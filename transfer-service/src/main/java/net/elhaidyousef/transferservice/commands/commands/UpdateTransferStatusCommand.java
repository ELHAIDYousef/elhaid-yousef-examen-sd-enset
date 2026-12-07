package net.elhaidyousef.transferservice.commands.commands;

import lombok.Getter;
import net.elhaidyousef.transferservice.enums.TransferStatus;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
public class UpdateTransferStatusCommand extends BaseCommand<String> {
    private TransferStatus status;

    public UpdateTransferStatusCommand(String id, TransferStatus status) {
        super(id);
        this.status = status;
    }
}
