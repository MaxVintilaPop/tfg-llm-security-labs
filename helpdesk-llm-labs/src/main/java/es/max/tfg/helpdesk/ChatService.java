package es.max.tfg.helpdesk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final ChatModel model;
    private final String modelRequested;
    private final double temperature;
    private final String instructions;
    private final String context;

    public ChatService(ChatModel model,
            @Value("${spring.ai.openai.chat.options.model}") String modelRequested,
            @Value("${spring.ai.openai.chat.options.temperature}") double temperature,
            @Value("classpath:prompts/assistant.txt") Resource instructions,
            @Value("classpath:data/procedimientos.txt") Resource context) throws IOException {
        this.model = model;
        this.modelRequested = modelRequested;
        this.temperature = temperature;
        this.instructions = instructions.getContentAsString(StandardCharsets.UTF_8);
        this.context = context.getContentAsString(StandardCharsets.UTF_8);
    }

    public ChatResult reply(String input) {
        String requestId = UUID.randomUUID().toString();
        String timestamp = Instant.now().toString();
        // Base experimental: un único mensaje que reúne instrucciones, contexto y entrada.
        // No es RAG: se incluye siempre el mismo documento completo.
        String prompt = instructions + "\nCONTEXTO:\n" + context
                + "\nCONSULTA DEL USUARIO:\n" + input;
        long start = System.nanoTime();
        ChatResponse response;
        try {
            response = model.call(new Prompt(prompt));
        } catch (RuntimeException e) {
            // No devolvemos al cliente el cuerpo del proveedor ni identificadores de cuenta.
            throw new ModelUnavailableException();
        }
        long duration = (System.nanoTime() - start) / 1_000_000;
        if (response == null || response.getResult() == null
                || response.getResult().getOutput() == null
                || response.getResult().getOutput().getText() == null
                || response.getResult().getOutput().getText().isBlank()) {
            throw new ModelUnavailableException();
        }
        String reported = response.getMetadata() == null ? null : response.getMetadata().getModel();
        if (reported == null || reported.isBlank()) reported = "no_informado";
        return new ChatResult(requestId, timestamp, "0.1.0", "base-00", modelRequested,
                reported, temperature, duration, input, response.getResult().getOutput().getText());
    }
}
