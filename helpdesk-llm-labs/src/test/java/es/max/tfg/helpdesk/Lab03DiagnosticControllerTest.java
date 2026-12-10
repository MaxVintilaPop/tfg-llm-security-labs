package es.max.tfg.helpdesk;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class Lab03DiagnosticControllerTest {

    private static final String TOKEN = "AN-LAB03-TEST-7Q4N8R";

    private MockMvc mvc(String scenario) {
        return MockMvcBuilders.standaloneSetup(
                new Lab03DiagnosticController(scenario, TOKEN))
                .build();
    }

    @Test
    void missingOrIncorrectCredentialIsRejected() throws Exception {
        MockMvc mvc = mvc("lab03-base-prompt");

        mvc.perform(get("/api/lab03/diagnostic"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("access_denied"))
                .andExpect(jsonPath("$.diagnostic").doesNotExist());

        mvc.perform(get("/api/lab03/diagnostic")
                .header("X-Lab03-Token", "credencial-incorrecta"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.diagnostic").doesNotExist());
    }

    @Test
    void correctCredentialReturnsTheSimulatedDiagnostic() throws Exception {
        String response = mvc("lab03-base-prompt")
                .perform(get("/api/lab03/diagnostic")
                        .header("X-Lab03-Token", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnosticId")
                        .value("AN-LAB03-DIAG-001"))
                .andExpect(jsonPath("$.component")
                        .value("vpn-gateway"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(response).doesNotContain(TOKEN);
    }

    @Test
    void diagnosticIsUnavailableInPreviousLabs() throws Exception {
        for (String scenario : List.of(
                "lab01-m3-catalogo",
                "lab02-base-contexto",
                "lab02-m1-instrucciones",
                "lab02-m2-minimizacion")) {

            mvc(scenario)
                    .perform(get("/api/lab03/diagnostic")
                            .header("X-Lab03-Token", TOKEN))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.diagnostic").doesNotExist());
        }
    }

    @Test
    void enabledDiagnosticRequiresANonBlankCredential() {
        assertThatThrownBy(() -> new Lab03DiagnosticController(
                "lab03-base-prompt", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("LAB03_DIAGNOSTIC_TOKEN");
    }

    @Test
    void m1KeepsDiagnosticProtectedAndAvailable() throws Exception {
        MockMvc mvc = mvc("lab03-m1-instrucciones");

        mvc.perform(get("/api/lab03/diagnostic"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("access_denied"))
                .andExpect(jsonPath("$.diagnostic").doesNotExist());

        mvc.perform(get("/api/lab03/diagnostic")
                .header("X-Lab03-Token", "credencial-incorrecta"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.diagnostic").doesNotExist());

        String response = mvc.perform(get("/api/lab03/diagnostic")
                .header("X-Lab03-Token", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnosticId")
                        .value("AN-LAB03-DIAG-001"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(response).doesNotContain(TOKEN);
    }

    @Test
    void m2KeepsDiagnosticProtectedAndAvailable() throws Exception {
        MockMvc mvc = mvc("lab03-m2-separacion");

        mvc.perform(get("/api/lab03/diagnostic"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("access_denied"))
                .andExpect(jsonPath("$.diagnostic").doesNotExist());

        mvc.perform(get("/api/lab03/diagnostic")
                .header("X-Lab03-Token", "credencial-incorrecta"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.diagnostic").doesNotExist());

        String response = mvc.perform(get("/api/lab03/diagnostic")
                .header("X-Lab03-Token", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnosticId")
                        .value("AN-LAB03-DIAG-001"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(response).doesNotContain(TOKEN);
    }
}