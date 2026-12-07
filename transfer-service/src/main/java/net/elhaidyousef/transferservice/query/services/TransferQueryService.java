package net.elhaidyousef.transferservice.query.services;

import lombok.AllArgsConstructor;
import net.elhaidyousef.transferservice.enums.TransferStatus;
import net.elhaidyousef.transferservice.query.entities.Transfer;
import net.elhaidyousef.transferservice.query.queries.GetAllTransfersQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransferByIdQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import net.elhaidyousef.transferservice.query.queries.GetTransfersByStatusQuery;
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
public class TransferQueryService {
    private final QueryGateway queryGateway;

    @McpTool(name = "getAllTransfers",
            description = "Get the list of all transfers with their id, beneficiary id, source RIB, amount in DH, description, date, type (NORMAL or INSTANT) and status (PENDING, EXECUTED, REJECTED or CANCELED)")
    public List<Transfer> getAllTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }

    @McpTool(name = "getTransferById",
            description = "Get one transfer by its id. Returns null if it does not exist")
    public Transfer getTransferById(
            @McpToolParam(description = "The transfer id", required = true) String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.optionalInstanceOf(Transfer.class))
                .join().orElse(null);
    }

    @McpTool(name = "getTransfersByBeneficiary",
            description = "Get all the transfers made to one beneficiary")
    public List<Transfer> getTransfersByBeneficiary(
            @McpToolParam(description = "The beneficiary id", required = true) String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }

    @McpTool(name = "getTransfersByStatus",
            description = "Get all the transfers that are in one status")
    public List<Transfer> getTransfersByStatus(
            @McpToolParam(description = "The status: PENDING, EXECUTED, REJECTED or CANCELED", required = true) String status) {
        return queryGateway.query(new GetTransfersByStatusQuery(TransferStatus.valueOf(status.toUpperCase())),
                ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }
}
