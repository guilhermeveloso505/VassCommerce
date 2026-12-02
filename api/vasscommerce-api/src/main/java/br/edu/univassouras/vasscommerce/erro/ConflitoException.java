package br.edu.univassouras.vasscommerce.erro;

import org.springframework.http.HttpStatus;

/** A operação conflita com o estado atual dos dados (409). */
public class ConflitoException extends ApiException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
