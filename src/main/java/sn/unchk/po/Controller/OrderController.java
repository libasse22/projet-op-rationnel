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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sn.unchk.po.DTO.OrderRequestDTO;
import sn.unchk.po.DTO.OrderResponseDTO;
import sn.unchk.po.Services.OrderService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/orders", "/api/orders", "/api/v1/commandes", "/api/commandes"})
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> create(
            @RequestParam(required = false) Long clientId,
            @Valid @RequestBody OrderRequestDTO request
    ) {
        Long resolvedClientId = clientId == null ? request.clientId() : clientId;
        OrderResponseDTO order = orderService.create(resolvedClientId, request);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.id())).body(order);
    }

    @GetMapping
    public List<OrderResponseDTO> findAll() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    public OrderResponseDTO findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @PutMapping("/{id}")
    public OrderResponseDTO update(@PathVariable Long id, @Valid @RequestBody OrderRequestDTO request) {
        return orderService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
