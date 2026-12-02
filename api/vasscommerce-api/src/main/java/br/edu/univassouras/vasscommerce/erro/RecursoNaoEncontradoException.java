package br.edu.univassouras.vasscommerce.erro;

import org.springframework.http.HttpStatus;

/** O recurso indicado na URI não existe (404). */
public class RecursoNaoEncontradoException extends ApiException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " não encontrado(a).");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
