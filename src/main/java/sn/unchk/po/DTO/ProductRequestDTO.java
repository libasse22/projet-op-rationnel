package sn.unchk.po.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotBlank(message = "Le nom du produit est obligatoire.")
        String name,
        @NotNull(message = "Le prix du produit est obligatoire.")
        @PositiveOrZero(message = "Le prix doit être positif ou nul.")
        BigDecimal price
) {
}
