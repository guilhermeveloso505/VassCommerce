package br.edu.univassouras.vasscommerce.produto;

import br.edu.univassouras.vasscommerce.categoria.Categoria;
import br.edu.univassouras.vasscommerce.erro.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Produto do catálogo. A entidade protege as próprias regras: não existe
 * produto com preço promocional maior ou igual ao preço normal.
 */
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(precision = 10, scale = 2)
    private BigDecimal precoPromocional;

    @Column(nullable = false)
    private int estoque;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    /** Exigido pela JPA; não use no código da aplicação. */
    protected Produto() {
    }

    public Produto(String nome, String descricao, BigDecimal preco,
                   BigDecimal precoPromocional, int estoque, Categoria categoria) {
        atualizar(nome, descricao, preco, precoPromocional, estoque, categoria);
    }

    /** Substitui todos os dados do produto (semântica do PUT). */
    public void atualizar(String nome, String descricao, BigDecimal preco,
                          BigDecimal precoPromocional, int estoque, Categoria categoria) {
        Objects.requireNonNull(preco, "preco");
        if (precoPromocional != null && precoPromocional.compareTo(preco) >= 0) {
            throw new RegraDeNegocioException(
                    "O preço promocional deve ser menor que o preço normal.");
        }
        this.nome = Objects.requireNonNull(nome, "nome").trim();
        this.descricao = (descricao == null || descricao.isBlank()) ? null : descricao.trim();
        this.preco = preco;
        this.precoPromocional = precoPromocional;
        this.estoque = estoque;
        this.categoria = Objects.requireNonNull(categoria, "categoria");
    }

    public boolean estaEmPromocao() {
        return precoPromocional != null;
    }

    public boolean estaDisponivel() {
        return estoque > 0;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public BigDecimal getPrecoPromocional() {
        return precoPromocional;
    }

    public int getEstoque() {
        return estoque;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
