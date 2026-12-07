package net.elhaidyousef.transferservice.query.handlers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.transferservice.events.TransferCreatedEvent;
import net.elhaidyousef.transferservice.events.TransferStatusUpdatedEvent;
import net.elhaidyousef.transferservice.query.entities.Transfer;
import net.elhaidyousef.transferservice.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

/**
 *
 * @author Yousef ELHAID
 */
@Service
@AllArgsConstructor
public class TransferEventHandler {
    private final TransferRepository transferRepository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        transferRepository.save(Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceRib(event.getSourceRib())
                .amount(event.getAmount())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .status(event.getStatus())
                .build());
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        Transfer transfer = transferRepository.findById(event.getId()).orElseThrow();
        transfer.setStatus(event.getStatus());
        transferRepository.save(transfer);
    }
}
