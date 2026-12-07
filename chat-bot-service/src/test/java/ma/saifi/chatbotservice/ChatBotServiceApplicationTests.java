package ma.saifi.chatbotservice;

import ma.saifi.chatbotservice.agents.BankAssistantAgent;
import ma.saifi.chatbotservice.controllers.ChatBotController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ChatBotServiceApplicationTests {

    @Autowired
    private BankAssistantAgent assistantAgent;

    @Autowired
    private ChatBotController chatBotController;

    @Test
    void contextLoads() {
        assertNotNull(assistantAgent);
        assertNotNull(chatBotController);
    }
}
