package net.elhaidyousef.transferservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import net.elhaidyousef.transferservice.config.TransferConfigParams;

/**
 *
 * @author Yousef ELHAID
 */
@SpringBootApplication
@EnableConfigurationProperties(TransferConfigParams.class)
public class TransferServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransferServiceApplication.class, args);
	}

}
