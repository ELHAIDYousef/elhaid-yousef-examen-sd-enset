package net.elhaidyousef.transferservice.commands.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.elhaidyousef.transferservice.enums.TransferStatus;

/**
 *
 * @author Yousef ELHAID
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTransferStatusRequestDTO {
    private TransferStatus status;
}
