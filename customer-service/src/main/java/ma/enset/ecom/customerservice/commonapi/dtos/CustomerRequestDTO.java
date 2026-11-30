package ma.enset.ecom.customerservice.commonapi.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Corps JSON reçu par l'API de commande (création / modification d'un client). */
public record CustomerRequestDTO(
        @NotBlank(message = "Le nom est obligatoire") String name,
        @NotBlank(message = "L'adresse est obligatoire") String address,
        @NotBlank(message = "L'e-mail est obligatoire") @Email(message = "E-mail invalide") String email,
        @NotBlank(message = "Le téléphone est obligatoire") String phone) {
}
