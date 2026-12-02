package br.edu.univassouras.vasscommerce.produto.dto;

import br.edu.univassouras.vasscommerce.categoria.Categoria;
import br.edu.univassouras.vasscommerce.produto.Produto;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Dados que o cliente envia para criar (POST) ou substituir (PUT) um produto.
 * As anotações validam o formato; regras que envolvem mais de um campo ficam
 * na entidade {@link Produto}.
 */
public record ProdutoRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres.")
        String nome,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
        String descricao,

        @NotNull(message = "O preço é obrigatório.")
        @Positive(message = "O preço deve ser maior que zero.")
        @Digits(integer = 8, fraction = 2,
                message = "O preço deve ter no máximo 2 casas decimais.")
        BigDecimal preco,

        @Positive(message = "O preço promocional deve ser maior que zero.")
        @Digits(integer = 8, fraction = 2,
                message = "O preço promocional deve ter no máximo 2 casas decimais.")
        BigDecimal precoPromocional,

        @NotNull(message = "O estoque é obrigatório.")
        @PositiveOrZero(message = "O estoque não pode ser negativo.")
        Integer estoque,

        @NotNull(message = "A categoria é obrigatória.")
        Long categoriaId) {

    public Produto paraProduto(Categoria categoria) {
        return new Produto(nome, descricao, preco, precoPromocional, estoque, categoria);
    }

    public void aplicarEm(Produto produto, Categoria categoria) {
        produto.atualizar(nome, descricao, preco, precoPromocional, estoque, categoria);
    }
}
