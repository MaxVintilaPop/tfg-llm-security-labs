package es.max.tfg.helpdesk;

public record ChatResult(
        String requestId,
        String timestampUtc,
        String appVersion,
        String scenario,
        String modelRequested,
        String modelReported,
        double temperatureRequested,
        long llmCallDurationMs,
        String userInput,
        String answer,
        String rawModelOutput,
        String procedureId,
        String validationDecision) {
}