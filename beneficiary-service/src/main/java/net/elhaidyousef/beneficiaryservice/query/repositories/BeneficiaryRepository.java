package net.elhaidyousef.beneficiaryservice.query.repositories;

import net.elhaidyousef.beneficiaryservice.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
    @Query("""
            select b from Beneficiary b
            where lower(b.lastName) like lower(concat('%', :keyword, '%'))
               or lower(b.firstName) like lower(concat('%', :keyword, '%'))
               or lower(concat(b.firstName, ' ', b.lastName)) like lower(concat('%', :keyword, '%'))
               or lower(concat(b.lastName, ' ', b.firstName)) like lower(concat('%', :keyword, '%'))
            """)
    List<Beneficiary> search(@Param("keyword") String keyword);
}
