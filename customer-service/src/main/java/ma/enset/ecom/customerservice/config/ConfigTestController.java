package ma.enset.ecom.customerservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Démonstration du config-service : ces valeurs viennent de config-repo/.
 * Après modification d'un fichier de config-repo : POST /actuator/refresh (sans redémarrer).
 */
@RestController
@RefreshScope
public class ConfigTestController {

    @Value("${global.params.p1}")
    private String p1;

    @Value("${axon.axonserver.servers}")
    private String axonServer;

    @GetMapping("/config")
    public Map<String, String> config() {
        return Map.of("global.params.p1", p1, "axon.axonserver.servers", axonServer);
    }
}
