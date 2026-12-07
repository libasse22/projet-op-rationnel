package sn.unchk.po;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import sn.unchk.po.Entity.Client;
import sn.unchk.po.Entity.Order;
import sn.unchk.po.Entity.Product;
import sn.unchk.po.Repository.ClientRepository;
import sn.unchk.po.Repository.OrderDetailsRepository;
import sn.unchk.po.Repository.OrderRepository;
import sn.unchk.po.Repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:po;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class PoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @BeforeEach
    void cleanDatabase() {
        orderDetailsRepository.deleteAllInBatch();
        orderRepository.deleteAllInBatch();
        clientRepository.deleteAllInBatch();
        productRepository.deleteAllInBatch();
    }

    @Test
    void jpaModelContainsExactlyTheFourRequestedTables() {
        var entityNames = entityManagerFactory.getMetamodel().getEntities().stream()
                .map(entity -> entity.getName())
                .sorted()
                .toList();

        assertThat(entityNames).containsExactly("Client", "Order", "OrderDetails", "Product");
    }

    @Test
    void clientCrudAndValidationWork() throws Exception {
        String location = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Diawara","prenom":"Libasse","email":"libasse@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nom").value("Diawara"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        String clientId = location.substring(location.lastIndexOf('/') + 1);
        mockMvc.perform(get("/api/v1/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/clients/{id}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("libasse@example.com"));
        mockMvc.perform(put("/api/v1/clients/{id}", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Diawara","prenom":"Libasse","email":"nouveau@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nouveau@example.com"));
        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"","prenom":"Test","email":"email-invalide"}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/v1/clients/{id}", clientId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/clients/{id}", clientId))
                .andExpect(status().isNotFound());
    }

    @Test
    void productCrudAndValidationWork() throws Exception {
        String location = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Clavier","price":49.90}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Clavier"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        String productId = location.substring(location.lastIndexOf('/') + 1);
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/v1/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(49.90));
        mockMvc.perform(put("/api/v1/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Clavier mécanique","price":79.90}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clavier mécanique"));
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Produit invalide","price":-1}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/v1/products/{id}", productId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/products/{id}", productId))
                .andExpect(status().isNotFound());
    }

    @Test
    void orderAndOrderDetailsCrudPreserveTheFourTableRelations() throws Exception {
        Client client = saveClient("commande@example.com");
        Product product = saveProduct("Souris", "25.00");

        String orderLocation = mockMvc.perform(post("/api/v1/orders")
                        .queryParam("clientId", client.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dateCommande":"2026-12-07","statut":"EN_COURS"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.client.id").value(client.getId()))
                .andExpect(jsonPath("$.details", hasSize(0)))
                .andReturn()
                .getResponse()
                .getHeader("Location");
        String orderId = orderLocation.substring(orderLocation.lastIndexOf('/') + 1);

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/v1/commandes/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"));
        mockMvc.perform(put("/api/v1/orders/{id}", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dateCommande":"2026-12-08","statut":"CONFIRMEE"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));

        String detailsLocation = mockMvc.perform(post("/api/v1/order-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":%s,"productId":%d,"quantity":2}
                                """.formatted(orderId, product.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unitPrice").value(25.00))
                .andExpect(jsonPath("$.lineTotal").value(50.00))
                .andReturn()
                .getResponse()
                .getHeader("Location");
        String detailsId = detailsLocation.substring(detailsLocation.lastIndexOf('/') + 1);

        mockMvc.perform(get("/api/v1/order-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/v1/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.details", hasSize(1)));
        mockMvc.perform(get("/api/v1/order-details/{id}", detailsId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(2));
        mockMvc.perform(put("/api/v1/order-details/{id}", detailsId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":%s,"productId":%d,"quantity":3}
                                """.formatted(orderId, product.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.lineTotal").value(75.00));

        mockMvc.perform(delete("/api/v1/clients/{id}", client.getId()))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/v1/orders/{id}", orderId))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/v1/products/{id}", product.getId()))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/order-details/{id}", detailsId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/orders/{id}", orderId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/products/{id}", product.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/clients/{id}", client.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void relatedRecordsRequireExistingParentsAndValidIds() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .queryParam("clientId", "99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dateCommande":"2026-12-07","statut":"EN_COURS"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/order-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":99999,"productId":99999,"quantity":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    private Client saveClient(String email) {
        Client client = new Client();
        client.setNom("Client");
        client.setPrenom("Test");
        client.setEmail(email);
        return clientRepository.save(client);
    }

    private Product saveProduct(String name, String price) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        return productRepository.save(product);
    }
}
