package net.elhaidyousef.beneficiaryservice.query.controllers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.beneficiaryservice.query.entities.Beneficiary;
import net.elhaidyousef.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import net.elhaidyousef.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import net.elhaidyousef.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 *
 * @author Yousef ELHAID
 */
@RestController
@RequestMapping("/query/beneficiaries")
@AllArgsConstructor
public class BeneficiaryQueryController {
    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Beneficiary>> beneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class));
    }

    @GetMapping("/search")
    public CompletableFuture<List<Beneficiary>> search(@RequestParam String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword), ResponseTypes.multipleInstancesOf(Beneficiary.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> beneficiaryById(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.optionalInstanceOf(Beneficiary.class))
                .thenApply(result -> result.orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiary not found")));
    }
}
