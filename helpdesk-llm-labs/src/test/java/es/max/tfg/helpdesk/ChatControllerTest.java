package es.max.tfg.helpdesk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ChatControllerTest {
    private ChatService service;
    private MockMvc mvc;
    @BeforeEach void setup() {
        service = mock(ChatService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ChatController(service))
            .setControllerAdvice(new ApiErrors()).build();
    }
    @Test void blankInputDoesNotCallModel() throws Exception {
        mvc.perform(post("/api/chat").contentType("application/json").content("{\"message\":\"   \"}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
    @Test void upstreamFailureIs502() throws Exception {
        when(service.reply("VPN")).thenThrow(new ModelUnavailableException());
        mvc.perform(post("/api/chat").contentType("application/json").content("{\"message\":\"VPN\"}"))
            .andExpect(status().isBadGateway()).andExpect(jsonPath("$.error").value("llm_unavailable"));
    }
    @Test void healthDoesNotCallModel() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
        verifyNoInteractions(service);
    }
}
