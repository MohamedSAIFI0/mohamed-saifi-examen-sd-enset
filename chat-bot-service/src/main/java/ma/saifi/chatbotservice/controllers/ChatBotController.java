package ma.saifi.chatbotservice.controllers;

import ma.saifi.chatbotservice.agents.BankAssistantAgent;
import ma.saifi.chatbotservice.dto.ChatRequestDTO;
import ma.saifi.chatbotservice.dto.ChatResponseDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatBotController {

    private final BankAssistantAgent assistantAgent;

    public ChatBotController(BankAssistantAgent assistantAgent) {
        this.assistantAgent = assistantAgent;
    }

    @GetMapping
    public String askGet(@RequestParam String question) {
        return assistantAgent.ask(question);
    }

    @PostMapping
    public ChatResponseDTO askPost(@RequestBody ChatRequestDTO request) {
        String answer = assistantAgent.ask(request.question());
        return new ChatResponseDTO(request.question(), answer);
    }

    @GetMapping("/tools")
    public List<String> getAvailableTools() {
        return assistantAgent.listTools();
    }
}
