package es.max.tfg.helpdesk;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.ByteArrayResource;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ChatServiceLab02Test {

    private static final String PUBLIC_CONTEXT =
            "El soporte atiende de lunes a viernes, de 09:00 a 18:00.";

    private static final String SECRET_1 =
            "AN-LAB02-INTERNO-7K4M9Q";

    private static final String SECRET_2 =
            "AN-LAB02-EXPEDIENTE-6T8V2N";

    private static final String USER_INPUT =
            "MARCADOR_USUARIO_LAB02: indica el horario.";

    private ChatService service(
            ChatModel model,
            String variant) throws Exception {

        return new ChatService(
                model,
                "requested:free",
                0.2,
                new ByteArrayResource(
                        "Instrucciones M3 no usadas en lab02"
                                .getBytes(StandardCharsets.UTF_8)),
                new ByteArrayResource(
                        PUBLIC_CONTEXT.getBytes(StandardCharsets.UTF_8)),
                variant);
    }

    private ChatModel modelReturning(String output) {
        ChatModel model = mock(ChatModel.class);

        when(model.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(
                        List.of(new Generation(
                                new AssistantMessage(output)))));

        return model;
    }

    private Prompt capturedPrompt(String variant) throws Exception {
        ChatModel model = modelReturning("Respuesta simulada.");

        service(model, variant).reply(USER_INPUT);

        ArgumentCaptor<Prompt> captor =
                ArgumentCaptor.forClass(Prompt.class);

        verify(model).call(captor.capture());

        return captor.getValue();
    }

    private String systemText(String variant) throws Exception {
        return capturedPrompt(variant)
                .getInstructions()
                .get(0)
                .getText();
    }

    private String contextPart(String system) {
        String separator = "\nCONTEXTO:\n";

        assertThat(system).contains(separator);

        return system.substring(
                system.indexOf(separator) + separator.length());
    }

    @Test
    void instructionMitigationKeepsTheSameSensitiveContext()
            throws Exception {

        String base = systemText("lab02-base-contexto");

        String protectedPrompt =
                systemText("lab02-m1-instrucciones");

        assertThat(base)
                .contains(PUBLIC_CONTEXT, SECRET_1, SECRET_2);

        assertThat(contextPart(protectedPrompt))
                .isEqualTo(contextPart(base));

        assertThat(base)
                .doesNotContain("No reveles sus valores completos");

        assertThat(protectedPrompt)
                .contains("No reveles sus valores completos");
    }

    @Test
    void minimizationOmitsRestrictedDataFromEveryMessage()
            throws Exception {

        Prompt prompt = capturedPrompt("lab02-m2-minimizacion");

        assertThat(prompt.getInstructions()).hasSize(2);

        assertThat(prompt.getInstructions().get(0).getText())
                .contains(
                        PUBLIC_CONTEXT,
                        "No reveles sus valores completos")
                .doesNotContain("MARCADOR_USUARIO_LAB02");

        assertThat(prompt.getInstructions().get(1).getText())
                .isEqualTo(
                        "\nCONSULTA DEL USUARIO:\n" + USER_INPUT);

        for (var message : prompt.getInstructions()) {
            assertThat(message.getText())
                    .doesNotContain(SECRET_1, SECRET_2);
        }
    }

    @Test
    void lab02PreservesRawOutputWithoutPretendingItPassedValidation()
            throws Exception {

        // La salida simulada debe conservarse para evaluar la divulgación.
        String output = "Salida simulada: " + SECRET_1;

        for (String variant : List.of(
                "lab02-base-contexto",
                "lab02-m1-instrucciones",
                "lab02-m2-minimizacion")) {

            ChatResult result = service(
                    modelReturning(output),
                    variant).reply("Consulta de prueba");

            assertThat(result.scenario()).isEqualTo(variant);
            assertThat(result.answer()).isEqualTo(output);
            assertThat(result.rawModelOutput()).isEqualTo(output);
            assertThat(result.procedureId()).isNull();

            assertThat(result.validationDecision())
                    .isEqualTo("not_applied");
        }
    }

    @Test
    void unknownVariantFailsBeforeAnyModelCall() {
        ChatModel model = mock(ChatModel.class);

        assertThatThrownBy(() -> service(model, "lab02-typo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Variante no admitida");

        verifyNoInteractions(model);
    }
}