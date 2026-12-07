package sn.unchk.po.Services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sn.unchk.po.DTO.OrderDetailsRequestDTO;
import sn.unchk.po.DTO.OrderDetailsResponseDTO;
import sn.unchk.po.DTO.ProductResponseDTO;
import sn.unchk.po.Entity.Order;
import sn.unchk.po.Entity.OrderDetails;
import sn.unchk.po.Entity.Product;
import sn.unchk.po.Repository.OrderDetailsRepository;
import sn.unchk.po.Repository.OrderRepository;
import sn.unchk.po.Repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderDetailsService {

    private final OrderDetailsRepository detailsRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderDetailsService(
            OrderDetailsRepository detailsRepository,
            OrderRepository orderRepository,
            ProductRepository productRepository
    ) {
        this.detailsRepository = detailsRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderDetailsResponseDTO create(OrderDetailsRequestDTO request) {
        OrderDetails details = new OrderDetails();
        details.setOrder(getOrder(request.orderId()));
        Product product = getProduct(request.productId());
        details.setProduct(product);
        details.setQuantity(request.quantity());
        details.setUnitPrice(product.getPrice());
        return toResponse(detailsRepository.save(details));
    }

    public List<OrderDetailsResponseDTO> findAll() {
        return detailsRepository.findAll().stream().map(OrderDetailsService::toResponse).toList();
    }

    public OrderDetailsResponseDTO findById(Long id) {
        return toResponse(getDetails(id));
    }

    @Transactional
    public OrderDetailsResponseDTO update(Long id, OrderDetailsRequestDTO request) {
        OrderDetails details = getDetails(id);
        Product requestedProduct = getProduct(request.productId());
        details.setOrder(getOrder(request.orderId()));
        if (!details.getProduct().getId().equals(requestedProduct.getId())) {
            details.setProduct(requestedProduct);
            details.setUnitPrice(requestedProduct.getPrice());
        }
        details.setQuantity(request.quantity());
        return toResponse(detailsRepository.save(details));
    }

    @Transactional
    public void delete(Long id) {
        detailsRepository.delete(getDetails(id));
    }

    private OrderDetails getDetails(Long id) {
        return detailsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Détail de commande introuvable."));
    }

    private Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable."));
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable."));
    }

    private static OrderDetailsResponseDTO toResponse(OrderDetails details) {
        Product product = details.getProduct();
        ProductResponseDTO productResponse = new ProductResponseDTO(
                product.getId(), product.getName(), product.getPrice()
        );
        BigDecimal lineTotal = details.getUnitPrice().multiply(BigDecimal.valueOf(details.getQuantity()));
        return new OrderDetailsResponseDTO(
                details.getId(), details.getOrder().getId(), productResponse,
                details.getQuantity(), details.getUnitPrice(), lineTotal
        );
    }
}
