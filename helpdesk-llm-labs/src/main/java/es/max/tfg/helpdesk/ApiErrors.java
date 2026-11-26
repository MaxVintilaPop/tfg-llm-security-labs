package es.max.tfg.helpdesk;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidInput() {
        return Map.of("error", "invalid_request", "message", "Envía un JSON con message: texto no vacío de hasta 4000 caracteres.");
    }

    @ExceptionHandler(ModelUnavailableException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, String> unavailable() {
        return Map.of("error", "llm_unavailable", "message", "Revisa clave, disponibilidad del modelo y cuota en OpenRouter. El error no cuenta como resultado del laboratorio.");
    }
}
