package net.elhaidyousef.transferservice.query.handlers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.transferservice.query.entities.Transfer;
import net.elhaidyousef.transferservice.query.queries.GetAllTransfersQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransferByIdQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransfersByStatusQuery;
import net.elhaidyousef.transferservice.query.repositories.TransferRepository;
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
public class TransferQueryHandler {
    private final TransferRepository transferRepository;

    @QueryHandler
    public List<Transfer> on(GetAllTransfersQuery query) {
        return transferRepository.findAll();
    }

    @QueryHandler
    public Optional<Transfer> on(GetTransferByIdQuery query) {
        return transferRepository.findById(query.getId());
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByBeneficiaryQuery query) {
        return transferRepository.findByBeneficiaryId(query.getBeneficiaryId());
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByStatusQuery query) {
        return transferRepository.findByStatus(query.getStatus());
    }
}
