package sn.unchk.po.Services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sn.unchk.po.DTO.ClientResponseDTO;
import sn.unchk.po.DTO.OrderDetailsResponseDTO;
import sn.unchk.po.DTO.OrderRequestDTO;
import sn.unchk.po.DTO.OrderResponseDTO;
import sn.unchk.po.DTO.ProductResponseDTO;
import sn.unchk.po.Entity.Client;
import sn.unchk.po.Entity.Order;
import sn.unchk.po.Entity.OrderDetails;
import sn.unchk.po.Repository.ClientRepository;
import sn.unchk.po.Repository.OrderDetailsRepository;
import sn.unchk.po.Repository.OrderRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final OrderDetailsRepository orderDetailsRepository;

    public OrderService(
            OrderRepository orderRepository,
            ClientRepository clientRepository,
            OrderDetailsRepository orderDetailsRepository
    ) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.orderDetailsRepository = orderDetailsRepository;
    }

    @Transactional
    public OrderResponseDTO create(Long clientId, OrderRequestDTO request) {
        if (clientId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'identifiant du client est obligatoire.");
        }
        Order order = new Order();
        order.setDateCommande(request.dateCommande());
        order.setStatut(request.statut().trim());
        order.setClient(getClient(clientId));
        return toResponse(orderRepository.save(order));
    }

    public List<OrderResponseDTO> findAll() {
        return orderRepository.findAll().stream()
                .map(OrderService::toResponse)
                .toList();
    }

    public OrderResponseDTO findById(Long id) {
        return toResponse(getOrder(id));
    }

    @Transactional
    public OrderResponseDTO update(Long id, OrderRequestDTO request) {
        Order order = getOrder(id);
        order.setDateCommande(request.dateCommande());
        order.setStatut(request.statut().trim());
        if (request.clientId() != null) {
            order.setClient(getClient(request.clientId()));
        }
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public void delete(Long id) {
        Order order = getOrder(id);
        if (orderDetailsRepository.existsByOrder_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Supprimez d'abord les détails de cette commande."
            );
        }
        orderRepository.delete(order);
    }

    private Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable."));
    }

    private Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable."));
    }

    private static OrderResponseDTO toResponse(Order order) {
        Client client = order.getClient();
        ClientResponseDTO clientResponse = new ClientResponseDTO(
                client.getId(), client.getNom(), client.getPrenom(), client.getEmail()
        );
        List<OrderDetailsResponseDTO> details = order.getDetails() == null
                ? List.of()
                : order.getDetails().stream().map(OrderService::toDetailsResponse).toList();
        return new OrderResponseDTO(
                order.getId(), order.getDateCommande(), order.getStatut(), clientResponse, details
        );
    }

    private static OrderDetailsResponseDTO toDetailsResponse(OrderDetails details) {
        ProductResponseDTO product = new ProductResponseDTO(
                details.getProduct().getId(),
                details.getProduct().getName(),
                details.getProduct().getPrice()
        );
        return new OrderDetailsResponseDTO(
                details.getId(),
                details.getOrder().getId(),
                product,
                details.getQuantity(),
                details.getUnitPrice(),
                details.getUnitPrice().multiply(java.math.BigDecimal.valueOf(details.getQuantity()))
        );
    }
}
