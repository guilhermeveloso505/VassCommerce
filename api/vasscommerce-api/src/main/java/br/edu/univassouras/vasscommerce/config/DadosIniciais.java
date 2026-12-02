package br.edu.univassouras.vasscommerce.config;

import br.edu.univassouras.vasscommerce.categoria.Categoria;
import br.edu.univassouras.vasscommerce.categoria.CategoriaRepository;
import br.edu.univassouras.vasscommerce.produto.Produto;
import br.edu.univassouras.vasscommerce.produto.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Popula o banco em memória a cada inicialização. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;

    public DadosIniciais(CategoriaRepository categorias, ProdutoRepository produtos) {
        this.categorias = categorias;
        this.produtos = produtos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categorias.count() > 0) {
            return;
        }
        Categoria perifericos = categoria("Periféricos", "Teclados, mouses e afins");
        Categoria monitores = categoria("Monitores", "Telas para trabalho e jogos");
        Categoria audio = categoria("Áudio", "Fones, headsets e caixas de som");
        Categoria cadeiras = categoria("Cadeiras", "Conforto para longas jornadas");
        categoria("Acessórios", "Categoria ainda sem produtos");

        produtos.saveAll(List.of(
                produto("Teclado Mecânico ABNT2", "Switches marrons e iluminação branca",
                        "249.90", "199.90", 15, perifericos),
                produto("Mouse Sem Fio", "Sensor de 7200 DPI e bateria recarregável",
                        "129.90", null, 30, perifericos),
                produto("Mousepad Grande", "90 x 40 cm, base antiderrapante",
                        "59.90", null, 0, perifericos),
                produto("Webcam Full HD", "1080p com microfone embutido",
                        "219.00", null, 8, perifericos),
                produto("Monitor 24 Full HD", "Painel IPS de 75 Hz",
                        "899.00", "799.00", 5, monitores),
                produto("Monitor 27 QHD", "Resolução 2560 x 1440, 144 Hz",
                        "1599.00", null, 3, monitores),
                produto("Headset com Microfone", "Som estéreo e cancelamento de ruído",
                        "189.90", null, 12, audio),
                produto("Caixa de Som Bluetooth", "Resistente à água, 10 h de bateria",
                        "149.90", "119.90", 20, audio),
                produto("Cadeira Ergonômica", "Apoio lombar e braços reguláveis",
                        "1299.00", null, 4, cadeiras),
                produto("Apoio para os Pés", "Altura e inclinação ajustáveis",
                        "89.90", null, 10, cadeiras)));
    }

    private Categoria categoria(String nome, String descricao) {
        return categorias.save(new Categoria(nome, descricao));
    }

    private static Produto produto(String nome, String descricao, String preco,
                                   String promocional, int estoque, Categoria categoria) {
        return new Produto(nome, descricao, new BigDecimal(preco),
                promocional == null ? null : new BigDecimal(promocional), estoque, categoria);
    }
}
