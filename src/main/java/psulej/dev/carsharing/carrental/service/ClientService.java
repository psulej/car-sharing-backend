package psulej.dev.carsharing.carrental.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import psulej.dev.carsharing.carrental.api.Client;
import psulej.dev.carsharing.carrental.api.ClientRequest;
import psulej.dev.carsharing.carrental.domain.ClientEntity;
import psulej.dev.carsharing.carrental.exception.ClientNotFoundException;
import psulej.dev.carsharing.carrental.repository.ClientRepository;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public Page<Client> getAllClients(Pageable pageable) {
        return clientRepository.findAll(pageable).map(this::map);
    }

    @Transactional(readOnly = true)
    public Client getClientById(long clientId) {
        return clientRepository.findById(clientId)
                .map(this::map)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
    }

    @Transactional
    public Client addClient(ClientRequest request) {
        ClientEntity entity = ClientEntity.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .build();
        return map(clientRepository.save(entity));
    }

    @Transactional
    public Client updateClient(long clientId, ClientRequest request) {
        ClientEntity updated = clientRepository.findById(clientId)
                .map(c -> c.toBuilder()
                        .firstName(request.firstName())
                        .lastName(request.lastName())
                        .email(request.email())
                        .build())
                .orElseThrow(() -> new ClientNotFoundException(clientId));
        return map(clientRepository.save(updated));
    }

    @Transactional
    public void removeClient(long clientId) {
        ClientEntity entity = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
        clientRepository.delete(entity);
    }

    private Client map(ClientEntity entity) {
        return new Client(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail()
        );
    }
}

