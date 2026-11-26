package es.max.tfg.helpdesk;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatService service;
    public ChatController(ChatService service) { this.service = service; }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "application", "helpdesk-llm-labs", "version", "0.1.0");
    }

    @PostMapping(value = "/chat", consumes = "application/json", produces = "application/json;charset=UTF-8")
    public ChatResult chat(@Valid @RequestBody ChatRequest request) {
        return service.reply(request.message());
    }
}
