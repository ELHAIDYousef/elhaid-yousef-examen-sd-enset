package net.elhaidyousef.beneficiaryservice.commands.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.elhaidyousef.beneficiaryservice.enums.PersonType;

/**
 *
 * @author Yousef ELHAID
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBeneficiaryRequestDTO {
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;
}
