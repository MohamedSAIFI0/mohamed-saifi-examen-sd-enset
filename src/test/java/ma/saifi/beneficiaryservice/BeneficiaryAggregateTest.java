package ma.saifi.beneficiaryservice;

import ma.saifi.beneficiaryservice.commande.aggregates.BeneficiaryAggregate;
import ma.saifi.beneficiaryservice.commande.commandes.AddBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.commandes.DeleteBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.commandes.UpdateBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryCreatedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryDeletedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryUpdatedEvent;
import ma.saifi.beneficiaryservice.enums.PersonType;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class BeneficiaryAggregateTest {

    private static final String RIB_VALIDE = "230780123456789012345678";
    private static final String NOUVEAU_RIB = "007780000123456789012345";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void testCreateBeneficiaryPhysique() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddBeneficiaryCommand(id, "Alami", "Youssef", RIB_VALIDE, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(id, "Alami", "Youssef", RIB_VALIDE, PersonType.PHYSIQUE));
    }

    @Test
    void testCreateBeneficiaryMorale() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddBeneficiaryCommand(id, "ENSET SARL", null, RIB_VALIDE, PersonType.MORALE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(id, "ENSET SARL", null, RIB_VALIDE, PersonType.MORALE));
    }

    @Test
    void testCreateWithInvalidRib() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddBeneficiaryCommand(id, "Alami", "Youssef", "12345", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testCreateWithZeroRib() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddBeneficiaryCommand(id, "Alami", "Youssef", "000000000000000000000000", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testCreatePhysiqueWithoutPrenom() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddBeneficiaryCommand(id, "Alami", " ", RIB_VALIDE, PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testCreateWithoutNom() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddBeneficiaryCommand(id, "", "Youssef", RIB_VALIDE, PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testUpdateBeneficiary() {
        String id = UUID.randomUUID().toString();
        fixture.given(new BeneficiaryCreatedEvent(id, "Alami", "Youssef", RIB_VALIDE, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(id, "Alami", "Karim", NOUVEAU_RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryUpdatedEvent(id, "Alami", "Karim", NOUVEAU_RIB, PersonType.PHYSIQUE));
    }

    @Test
    void testUpdateDeletedBeneficiary() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                        new BeneficiaryCreatedEvent(id, "Alami", "Youssef", RIB_VALIDE, PersonType.PHYSIQUE),
                        new BeneficiaryDeletedEvent(id)
                )
                .when(new UpdateBeneficiaryCommand(id, "Alami", "Karim", NOUVEAU_RIB, PersonType.PHYSIQUE))
                .expectException(IllegalStateException.class);
    }

    @Test
    void testDeleteBeneficiary() {
        String id = UUID.randomUUID().toString();
        fixture.given(new BeneficiaryCreatedEvent(id, "Alami", "Youssef", RIB_VALIDE, PersonType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand(id))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryDeletedEvent(id));
    }
}
