package br.edu.univassouras.vasscommerce.categoria.dto;

import br.edu.univassouras.vasscommerce.categoria.Categoria;

/** Representação de uma categoria devolvida pela API. */
public record CategoriaResponse(Long id, String nome, String descricao) {

    public static CategoriaResponse de(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getDescricao());
    }
}
