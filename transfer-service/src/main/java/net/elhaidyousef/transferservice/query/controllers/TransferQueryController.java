package net.elhaidyousef.transferservice.query.controllers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.transferservice.enums.TransferStatus;
import net.elhaidyousef.transferservice.query.entities.Transfer;
import net.elhaidyousef.transferservice.query.queries.GetAllTransfersQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransferByIdQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 *
 * @author Yousef ELHAID
 */
@RestController
@RequestMapping("/query/transfers")
@AllArgsConstructor
public class TransferQueryController {
    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Transfer>> transfers() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(Transfer.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> transfersByBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class));
    }

    @GetMapping("/status/{status}")
    public CompletableFuture<List<Transfer>> transfersByStatus(@PathVariable TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status), ResponseTypes.multipleInstancesOf(Transfer.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> transferById(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.optionalInstanceOf(Transfer.class))
                .thenApply(result -> result.orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found")));
    }
}
