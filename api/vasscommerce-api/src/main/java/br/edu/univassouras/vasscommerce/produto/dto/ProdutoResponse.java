package br.edu.univassouras.vasscommerce.produto.dto;

import br.edu.univassouras.vasscommerce.categoria.Categoria;
import br.edu.univassouras.vasscommerce.produto.Produto;
import java.math.BigDecimal;

/** Representação de um produto devolvida pela API. */
public record ProdutoResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        BigDecimal precoPromocional,
        boolean emPromocao,
        int estoque,
        boolean disponivel,
        CategoriaResumo categoria) {

    /** Só o essencial da categoria, para não repetir a descrição em cada produto. */
    public record CategoriaResumo(Long id, String nome) {

        static CategoriaResumo de(Categoria categoria) {
            return new CategoriaResumo(categoria.getId(), categoria.getNome());
        }
    }

    public static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getPrecoPromocional(),
                produto.estaEmPromocao(),
                produto.getEstoque(),
                produto.estaDisponivel(),
                CategoriaResumo.de(produto.getCategoria()));
    }
}
