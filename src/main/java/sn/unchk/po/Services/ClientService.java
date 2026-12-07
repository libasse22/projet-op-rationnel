package sn.unchk.po.Services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sn.unchk.po.DTO.CreateClientDTO;
import sn.unchk.po.DTO.ClientResponseDTO;
import sn.unchk.po.Entity.Client;
import sn.unchk.po.Repository.ClientRepository;
import sn.unchk.po.Repository.OrderRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;

    public ClientService(ClientRepository clientRepository, OrderRepository orderRepository) {
        this.clientRepository = clientRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public ClientResponseDTO create(CreateClientDTO request) {
        Client client = new Client();
        applyRequest(client, request);
        return toResponse(clientRepository.save(client));
    }

    public List<ClientResponseDTO> findAll() {
        return clientRepository.findAll().stream()
                .map(ClientService::toResponse)
                .toList();
    }

    public ClientResponseDTO findById(Long id) {
        return toResponse(getClient(id));
    }

    @Transactional
    public ClientResponseDTO update(Long id, CreateClientDTO request) {
        Client client = getClient(id);
        applyRequest(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public void delete(Long id) {
        Client client = getClient(id);
        if (orderRepository.existsByClient_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce client ne peut pas être supprimé car il possède des commandes."
            );
        }
        clientRepository.delete(client);
    }

    private Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable."));
    }

    private static void applyRequest(Client client, CreateClientDTO request) {
        client.setNom(request.nom().trim());
        client.setPrenom(request.prenom().trim());
        client.setEmail(request.email().trim());
    }

    private static ClientResponseDTO toResponse(Client client) {
        return new ClientResponseDTO(client.getId(), client.getNom(), client.getPrenom(), client.getEmail());
    }
}
