package psulej.dev.carsharing.carrental.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import psulej.dev.carsharing.carrental.api.Client;
import psulej.dev.carsharing.carrental.api.ClientRequest;
import psulej.dev.carsharing.carrental.service.ClientService;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public Page<Client> getAllClients(Pageable pageable) {
        return clientService.getAllClients(pageable);
    }

    @GetMapping("/{clientId}")
    public Client getClientById(@PathVariable long clientId) {
        return clientService.getClientById(clientId);
    }

    @PostMapping
    public Client addClient(@RequestBody @Valid ClientRequest request) {
        return clientService.addClient(request);
    }

    @PutMapping("/{clientId}")
    public Client updateClient(@PathVariable long clientId, @RequestBody @Valid ClientRequest request) {
        return clientService.updateClient(clientId, request);
    }

    @DeleteMapping("/{clientId}")
    public void removeClient(@PathVariable long clientId) {
        clientService.removeClient(clientId);
    }
}

