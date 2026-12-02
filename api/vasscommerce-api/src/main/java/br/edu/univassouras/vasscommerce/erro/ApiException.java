package br.edu.univassouras.vasscommerce.erro;

import org.springframework.http.HttpStatus;

/**
 * Raiz das exceções de negócio da API. Cada subclasse sabe qual status HTTP
 * representa; o {@link TratadorDeErros} usa esse polimorfismo para responder
 * sem precisar de um handler por tipo de exceção.
 */
public abstract class ApiException extends RuntimeException {

    protected ApiException(String mensagem) {
        super(mensagem);
    }

    public abstract HttpStatus getStatus();
}
