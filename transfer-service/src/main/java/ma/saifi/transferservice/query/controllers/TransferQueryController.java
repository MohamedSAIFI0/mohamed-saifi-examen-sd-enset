package ma.saifi.transferservice.query.controllers;

import ma.saifi.transferservice.query.entities.Transfer;
import ma.saifi.transferservice.query.queries.GetAllTransfersQuery;
import ma.saifi.transferservice.query.queries.GetTransferByIdQuery;
import ma.saifi.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.saifi.transferservice.query.queries.WatchTransferEventQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Transfer>> getAllTransfers() {
        return queryGateway.query(
                new GetAllTransfersQuery(),
                ResponseTypes.multipleInstancesOf(Transfer.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> getTransferById(@PathVariable String id) {
        return queryGateway.query(
                new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)
        );
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> getTransfersByBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(
                new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class)
        );
    }

    @GetMapping(value = "/watch/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Transfer> watch(@PathVariable String id) {
        SubscriptionQueryResult<Transfer, Transfer> result = queryGateway.subscriptionQuery(
                new WatchTransferEventQuery(id),
                ResponseTypes.instanceOf(Transfer.class),
                ResponseTypes.instanceOf(Transfer.class)
        );
        return result.initialResult().concatWith(result.updates());
    }
}
