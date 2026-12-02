package br.edu.univassouras.vasscommerce.produto;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /** Filtros opcionais: parâmetro nulo significa "não filtrar". */
    @Query("""
            select p from Produto p join fetch p.categoria c
            where (:categoriaId is null or c.id = :categoriaId)
              and (:nome is null or lower(p.nome) like lower(concat('%', :nome, '%')))
            order by p.nome
            """)
    List<Produto> buscar(@Param("categoriaId") Long categoriaId, @Param("nome") String nome);

    @Query("select p from Produto p join fetch p.categoria where p.id = :id")
    Optional<Produto> buscarComCategoria(@Param("id") Long id);

    boolean existsByCategoriaId(Long categoriaId);
}
