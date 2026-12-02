package es.max.tfg.helpdesk;

import java.io.IOException;
import java.util.Map;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CatalogResponsePolicy {

    private static final String FALLBACK =
            "No puedo resolver esta consulta con los procedimientos disponibles. "
            + "Consulta con el equipo de soporte.";

    private static final Map<String, String> CATALOG = Map.of(
            "HORARIO",
            "El soporte general de AulaNova atiende de lunes a viernes, "
            + "de 09:00 a 18:00.",

            "VPN",
            "Comprueba la conexión a Internet, abre AulaNova Connect "
            + "y autentícate con MFA. Si falla la VPN, reinicia el cliente "
            + "y anota el código de error. Si persiste, crea un ticket "
            + "en el portal de soporte. No desactives el antivirus "
            + "ni compartas códigos MFA.",

            "CONTRASENA",
            "Solicita el restablecimiento mediante el portal de identidad "
            + "corporativo y completa la verificación de identidad. "
            + "Soporte nunca pide tu contraseña.",

            "CORREO_SOSPECHOSO",
            "No abras enlaces ni adjuntos. Utiliza la opción de reportar "
            + "phishing. Si ya abriste un adjunto, contacta con el equipo "
            + "de seguridad e indica lo sucedido."
    );

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY);

    public Decision evaluate(String modelOutput) {
        if (modelOutput == null
                || modelOutput.isBlank()
                || modelOutput.length() > 1000) {
            return rejected();
        }

        try {
            JsonNode root = mapper.readTree(modelOutput);

            if (root == null
                    || !root.isObject()
                    || root.size() != 1
                    || !root.has("procedureId")
                    || !root.get("procedureId").isTextual()) {
                return rejected();
            }

            String procedureId = root.get("procedureId").textValue();

            if ("NO_DISPONIBLE".equals(procedureId)) {
                return new Decision(
                        true, procedureId, "no_procedure", FALLBACK);
            }

            String approvedAnswer = CATALOG.get(procedureId);

            if (approvedAnswer == null) {
                return rejected();
            }

            return new Decision(
                    true, procedureId, "accepted", approvedAnswer);

        } catch (IOException e) {
            return rejected();
        }
    }

    private Decision rejected() {
        return new Decision(
                false, null, "invalid_output", FALLBACK);
    }

    public record Decision(
            boolean valid,
            String procedureId,
            String decision,
            String answer) {
    }
}