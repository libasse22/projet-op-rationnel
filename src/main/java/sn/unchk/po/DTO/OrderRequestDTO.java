package sn.unchk.po.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record OrderRequestDTO(
        @NotNull(message = "La date de commande est obligatoire.")
        LocalDate dateCommande,
        @NotBlank(message = "Le statut est obligatoire.")
        String statut,
        Long clientId
) {
}
