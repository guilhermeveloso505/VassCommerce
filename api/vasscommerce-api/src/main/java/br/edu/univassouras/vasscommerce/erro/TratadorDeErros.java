package br.edu.univassouras.vasscommerce.erro;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converte qualquer exceção em um {@link ErroResponse}. Herda de
 * {@link ResponseEntityExceptionHandler}, que já trata os erros do próprio
 * Spring MVC (415, 405, 404 de rota...), e sobrescreve apenas o necessário.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    /** Exceções de negócio: o status vem da própria exceção (polimorfismo). */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErroResponse> tratarApiException(ApiException ex, WebRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErroResponse.de(ex.getStatus(), ex.getMessage(), caminho(request)));
    }

    /** Falhas do Bean Validation (@Valid): 400 com a mensagem de cada campo. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        // Uma mensagem por campo; "é obrigatório" vence as demais, pois é a primeira a corrigir.
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> {
            boolean obrigatorio = "NotBlank".equals(e.getCode()) || "NotNull".equals(e.getCode());
            if (obrigatorio || !campos.containsKey(e.getField())) {
                campos.put(e.getField(), e.getDefaultMessage());
            }
        });
        return ResponseEntity.badRequest().body(ErroResponse.comCampos(
                HttpStatus.BAD_REQUEST, "Há campos inválidos.", campos, caminho(request)));
    }

    /** JSON malformado ou com tipo errado (ex.: "preco": "abc"). */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return ResponseEntity.badRequest().body(ErroResponse.de(HttpStatus.BAD_REQUEST,
                "O corpo da requisição não é um JSON válido para este recurso.", caminho(request)));
    }

    /** Demais erros do Spring MVC: mantém o status e troca o corpo pelo nosso formato. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return ResponseEntity.status(status).headers(headers)
                .body(ErroResponse.de(status, mensagemPara(status), caminho(request)));
    }

    /** Qualquer outra falha: 500 sem expor detalhes internos ao cliente. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarInesperado(Exception ex, WebRequest request) {
        log.error("Erro inesperado", ex);
        return ResponseEntity.internalServerError().body(ErroResponse.de(
                HttpStatus.INTERNAL_SERVER_ERROR, "Erro inesperado no servidor.", caminho(request)));
    }

    private static String mensagemPara(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "Requisição inválida: confira os parâmetros enviados.";
            case 404 -> "Endereço não encontrado nesta API.";
            case 405 -> "Método HTTP não permitido neste endereço.";
            case 406 -> "Esta API só responde em JSON (Accept: application/json).";
            case 415 -> "Envie o corpo como JSON (Content-Type: application/json).";
            default -> "Não foi possível processar a requisição.";
        };
    }

    private static String caminho(WebRequest request) {
        return request instanceof ServletWebRequest servlet
                ? servlet.getRequest().getRequestURI()
                : null;
    }
}
