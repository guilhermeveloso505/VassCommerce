package br.edu.univassouras.vasscommerce.erro;

import org.springframework.http.HttpStatus;

/** Os dados têm formato válido, mas violam uma regra de negócio (422). */
public class RegraDeNegocioException extends ApiException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.UNPROCESSABLE_CONTENT;
    }
}
