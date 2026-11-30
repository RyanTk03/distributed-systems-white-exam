package ma.enset.ecom.inventoryservice.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.messaging.interceptors.JSR303ViolationException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletionException;

/** Transforme les erreurs (Axon, validation) en réponses JSON {status, message} lisibles par le front. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ApiError(int status, String message) {
    }

    /** Règle métier refusée par l'agrégat (ex. "Le nom du client est obligatoire"). */
    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> command(CommandExecutionException e) {
        return ResponseEntity.badRequest().body(new ApiError(400, rootMessage(e)));
    }

    /** La requête n'a pas trouvé de résultat (ex. "Client introuvable"). */
    @ExceptionHandler(QueryExecutionException.class)
    public ResponseEntity<ApiError> query(QueryExecutionException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, rootMessage(e)));
    }

    @ExceptionHandler(AggregateNotFoundException.class)
    public ResponseEntity<ApiError> notFound(AggregateNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, "Élément introuvable : " + e.getAggregateIdentifier()));
    }

    /** Les CompletableFuture renvoyés par les gateways enveloppent l'exception réelle. */
    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<ApiError> completion(CompletionException e) {
        Throwable cause = e.getCause();
        if (cause instanceof CommandExecutionException c) return command(c);
        if (cause instanceof QueryExecutionException q) return query(q);
        if (cause instanceof AggregateNotFoundException a) return notFound(a);
        return ResponseEntity.badRequest().body(new ApiError(400, rootMessage(e)));
    }

    /** Erreurs levées volontairement par les contrôleurs (ex. "Catégorie introuvable"). */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> status(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ApiError(e.getStatusCode().value(), e.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage()).findFirst().orElse("Requête invalide");
        return ResponseEntity.badRequest().body(new ApiError(400, message));
    }

    @ExceptionHandler(JSR303ViolationException.class)
    public ResponseEntity<ApiError> jsr303(JSR303ViolationException e) {
        return ResponseEntity.badRequest().body(new ApiError(400, e.getMessage()));
    }

    /** Message le plus parlant : celui de la cause la plus profonde. */
    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) t = t.getCause();
        String message = t.getMessage() != null ? t.getMessage() : e.getMessage();
        // Une exception levée dans un handler (même local) revient via Axon Server avec ce préfixe
        String prefix = "An exception was thrown by the remote message handling component: ";
        return message != null && message.startsWith(prefix) ? message.substring(prefix.length()) : message;
    }
}
