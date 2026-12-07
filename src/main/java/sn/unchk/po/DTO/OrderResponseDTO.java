package sn.unchk.po.DTO;

import java.time.LocalDate;
import java.util.List;

public record OrderResponseDTO(
        Long id,
        LocalDate dateCommande,
        String statut,
        ClientResponseDTO client,
        List<OrderDetailsResponseDTO> details
) {
}
