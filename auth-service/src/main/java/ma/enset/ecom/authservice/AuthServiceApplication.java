package ma.enset.ecom.authservice;

import ma.enset.ecom.authservice.entities.AppUser;
import ma.enset.ecom.authservice.entities.Role;
import ma.enset.ecom.authservice.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    /** Comptes de démo (créés seulement si la table est vide) : admin / admin123 et user / 1234. */
    @Bean
    CommandLineRunner seedUsers(AppUserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            users.save(AppUser.builder().username("admin").password(encoder.encode("admin123"))
                    .role(Role.ADMIN).fullName("Administrateur").build());
            users.save(AppUser.builder().username("user").password(encoder.encode("1234"))
                    .role(Role.USER).fullName("Agent commercial").build());
        };
    }
}
