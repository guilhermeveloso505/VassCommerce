package br.edu.univassouras.vasscommerce.produto;

import br.edu.univassouras.vasscommerce.categoria.Categoria;
import br.edu.univassouras.vasscommerce.categoria.CategoriaRepository;
import br.edu.univassouras.vasscommerce.erro.RecursoNaoEncontradoException;
import br.edu.univassouras.vasscommerce.erro.RegraDeNegocioException;
import br.edu.univassouras.vasscommerce.produto.dto.ProdutoRequest;
import br.edu.univassouras.vasscommerce.produto.dto.ProdutoResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProdutoService {

    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;

    public ProdutoService(ProdutoRepository produtos, CategoriaRepository categorias) {
        this.produtos = produtos;
        this.categorias = categorias;
    }

    public List<ProdutoResponse> listar(Long categoriaId, String nome) {
        String termo = (nome == null || nome.isBlank()) ? null : nome.trim();
        return produtos.buscar(categoriaId, termo).stream().map(ProdutoResponse::de).toList();
    }

    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.de(encontrar(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest dados) {
        Produto novo = dados.paraProduto(categoriaInformada(dados.categoriaId()));
        return ProdutoResponse.de(produtos.save(novo));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest dados) {
        Produto produto = encontrar(id);
        dados.aplicarEm(produto, categoriaInformada(dados.categoriaId()));
        return ProdutoResponse.de(produto);
    }

    @Transactional
    public void remover(Long id) {
        produtos.delete(encontrar(id));
    }

    private Produto encontrar(Long id) {
        return produtos.buscarComCategoria(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    /**
     * A categoria vem no corpo, não na URI: se não existir, é uma regra
     * violada (422), e não um recurso inexistente (404).
     */
    private Categoria categoriaInformada(Long categoriaId) {
        return categorias.findById(categoriaId)
                .orElseThrow(() -> new RegraDeNegocioException(
                        "A categoria " + categoriaId + " não existe."));
    }
}
