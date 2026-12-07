package ma.saifi.beneficiaryservice.commande.controllers;

import ma.saifi.beneficiaryservice.commande.commandes.AddBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.commandes.DeleteBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.commandes.UpdateBeneficiaryCommand;
import ma.saifi.beneficiaryservice.dto.AddBeneficiaryRequestDTO;
import ma.saifi.beneficiaryservice.dto.UpdateBeneficiaryRequestDTO;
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
@RequestMapping("/commands/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @Autowired
    public BeneficiaryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    public CompletableFuture<String> addBeneficiary(@RequestBody AddBeneficiaryRequestDTO request) {
        return commandGateway.send(new AddBeneficiaryCommand(
                UUID.randomUUID().toString(),
                request.nom(),
                request.prenom(),
                request.rib(),
                request.typePersonne()
        ));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> updateBeneficiary(@PathVariable String id,
                                                       @RequestBody UpdateBeneficiaryRequestDTO request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                id,
                request.nom(),
                request.prenom(),
                request.rib(),
                request.typePersonne()
        ));
    }

    @DeleteMapping("/delete/{id}")
    public CompletableFuture<String> deleteBeneficiary(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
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
