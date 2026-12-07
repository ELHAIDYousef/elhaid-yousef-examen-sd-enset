package net.elhaidyousef.beneficiaryservice.commands.aggregates;

import net.elhaidyousef.beneficiaryservice.commands.commands.CreateBeneficiaryCommand;
import net.elhaidyousef.beneficiaryservice.commands.commands.DeleteBeneficiaryCommand;
import net.elhaidyousef.beneficiaryservice.commands.commands.UpdateBeneficiaryCommand;
import net.elhaidyousef.beneficiaryservice.commands.exceptions.InvalidRibException;
import net.elhaidyousef.beneficiaryservice.enums.PersonType;
import net.elhaidyousef.beneficiaryservice.events.BeneficiaryCreatedEvent;
import net.elhaidyousef.beneficiaryservice.events.BeneficiaryDeletedEvent;
import net.elhaidyousef.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

/**
 *
 * @author Yousef ELHAID
 */
@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String beneficiaryId;
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;

    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command.getLastName(), command.getFirstName(), command.getRib(), command.getType());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(command.getId(), command.getLastName(),
                command.getFirstName(), command.getRib(), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.beneficiaryId = event.getId();
        this.lastName = event.getLastName();
        this.firstName = event.getFirstName();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        validate(command.getLastName(), command.getFirstName(), command.getRib(), command.getType());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(command.getId(), command.getLastName(),
                command.getFirstName(), command.getRib(), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.lastName = event.getLastName();
        this.firstName = event.getFirstName();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }

    private void validate(String lastName, String firstName, String rib, PersonType type) {
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type is required");
        }
        if (rib == null || !rib.matches("\\d{24}")) {
            throw new InvalidRibException("RIB must contain exactly 24 digits");
        }
        if (!checkRibWithBankService(rib)) {
            throw new InvalidRibException("RIB " + rib + " is refused by the bank validation service");
        }
    }

    private boolean checkRibWithBankService(String rib) {
        BigInteger base = new BigInteger(rib.substring(0, 22));
        int key = Integer.parseInt(rib.substring(22));
        int expectedKey = 97 - base.multiply(BigInteger.valueOf(100)).mod(BigInteger.valueOf(97)).intValue();
        return key == expectedKey;
    }
}
