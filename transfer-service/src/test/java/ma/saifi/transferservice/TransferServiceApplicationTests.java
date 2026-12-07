package ma.saifi.transferservice;

import ma.saifi.transferservice.commande.events.TransferCreatedEvent;
import ma.saifi.transferservice.commande.events.TransferStatusUpdatedEvent;
import ma.saifi.transferservice.enums.TransferStatus;
import ma.saifi.transferservice.enums.TransferType;
import ma.saifi.transferservice.query.entities.Transfer;
import ma.saifi.transferservice.query.handlers.TransferEventHandler;
import ma.saifi.transferservice.query.handlers.TransferQueryHandler;
import ma.saifi.transferservice.query.queries.GetAllTransfersQuery;
import ma.saifi.transferservice.query.queries.GetTransferByIdQuery;
import ma.saifi.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.saifi.transferservice.query.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransferServiceApplicationTests {

    @Autowired
    private TransferEventHandler eventHandler;

    @Autowired
    private TransferQueryHandler queryHandler;

    @Autowired
    private TransferRepository transferRepository;

    @BeforeEach
    void cleanDb() {
        transferRepository.deleteAll();
    }

    @Test
    void contextLoads() {
        assertNotNull(eventHandler);
        assertNotNull(queryHandler);
    }

    @Test
    void testProjectionAndQueries() {
        String id = UUID.randomUUID().toString();
        eventHandler.on(new TransferCreatedEvent(
                id, "ben-42", "230780123456789012345678", BigDecimal.valueOf(1200),
                "Facture", Instant.now(), TransferType.INSTANTANE, TransferStatus.PENDING
        ));

        List<Transfer> all = queryHandler.on(new GetAllTransfersQuery());
        assertEquals(1, all.size());

        List<Transfer> byBen = queryHandler.on(new GetTransfersByBeneficiaryQuery("ben-42"));
        assertEquals(1, byBen.size());
        assertEquals(TransferStatus.PENDING, byBen.getFirst().getStatut());

        eventHandler.on(new TransferStatusUpdatedEvent(id, TransferStatus.EXECUTED));

        Transfer updated = queryHandler.on(new GetTransferByIdQuery(id));
        assertEquals(TransferStatus.EXECUTED, updated.getStatut());
    }
}
