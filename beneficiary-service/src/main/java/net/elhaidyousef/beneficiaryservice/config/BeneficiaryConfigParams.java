package net.elhaidyousef.beneficiaryservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 *
 * @author Yousef ELHAID
 */
@ConfigurationProperties(prefix = "beneficiary.params")
public record BeneficiaryConfigParams(String bankName, int maxNameLength) {
}
