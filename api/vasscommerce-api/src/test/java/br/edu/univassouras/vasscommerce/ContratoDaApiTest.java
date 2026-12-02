package br.edu.univassouras.vasscommerce;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Garante o contrato descrito no guia do aluno: rotas, códigos de status
 * e formato do corpo de erro. Cada teste roda numa transação desfeita ao
 * final, então todos partem dos mesmos dados iniciais.
 */
@SpringBootTest
@Transactional
class ContratoDaApiTest {

    private static final String PRODUTO_VALIDO = """
            { "nome": "Hub USB-C", "descricao": "7 portas", "preco": 159.90,
              "precoPromocional": null, "estoque": 7, "categoriaId": %d }
            """;

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    private long idDaCategoria(String nome) throws Exception {
        String json = mvc.perform(get("/api/categorias")).andReturn().getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        var lista = com.jayway.jsonpath.JsonPath.<java.util.List<Number>>read(
                json, "$[?(@.nome == '" + nome + "')].id");
        return lista.get(0).longValue();
    }

    @Test
    void listaCategoriasEmOrdemAlfabetica() throws Exception {
        mvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].nome").value("Acessórios"))
                .andExpect(jsonPath("$[1].nome").value("Áudio"));
    }

    @Test
    void filtraProdutosPorCategoriaEPorNome() throws Exception {
        long monitores = idDaCategoria("Monitores");
        mvc.perform(get("/api/produtos").param("categoriaId", String.valueOf(monitores)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/produtos").param("nome", "TECLADO"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].emPromocao").value(true))
                .andExpect(jsonPath("$[0].categoria.nome").value("Periféricos"));
        mvc.perform(get("/api/produtos"))
                .andExpect(jsonPath("$", hasSize(10)));
    }

    @Test
    void produtoInexistenteDevolve404ComCorpoPadrao() throws Exception {
        mvc.perform(get("/api/produtos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Produto 9999 não encontrado(a)."))
                .andExpect(jsonPath("$.path").value("/api/produtos/9999"))
                .andExpect(jsonPath("$.fields").doesNotExist());
    }

    @Test
    void criaProdutoCom201ELocation() throws Exception {
        long categoria = idDaCategoria("Periféricos");
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUTO_VALIDO.formatted(categoria)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/produtos/\\d+$")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Hub USB-C"))
                .andExpect(jsonPath("$.disponivel").value(true))
                .andExpect(jsonPath("$.emPromocao").value(false));
    }

    @Test
    void camposInvalidosDevolvem400ComMensagemPorCampo() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": " ", "preco": -5, "estoque": -1 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Há campos inválidos."))
                .andExpect(jsonPath("$.fields.nome").value("O nome é obrigatório."))
                .andExpect(jsonPath("$.fields.preco").value("O preço deve ser maior que zero."))
                .andExpect(jsonPath("$.fields.estoque").value("O estoque não pode ser negativo."))
                .andExpect(jsonPath("$.fields.categoriaId").value("A categoria é obrigatória."));
    }

    @Test
    void promocaoMaiorQueOPrecoDevolve422() throws Exception {
        long categoria = idDaCategoria("Áudio");
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": "Fone", "preco": 50, "precoPromocional": 60,
                                  "estoque": 1, "categoriaId": %d }
                                """.formatted(categoria)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.error")
                        .value("O preço promocional deve ser menor que o preço normal."));
    }

    @Test
    void categoriaInexistenteNoCorpoDevolve422() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUTO_VALIDO.formatted(999)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.error").value("A categoria 999 não existe."));
    }

    @Test
    void atualizaComPutEExcluiComDelete() throws Exception {
        long categoria = idDaCategoria("Cadeiras");
        mvc.perform(put("/api/produtos/1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": "Teclado Editado", "preco": 300, "estoque": 0,
                                  "categoriaId": %d }
                                """.formatted(categoria)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Teclado Editado"))
                .andExpect(jsonPath("$.disponivel").value(false))
                .andExpect(jsonPath("$.precoPromocional").doesNotExist())
                .andExpect(jsonPath("$.categoria.nome").value("Cadeiras"));

        mvc.perform(delete("/api/produtos/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/produtos/1")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/produtos/1")).andExpect(status().isNotFound());
    }

    @Test
    void conflitosDeCategoriaDevolvem409() throws Exception {
        mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nome\": \"monitores\" }"))
                .andExpect(status().isConflict());
        long monitores = idDaCategoria("Monitores");
        mvc.perform(delete("/api/categorias/" + monitores))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(
                        "A categoria \"Monitores\" possui produtos e não pode ser excluída."));
        long acessorios = idDaCategoria("Acessórios");
        mvc.perform(delete("/api/categorias/" + acessorios)).andExpect(status().isNoContent());
    }

    @Test
    void errosDoProtocoloUsamOMesmoFormato() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value(
                        "Envie o corpo como JSON (Content-Type: application/json)."));
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nome\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/produtos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
