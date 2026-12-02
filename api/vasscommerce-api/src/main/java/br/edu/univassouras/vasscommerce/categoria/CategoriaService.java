package br.edu.univassouras.vasscommerce.categoria;

import br.edu.univassouras.vasscommerce.categoria.dto.CategoriaRequest;
import br.edu.univassouras.vasscommerce.categoria.dto.CategoriaResponse;
import br.edu.univassouras.vasscommerce.erro.ConflitoException;
import br.edu.univassouras.vasscommerce.erro.RecursoNaoEncontradoException;
import br.edu.univassouras.vasscommerce.produto.ProdutoRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;

    public CategoriaService(CategoriaRepository categorias, ProdutoRepository produtos) {
        this.categorias = categorias;
        this.produtos = produtos;
    }

    /** Ordem alfabética do português: "Áudio" fica entre "Acessórios" e "Cadeiras". */
    public List<CategoriaResponse> listar() {
        Collator portugues = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        return categorias.findAll().stream()
                .sorted(Comparator.comparing(Categoria::getNome, portugues))
                .map(CategoriaResponse::de)
                .toList();
    }

    public CategoriaResponse buscarPorId(Long id) {
        return CategoriaResponse.de(encontrar(id));
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest dados) {
        if (categorias.existsByNomeIgnoreCase(dados.nome().trim())) {
            throw nomeRepetido(dados.nome());
        }
        return CategoriaResponse.de(categorias.save(dados.paraCategoria()));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest dados) {
        Categoria categoria = encontrar(id);
        if (categorias.existsByNomeIgnoreCaseAndIdNot(dados.nome().trim(), id)) {
            throw nomeRepetido(dados.nome());
        }
        categoria.alterarDados(dados.nome(), dados.descricao());
        return CategoriaResponse.de(categoria);
    }

    @Transactional
    public void remover(Long id) {
        Categoria categoria = encontrar(id);
        if (produtos.existsByCategoriaId(id)) {
            throw new ConflitoException("A categoria \"" + categoria.getNome()
                    + "\" possui produtos e não pode ser excluída.");
        }
        categorias.delete(categoria);
    }

    private Categoria encontrar(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }

    private static ConflitoException nomeRepetido(String nome) {
        return new ConflitoException("Já existe uma categoria chamada \"" + nome.trim() + "\".");
    }
}
