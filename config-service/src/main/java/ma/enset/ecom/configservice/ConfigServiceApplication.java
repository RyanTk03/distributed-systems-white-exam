package ma.enset.ecom.configservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Serveur de configuration centralisée.
 * Il sert aux autres micro-services les fichiers du dossier config-repo :
 *   - application.properties          -> partagé par TOUS les services
 *   - <spring.application.name>.properties -> propre à un service
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}
