package br.edu.univassouras.vasscommerce.erro;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatusCode;

/**
 * Corpo padronizado de toda resposta de erro.
 *
 * <pre>
 * { "status": 400, "error": "Há campos inválidos.",
 *   "fields": { "preco": "O preço deve ser maior que zero." },
 *   "path": "/api/produtos", "timestamp": "2026-11-12T16:00:00Z" }
 * </pre>
 *
 * {@code fields} só aparece quando há erro de validação campo a campo.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErroResponse(
        int status,
        String error,
        Map<String, String> fields,
        String path,
        Instant timestamp) {

    public static ErroResponse de(HttpStatusCode status, String mensagem, String caminho) {
        return new ErroResponse(status.value(), mensagem, Map.of(), caminho, Instant.now());
    }

    public static ErroResponse comCampos(HttpStatusCode status, String mensagem,
                                         Map<String, String> campos, String caminho) {
        return new ErroResponse(status.value(), mensagem, campos, caminho, Instant.now());
    }
}
