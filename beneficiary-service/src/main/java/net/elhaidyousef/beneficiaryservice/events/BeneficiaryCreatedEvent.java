package net.elhaidyousef.beneficiaryservice.events;

import lombok.Getter;
import net.elhaidyousef.beneficiaryservice.enums.PersonType;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
public class BeneficiaryCreatedEvent extends BaseEvent<String> {
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;

    public BeneficiaryCreatedEvent(String id, String lastName, String firstName, String rib, PersonType type) {
        super(id);
        this.lastName = lastName;
        this.firstName = firstName;
        this.rib = rib;
        this.type = type;
    }
}
