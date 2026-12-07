package sn.unchk.po.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderDetailsRequestDTO(
        @NotNull(message = "L'identifiant de la commande est obligatoire.")
        Long orderId,
        @NotNull(message = "L'identifiant du produit est obligatoire.")
        Long productId,
        @NotNull(message = "La quantité est obligatoire.")
        @Positive(message = "La quantité doit être supérieure à zéro.")
        Integer quantity
) {
}
