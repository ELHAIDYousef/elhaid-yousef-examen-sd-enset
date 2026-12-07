package net.elhaidyousef.transferservice.commands.aggregates;

import net.elhaidyousef.transferservice.commands.commands.CreateTransferCommand;
import net.elhaidyousef.transferservice.commands.commands.UpdateTransferStatusCommand;
import net.elhaidyousef.transferservice.commands.exceptions.InsufficientBalanceException;
import net.elhaidyousef.transferservice.commands.exceptions.InvalidAmountException;
import net.elhaidyousef.transferservice.commands.exceptions.InvalidStatusTransitionException;
import net.elhaidyousef.transferservice.enums.TransferStatus;
import net.elhaidyousef.transferservice.enums.TransferType;
import net.elhaidyousef.transferservice.events.TransferCreatedEvent;
import net.elhaidyousef.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;

/**
 *
 * @author Yousef ELHAID
 */
@Aggregate
public class TransferAggregate {
    @AggregateIdentifier
    private String transferId;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private TransferType type;
    private TransferStatus status;

    public TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new IllegalArgumentException("Beneficiary is required");
        }
        if (command.getSourceRib() == null || command.getSourceRib().isBlank()) {
            throw new IllegalArgumentException("Source RIB is required");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Type is required");
        }
        if (command.getAmount() <= 100) {
            throw new InvalidAmountException("Amount must be greater than 100 DH");
        }
        double balance = getAccountBalance(command.getSourceRib());
        if (balance < command.getAmount()) {
            throw new InsufficientBalanceException("Insufficient balance: " + balance + " DH available, "
                    + command.getAmount() + " DH requested");
        }
        AggregateLifecycle.apply(new TransferCreatedEvent(command.getId(), command.getBeneficiaryId(),
                command.getSourceRib(), command.getAmount(), command.getDescription(), Instant.now(),
                command.getType(), TransferStatus.PENDING));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.transferId = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceRib = event.getSourceRib();
        this.amount = event.getAmount();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (command.getStatus() == null) {
            throw new IllegalArgumentException("Status is required");
        }
        TransferStatus next = command.getStatus();
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException("Transition " + status + " -> " + next + " is not allowed");
        }
        if (next == TransferStatus.CANCELED && type == TransferType.INSTANT) {
            throw new InvalidStatusTransitionException("An INSTANT transfer cannot be canceled");
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(command.getId(), next));
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }

    private double getAccountBalance(String rib) {
        if ("123456789012345678901234".equals(rib)) {
            return 500.0;
        }
        return 10000.0;
    }
}
