package net.elhaidyousef.transferservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.elhaidyousef.transferservice.enums.TransferStatus;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
@AllArgsConstructor
public class GetTransfersByStatusQuery {
    private TransferStatus status;
}
