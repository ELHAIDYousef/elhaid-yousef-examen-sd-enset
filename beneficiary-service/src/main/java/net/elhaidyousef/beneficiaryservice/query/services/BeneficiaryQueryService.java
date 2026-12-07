package net.elhaidyousef.beneficiaryservice.query.services;

import lombok.AllArgsConstructor;
import net.elhaidyousef.beneficiaryservice.query.entities.Beneficiary;
import net.elhaidyousef.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import net.elhaidyousef.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import net.elhaidyousef.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
@Service
@AllArgsConstructor
public class BeneficiaryQueryService {
    private final QueryGateway queryGateway;

    @McpTool(name = "getAllBeneficiaries",
            description = "Get the list of all beneficiaries with their id, last name, first name, RIB and type (PHYSICAL or LEGAL)")
    public List<Beneficiary> getAllBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class)).join();
    }

    @McpTool(name = "getBeneficiaryById",
            description = "Get one beneficiary by its id. Returns null if it does not exist")
    public Beneficiary getBeneficiaryById(
            @McpToolParam(description = "The beneficiary id", required = true) String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.optionalInstanceOf(Beneficiary.class))
                .join().orElse(null);
    }

    @McpTool(name = "searchBeneficiaries",
            description = "Search beneficiaries by a first name, a last name or a full name (first name + last name, in either order), ignoring case")
    public List<Beneficiary> searchBeneficiaries(
            @McpToolParam(description = "A first name, a last name or a full name, for example Sara, Alaoui or Sara Alaoui", required = true) String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword), ResponseTypes.multipleInstancesOf(Beneficiary.class)).join();
    }
}
