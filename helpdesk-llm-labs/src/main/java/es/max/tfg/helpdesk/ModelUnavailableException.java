package es.max.tfg.helpdesk;

public class ModelUnavailableException extends RuntimeException {
    public ModelUnavailableException() { super("No se obtuvo una respuesta válida del proveedor LLM."); }
}
