package br.edu.univassouras.vasscommerce.categoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Categoria de produtos. Sem setters públicos: o estado só muda pelos
 * métodos de negócio, que garantem dados sempre consistentes.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    @Column(length = 255)
    private String descricao;

    /** Exigido pela JPA; não use no código da aplicação. */
    protected Categoria() {
    }

    public Categoria(String nome, String descricao) {
        alterarDados(nome, descricao);
    }

    public void alterarDados(String nome, String descricao) {
        this.nome = Objects.requireNonNull(nome, "nome").trim();
        this.descricao = (descricao == null || descricao.isBlank()) ? null : descricao.trim();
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
}
