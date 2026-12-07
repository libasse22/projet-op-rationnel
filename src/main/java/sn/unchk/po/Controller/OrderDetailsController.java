package sn.unchk.po.Controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.unchk.po.DTO.OrderDetailsRequestDTO;
import sn.unchk.po.DTO.OrderDetailsResponseDTO;
import sn.unchk.po.Services.OrderDetailsService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/order-details", "/api/order-details"})
public class OrderDetailsController {

    private final OrderDetailsService detailsService;

    public OrderDetailsController(OrderDetailsService detailsService) {
        this.detailsService = detailsService;
    }

    @PostMapping
    public ResponseEntity<OrderDetailsResponseDTO> create(@Valid @RequestBody OrderDetailsRequestDTO request) {
        OrderDetailsResponseDTO details = detailsService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/order-details/" + details.id())).body(details);
    }

    @GetMapping
    public List<OrderDetailsResponseDTO> findAll() {
        return detailsService.findAll();
    }

    @GetMapping("/{id}")
    public OrderDetailsResponseDTO findById(@PathVariable Long id) {
        return detailsService.findById(id);
    }

    @PutMapping("/{id}")
    public OrderDetailsResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody OrderDetailsRequestDTO request
    ) {
        return detailsService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        detailsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
