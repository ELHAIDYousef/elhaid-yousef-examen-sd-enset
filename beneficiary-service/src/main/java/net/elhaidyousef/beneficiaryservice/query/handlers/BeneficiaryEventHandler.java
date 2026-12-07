package net.elhaidyousef.beneficiaryservice.query.handlers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.beneficiaryservice.events.BeneficiaryCreatedEvent;
import net.elhaidyousef.beneficiaryservice.events.BeneficiaryDeletedEvent;
import net.elhaidyousef.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import net.elhaidyousef.beneficiaryservice.query.entities.Beneficiary;
import net.elhaidyousef.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

/**
 *
 * @author Yousef ELHAID
 */
@Service
@AllArgsConstructor
public class BeneficiaryEventHandler {
    private final BeneficiaryRepository beneficiaryRepository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        beneficiaryRepository.save(Beneficiary.builder()
                .id(event.getId())
                .lastName(event.getLastName())
                .firstName(event.getFirstName())
                .rib(event.getRib())
                .type(event.getType())
                .build());
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        Beneficiary beneficiary = beneficiaryRepository.findById(event.getId()).orElseThrow();
        beneficiary.setLastName(event.getLastName());
        beneficiary.setFirstName(event.getFirstName());
        beneficiary.setRib(event.getRib());
        beneficiary.setType(event.getType());
        beneficiaryRepository.save(beneficiary);
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        beneficiaryRepository.deleteById(event.getId());
    }
}
