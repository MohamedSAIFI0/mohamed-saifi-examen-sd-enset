package ma.saifi.transferservice;

import ma.saifi.transferservice.commande.aggregates.TransferAggregate;
import ma.saifi.transferservice.commande.commandes.CreateTransferCommand;
import ma.saifi.transferservice.commande.commandes.UpdateTransferStatusCommand;
import ma.saifi.transferservice.commande.events.TransferCreatedEvent;
import ma.saifi.transferservice.commande.events.TransferStatusUpdatedEvent;
import ma.saifi.transferservice.enums.TransferStatus;
import ma.saifi.transferservice.enums.TransferType;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.axonframework.test.matchers.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

class TransferAggregateTest {

    private static final String RIB_OK = "230780123456789012345678";
    private static final String RIB_SOLDE_ZERO = "230780123456789012340000";

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    @Test
    void testCreateValidTransfer() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(id, "ben-1", RIB_OK, BigDecimal.valueOf(500), "Loyer", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(Matchers.payloadsMatching(Matchers.exactSequenceOf(
                        Matchers.matches(payload -> {
                            if (!(payload instanceof TransferCreatedEvent e)) return false;
                            return id.equals(e.getId())
                                    && "ben-1".equals(e.getBeneficiaryId())
                                    && RIB_OK.equals(e.getRibCompteDebite())
                                    && BigDecimal.valueOf(500).compareTo(e.getMontant()) == 0
                                    && TransferType.NORMAL == e.getType()
                                    && TransferStatus.PENDING == e.getStatut()
                                    && e.getDate() != null;
                        })
                )));
    }

    @Test
    void testRejectAmountEqualTo100() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(id, "ben-1", RIB_OK, BigDecimal.valueOf(100), "Test", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testRejectAmountLessThan100() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(id, "ben-1", RIB_OK, BigDecimal.valueOf(50), "Test", TransferType.INSTANTANE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testRejectInsufficientBalance() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(id, "ben-1", RIB_OK, BigDecimal.valueOf(60000), "Gros virement", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testRejectEmptyAccountBalance() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(id, "ben-1", RIB_SOLDE_ZERO, BigDecimal.valueOf(250), "Test", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testPendingToExecutedAllowed() {
        String id = UUID.randomUUID().toString();
        fixture.given(createdEvent(id))
                .when(new UpdateTransferStatusCommand(id, TransferStatus.EXECUTED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferStatusUpdatedEvent(id, TransferStatus.EXECUTED));
    }

    @Test
    void testPendingToRejectedAllowed() {
        String id = UUID.randomUUID().toString();
        fixture.given(createdEvent(id))
                .when(new UpdateTransferStatusCommand(id, TransferStatus.REJECTED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferStatusUpdatedEvent(id, TransferStatus.REJECTED));
    }

    @Test
    void testPendingToCanceledAllowed() {
        String id = UUID.randomUUID().toString();
        fixture.given(createdEvent(id))
                .when(new UpdateTransferStatusCommand(id, TransferStatus.CANCELED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferStatusUpdatedEvent(id, TransferStatus.CANCELED));
    }

    @Test
    void testExecutedToCanceledForbidden() {
        String id = UUID.randomUUID().toString();
        fixture.given(createdEvent(id), new TransferStatusUpdatedEvent(id, TransferStatus.EXECUTED))
                .when(new UpdateTransferStatusCommand(id, TransferStatus.CANCELED))
                .expectException(IllegalStateException.class);
    }

    @Test
    void testRejectedToExecutedForbidden() {
        String id = UUID.randomUUID().toString();
        fixture.given(createdEvent(id), new TransferStatusUpdatedEvent(id, TransferStatus.REJECTED))
                .when(new UpdateTransferStatusCommand(id, TransferStatus.EXECUTED))
                .expectException(IllegalStateException.class);
    }

    @Test
    void testCanceledToExecutedForbidden() {
        String id = UUID.randomUUID().toString();
        fixture.given(createdEvent(id), new TransferStatusUpdatedEvent(id, TransferStatus.CANCELED))
                .when(new UpdateTransferStatusCommand(id, TransferStatus.EXECUTED))
                .expectException(IllegalStateException.class);
    }

    private TransferCreatedEvent createdEvent(String id) {
        return new TransferCreatedEvent(
                id, "ben-1", RIB_OK, BigDecimal.valueOf(500), "Loyer", Instant.now(), TransferType.NORMAL, TransferStatus.PENDING
        );
    }
}
