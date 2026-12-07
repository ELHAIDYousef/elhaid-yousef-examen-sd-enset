package net.elhaidyousef.transferservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *
 * @author Yousef ELHAID
 */
@Getter
@AllArgsConstructor
public class GetTransfersByBeneficiaryQuery {
    private String beneficiaryId;
}
