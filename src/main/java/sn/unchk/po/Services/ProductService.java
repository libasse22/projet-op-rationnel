package sn.unchk.po.Services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sn.unchk.po.DTO.ProductRequestDTO;
import sn.unchk.po.DTO.ProductResponseDTO;
import sn.unchk.po.Entity.Product;
import sn.unchk.po.Repository.OrderDetailsRepository;
import sn.unchk.po.Repository.ProductRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderDetailsRepository orderDetailsRepository;

    public ProductService(ProductRepository productRepository, OrderDetailsRepository orderDetailsRepository) {
        this.productRepository = productRepository;
        this.orderDetailsRepository = orderDetailsRepository;
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        Product product = new Product();
        applyRequest(product, request);
        return toResponse(productRepository.save(product));
    }

    public List<ProductResponseDTO> findAll() {
        return productRepository.findAll().stream().map(ProductService::toResponse).toList();
    }

    public ProductResponseDTO findById(Long id) {
        return toResponse(getProduct(id));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        Product product = getProduct(id);
        applyRequest(product, request);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = getProduct(id);
        if (orderDetailsRepository.existsByProduct_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce produit est référencé par des détails de commande et ne peut pas être supprimé."
            );
        }
        productRepository.delete(product);
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable."));
    }

    private static void applyRequest(Product product, ProductRequestDTO request) {
        product.setName(request.name().trim());
        product.setPrice(request.price());
    }

    private static ProductResponseDTO toResponse(Product product) {
        return new ProductResponseDTO(product.getId(), product.getName(), product.getPrice());
    }
}
