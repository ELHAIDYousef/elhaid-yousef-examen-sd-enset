package net.elhaidyousef.beneficiaryservice.commands.commands;

import lombok.Getter;
import net.elhaidyousef.beneficiaryservice.enums.PersonType;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
public class CreateBeneficiaryCommand extends BaseCommand<String> {
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;

    public CreateBeneficiaryCommand(String id, String lastName, String firstName, String rib, PersonType type) {
        super(id);
        this.lastName = lastName;
        this.firstName = firstName;
        this.rib = rib;
        this.type = type;
    }
}
