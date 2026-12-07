package sn.unchk.po.DTO;

import java.math.BigDecimal;

public record OrderDetailsResponseDTO(
        Long id,
        Long orderId,
        ProductResponseDTO product,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
