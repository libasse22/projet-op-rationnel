package sn.unchk.po.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientDTO(
        @NotBlank(message = "Le nom est obligatoire.")
        String nom,
        @NotBlank(message = "Le prénom est obligatoire.")
        String prenom,
        @NotBlank(message = "L'adresse e-mail est obligatoire.")
        @Email(message = "L'adresse e-mail n'est pas valide.")
        String email
) {
}
