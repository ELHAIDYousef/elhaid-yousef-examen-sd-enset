package net.elhaidyousef.beneficiaryservice.query.handlers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.beneficiaryservice.query.entities.Beneficiary;
import net.elhaidyousef.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import net.elhaidyousef.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import net.elhaidyousef.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import net.elhaidyousef.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author Yousef ELHAID
 */
@Service
@AllArgsConstructor
public class BeneficiaryQueryHandler {
    private final BeneficiaryRepository beneficiaryRepository;

    @QueryHandler
    public List<Beneficiary> on(GetAllBeneficiariesQuery query) {
        return beneficiaryRepository.findAll();
    }

    @QueryHandler
    public Optional<Beneficiary> on(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.getId());
    }

    @QueryHandler
    public List<Beneficiary> on(SearchBeneficiariesQuery query) {
        return beneficiaryRepository.findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(
                query.getKeyword(), query.getKeyword());
    }
}
