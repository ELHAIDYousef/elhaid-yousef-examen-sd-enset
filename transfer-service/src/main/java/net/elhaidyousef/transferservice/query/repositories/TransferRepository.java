package net.elhaidyousef.transferservice.query.repositories;

import net.elhaidyousef.transferservice.enums.TransferStatus;
import net.elhaidyousef.transferservice.query.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);

    List<Transfer> findByStatus(TransferStatus status);
}
