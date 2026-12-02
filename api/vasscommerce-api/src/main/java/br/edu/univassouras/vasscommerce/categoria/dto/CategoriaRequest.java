package br.edu.univassouras.vasscommerce.categoria.dto;

import br.edu.univassouras.vasscommerce.categoria.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dados que o cliente envia para criar ou substituir (PUT) uma categoria. */
public record CategoriaRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres.")
        String nome,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String descricao) {

    public Categoria paraCategoria() {
        return new Categoria(nome, descricao);
    }
}
