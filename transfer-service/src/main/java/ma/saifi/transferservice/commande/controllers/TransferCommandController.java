package ma.saifi.transferservice.commande.controllers;

import ma.saifi.transferservice.commande.commandes.CreateTransferCommand;
import ma.saifi.transferservice.commande.commandes.UpdateTransferStatusCommand;
import ma.saifi.transferservice.dto.CreateTransferRequestDTO;
import ma.saifi.transferservice.dto.UpdateTransferStatusRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @Autowired
    public TransferCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    public CompletableFuture<String> createTransfer(@RequestBody CreateTransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                request.beneficiaryId(),
                request.ribCompteDebite(),
                request.montant(),
                request.description(),
                request.type()
        ));
    }

    @PutMapping("/status/{id}")
    public CompletableFuture<String> updateStatus(@PathVariable String id,
                                                  @RequestBody UpdateTransferStatusRequestDTO request) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, request.statut()));
    }

    @GetMapping("/events/{id}")
    public Stream<?> getEvents(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        Throwable root = exception;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return new ResponseEntity<>(root.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
