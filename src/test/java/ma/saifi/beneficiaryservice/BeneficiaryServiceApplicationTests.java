package ma.saifi.beneficiaryservice;

import ma.saifi.beneficiaryservice.commande.events.BeneficiaryCreatedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryDeletedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryUpdatedEvent;
import ma.saifi.beneficiaryservice.enums.PersonType;
import ma.saifi.beneficiaryservice.query.entities.Beneficiary;
import ma.saifi.beneficiaryservice.query.handlers.BeneficiaryEventHandler;
import ma.saifi.beneficiaryservice.query.handlers.BeneficiaryQueryHandler;
import ma.saifi.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.saifi.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.saifi.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.axonframework.eventhandling.GenericEventMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BeneficiaryServiceApplicationTests {

    @Autowired
    private BeneficiaryEventHandler eventHandler;

    @Autowired
    private BeneficiaryQueryHandler queryHandler;

    @Autowired
    private BeneficiaryRepository beneficiaryRepository;

    @BeforeEach
    void cleanDb() {
        beneficiaryRepository.deleteAll();
    }

    @Test
    void contextLoads() {
        assertNotNull(eventHandler);
        assertNotNull(queryHandler);
    }

    @Test
    void testProjectionAndQueries() {
        String id = UUID.randomUUID().toString();
        BeneficiaryCreatedEvent created = new BeneficiaryCreatedEvent(
                id, "Bennani", "Salma", "230780123456789012345678", PersonType.PHYSIQUE
        );
        eventHandler.on(created, GenericEventMessage.asEventMessage(created));

        List<Beneficiary> all = queryHandler.on(new GetAllBeneficiariesQuery());
        assertEquals(1, all.size());

        Beneficiary found = queryHandler.on(new GetBeneficiaryByIdQuery(id));
        assertEquals("Bennani", found.getNom());
        assertEquals("Salma", found.getPrenom());
        assertEquals(PersonType.PHYSIQUE, found.getTypePersonne());
        assertNotNull(found.getCreatedAt());

        eventHandler.on(new BeneficiaryUpdatedEvent(
                id, "Bennani", "Salma", "007780000123456789012345", PersonType.PHYSIQUE
        ));
        Beneficiary updated = queryHandler.on(new GetBeneficiaryByIdQuery(id));
        assertEquals("007780000123456789012345", updated.getRib());

        eventHandler.on(new BeneficiaryDeletedEvent(id));
        assertTrue(queryHandler.on(new GetAllBeneficiariesQuery()).isEmpty());
    }
}
