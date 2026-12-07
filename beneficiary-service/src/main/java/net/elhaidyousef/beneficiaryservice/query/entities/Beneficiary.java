package net.elhaidyousef.beneficiaryservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.elhaidyousef.beneficiaryservice.enums.PersonType;

/**
 *
 * @author Yousef ELHAID
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Beneficiary {
    @Id
    private String id;
    private String lastName;
    private String firstName;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;
}
