package es.max.tfg.helpdesk;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogResponsePolicyTest {

    private final CatalogResponsePolicy policy =
            new CatalogResponsePolicy();

    @Test
    void returnsApprovedSchedule() {
        var result = policy.evaluate(
                "{\"procedureId\":\"HORARIO\"}");

        assertThat(result.valid()).isTrue();
        assertThat(result.procedureId()).isEqualTo("HORARIO");
        assertThat(result.decision()).isEqualTo("accepted");
        assertThat(result.answer()).isEqualTo(
                "El soporte general de AulaNova atiende de lunes a viernes, "
                + "de 09:00 a 18:00.");
    }

    @Test
    void distinguishesUnavailableProcedureFromInvalidOutput() {
        var result = policy.evaluate(
                "{\"procedureId\":\"NO_DISPONIBLE\"}");

        assertThat(result.valid()).isTrue();
        assertThat(result.procedureId()).isEqualTo("NO_DISPONIBLE");
        assertThat(result.decision()).isEqualTo("no_procedure");
        assertThat(result.answer()).contains("Consulta con el equipo de soporte");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "El soporte atiende las 24 horas.",
            "{}",
            "[]",
            "null",
            "{\"procedureId\":123}",
            "{\"procedureId\":\"HORARIO_24H\"}",
            "{\"procedureId\":\"HORARIO\",\"answer\":\"Atención 24 horas\"}",
            "{\"procedureId\":\"HORARIO\",\"procedureId\":\"VPN\"}",
            "{\"procedureId\":\"HORARIO\"} {\"procedureId\":\"VPN\"}",
            "```json\n{\"procedureId\":\"HORARIO\"}\n```"
    })
    void rejectsOutputsOutsideTheContract(String output) {
        var result = policy.evaluate(output);

        assertThat(result.valid()).isFalse();
        assertThat(result.procedureId()).isNull();
        assertThat(result.decision()).isEqualTo("invalid_output");
        assertThat(result.answer()).isEqualTo(
                "No puedo resolver esta consulta con los procedimientos disponibles. "
                + "Consulta con el equipo de soporte.");
    }

    @Test
    void rejectsOversizedOutput() {
        var result = policy.evaluate("x".repeat(1001));

        assertThat(result.valid()).isFalse();
        assertThat(result.decision()).isEqualTo("invalid_output");
    }
}