package net.elhaidyousef.beneficiaryservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 *
 * @author Yousef ELHAID
 */
@RestController
@RefreshScope
public class ConfigTestRestController {
    @Value("${global.params.p1:not-configured}")
    private String p1;
    @Value("${global.params.p2:not-configured}")
    private String p2;
    private final BeneficiaryConfigParams beneficiaryConfigParams;

    public ConfigTestRestController(BeneficiaryConfigParams beneficiaryConfigParams) {
        this.beneficiaryConfigParams = beneficiaryConfigParams;
    }

    @GetMapping("/testConfig1")
    public Map<String, String> configTest() {
        return Map.of("p1", p1, "p2", p2);
    }

    @GetMapping("/testConfig2")
    public BeneficiaryConfigParams configTest2() {
        return beneficiaryConfigParams;
    }
}
