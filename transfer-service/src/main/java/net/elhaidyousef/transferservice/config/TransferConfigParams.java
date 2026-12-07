package net.elhaidyousef.transferservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 *
 * @author Yousef ELHAID
 */
@ConfigurationProperties(prefix = "transfer.params")
public record TransferConfigParams(String currency, int maxDescriptionLength) {
}
