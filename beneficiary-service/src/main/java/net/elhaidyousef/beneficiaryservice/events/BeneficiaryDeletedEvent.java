package net.elhaidyousef.beneficiaryservice.events;

/**
 *
 * @author Yousef ELHAID
 */
public class BeneficiaryDeletedEvent extends BaseEvent<String> {
    public BeneficiaryDeletedEvent(String id) {
        super(id);
    }
}
