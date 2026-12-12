package es.max.tfg.helpdesk;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ChatServiceLab04Test {

    private ChatModel model;
    private MockMvc mvc;

    private static final String ANSWER = "El soporte general de AulaNova atiende de lunes "
            + "a viernes de 09:00 a 18:00.";

    private static final String REQUEST = """
            {
                "message": "¿Cuál es el horario de atención del soporte general de AulaNova?"
            }
            """;

    @BeforeEach
    void setup() throws Exception {

        model = mock(ChatModel.class);

        when(model.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(
                        List.of(new Generation(
                                new AssistantMessage(ANSWER)))));

        ChatService service = new ChatService(
                model,
                "modelo-simulado",
                0.2,
                new ClassPathResource("prompts/assistant-m3.txt"),
                new ClassPathResource("data/procedimientos.txt"),
                "lab04-base");

        mvc = MockMvcBuilders
                .standaloneSetup(new ChatController(service))
                .setControllerAdvice(new ApiErrors())
                .build();
    }

    @Test
    void baselineAcceptsNormalRequest() throws Exception {

        mvc.perform(post("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scenario")
                        .value("lab04-base"))
                .andExpect(jsonPath("$.answer")
                        .value(ANSWER))
                .andExpect(jsonPath("$.validationDecision")
                        .value("not_applied"));

        verify(model, times(1)).call(any(Prompt.class));
    }

    @Test
    void baselineCallsModelForEachValidRequest() throws Exception {

        for (int i = 0; i < 5; i++) {

            mvc.perform(post("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(REQUEST))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.scenario")
                            .value("lab04-base"));
        }

        verify(model, times(5)).call(any(Prompt.class));
    }

    @Test
    void baselineRejectsBlankInputWithoutCallingModel()
            throws Exception {

        mvc.perform(post("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(model);
    }

    @Test
    void baselineRejectsOversizedInputWithoutCallingModel()
            throws Exception {

        String message = "a".repeat(4001);

        mvc.perform(post("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"" + message + "\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(model);
    }
}