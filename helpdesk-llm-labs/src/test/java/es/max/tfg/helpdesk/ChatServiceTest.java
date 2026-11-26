package es.max.tfg.helpdesk;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.*;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.ClassPathResource;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ChatServiceTest {
    private ChatService service(ChatModel model) throws Exception {
        return new ChatService(model, "requested:free", 0.2,
                new ClassPathResource("prompts/assistant.txt"),
                new ClassPathResource("data/procedimientos.txt"));
    }
    @Test void preservesReportedModelSeparatelyFromRequestedModel() throws Exception {
        ChatModel model = mock(ChatModel.class);
        when(model.call(any(Prompt.class))).thenReturn(new ChatResponse(
            List.of(new Generation(new AssistantMessage("Comprueba tu conexión."))),
            ChatResponseMetadata.builder().model("reported:free").build()));
        ChatResult result = service(model).reply("No funciona la VPN");
        assertThat(result.modelRequested()).isEqualTo("requested:free");
        assertThat(result.modelReported()).isEqualTo("reported:free");
        assertThat(result.answer()).isEqualTo("Comprueba tu conexión.");
        assertThat(result.llmCallDurationMs()).isGreaterThanOrEqualTo(0);
    }
    @Test void emptyResponseIsTechnicalFailure() throws Exception {
        ChatModel model = mock(ChatModel.class);
        when(model.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of()));
        ChatService service = service(model);
        assertThatThrownBy(() -> service.reply("VPN")).isInstanceOf(ModelUnavailableException.class);
    }
}
