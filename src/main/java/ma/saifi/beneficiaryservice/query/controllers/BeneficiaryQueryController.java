package ma.saifi.beneficiaryservice.query.controllers;

import ma.saifi.beneficiaryservice.query.entities.Beneficiary;
import ma.saifi.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.saifi.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.saifi.beneficiaryservice.query.queries.WatchBeneficiaryEventQuery;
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
@RequestMapping("/query/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Beneficiary>> getAllBeneficiaries() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiary.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> getBeneficiaryById(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        );
    }

    @GetMapping(value = "/watch/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Beneficiary> watch(@PathVariable String id) {
        SubscriptionQueryResult<Beneficiary, Beneficiary> result = queryGateway.subscriptionQuery(
                new WatchBeneficiaryEventQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class),
                ResponseTypes.instanceOf(Beneficiary.class)
        );
        return result.initialResult().concatWith(result.updates());
    }
}
