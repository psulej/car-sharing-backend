package psulej.dev.carsharing.carrental.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import psulej.dev.carsharing.carrental.api.Client;
import psulej.dev.carsharing.carrental.api.ClientRequest;
import psulej.dev.carsharing.carrental.api.ClientSearchCriteria;
import psulej.dev.carsharing.carrental.service.ClientService;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Validated
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public ResponseEntity<Page<Client>> getClientsPage(ClientSearchCriteria searchCriteria, Pageable pageable) {
        return ResponseEntity.ok(clientService.getClientsPage(searchCriteria, pageable));
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<Client> getClientById(@PathVariable long clientId) {
        return ResponseEntity.ok(clientService.getClientById(clientId));
    }

    @PostMapping
    public ResponseEntity<Client> addClient(@Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.addClient(request));
    }

    @PutMapping("/{clientId}")
    public ResponseEntity<Client> updateClient(
            @PathVariable long clientId,
            @Valid @RequestBody ClientRequest request
    ) {
        return ResponseEntity.ok(clientService.updateClient(clientId, request));
    }

    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> removeClient(@PathVariable long clientId) {
        clientService.removeClient(clientId);
        return ResponseEntity.noContent().build();
    }
}
