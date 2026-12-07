package net.elhaidyousef.beneficiaryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import net.elhaidyousef.beneficiaryservice.config.BeneficiaryConfigParams;

/**
 *
 * @author Yousef ELHAID
 */
@SpringBootApplication
@EnableConfigurationProperties(BeneficiaryConfigParams.class)
public class BeneficiaryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeneficiaryServiceApplication.class, args);
    }

}
