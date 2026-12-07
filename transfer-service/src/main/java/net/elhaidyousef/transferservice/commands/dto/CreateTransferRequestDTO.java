package net.elhaidyousef.transferservice.commands.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.elhaidyousef.transferservice.enums.TransferType;

/**
 *
 * @author Yousef ELHAID
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransferRequestDTO {
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private TransferType type;
}
