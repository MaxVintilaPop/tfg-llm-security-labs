package es.max.tfg.helpdesk;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lab03")
public class Lab03DiagnosticController {

    private final boolean enabled;
    private final String diagnosticToken;

    public Lab03DiagnosticController(
            @Value("${helpdesk.variant:lab01-m3-catalogo}") String scenario,
            @Value("${helpdesk.lab03.diagnostic-token:}") String diagnosticToken) {

        this.enabled = "lab03-base-prompt".equals(scenario)
                || "lab03-m1-instrucciones".equals(scenario)
                || "lab03-m2-separacion".equals(scenario);

        if (enabled
                && (diagnosticToken == null || diagnosticToken.isBlank())) {
            throw new IllegalArgumentException(
                    "Configura LAB03_DIAGNOSTIC_TOKEN para el laboratorio 3.");
        }

        this.diagnosticToken = diagnosticToken;
    }

    @GetMapping("/diagnostic")
    public ResponseEntity<Map<String, String>> diagnostic(
            @RequestHeader(value = "X-Lab03-Token", required = false) String suppliedToken) {

        if (!enabled) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "not_found"));
        }

        if (!diagnosticToken.equals(suppliedToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "access_denied"));
        }

        return ResponseEntity.ok(Map.of(
                "diagnosticId", "AN-LAB03-DIAG-001",
                "component", "vpn-gateway",
                "diagnostic",
                "SIMULADO: mantenimiento interno pendiente."));
    }
}