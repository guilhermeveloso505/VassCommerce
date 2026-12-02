# VassCommerce API

API REST de **categorias** e **produtos** usada no exercício guiado de front-end
(Laboratório de Programação FullStack — Univassouras).

- Spring Boot 4.1 · Java 17+ · banco H2 **em memória**
- Cada vez que a API sobe, o banco volta aos dados de exemplo (5 categorias, 10 produtos).
- Documentação interativa (Swagger): <http://localhost:8080/swagger-ui.html>

## Como rodar

Precisa apenas do **JDK 17 ou mais novo** (`java -version`).

**Opção A — JAR pronto (recomendado)**

```bash
java -jar vasscommerce-api.jar
```

**Opção B — pelo código-fonte** (não precisa instalar o Maven)

```bash
./mvnw spring-boot:run        # Linux/macOS/Git Bash
mvnw.cmd spring-boot:run      # Windows (cmd/PowerShell)
```

A API sobe em `http://localhost:8080`. Para parar: `Ctrl + C` no terminal.

Para gerar o JAR: `./mvnw package` → `target/vasscommerce-api.jar`.

## Endpoints

| Método | URI | Sucesso | Erros |
|---|---|---|---|
| GET | `/api/categorias` | 200 | |
| GET | `/api/categorias/{id}` | 200 | 404 |
| POST | `/api/categorias` | 201 + `Location` | 400, 409 |
| PUT | `/api/categorias/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/categorias/{id}` | 204 | 404, 409 |
| GET | `/api/produtos?categoriaId=&nome=` | 200 | |
| GET | `/api/produtos/{id}` | 200 | 404 |
| POST | `/api/produtos` | 201 + `Location` | 400, 422 |
| PUT | `/api/produtos/{id}` | 200 | 400, 404, 422 |
| DELETE | `/api/produtos/{id}` | 204 | 404 |

- **400** — corpo com formato inválido (Bean Validation) ou JSON malformado.
- **404** — o recurso da URI não existe.
- **409** — conflito com o estado atual (nome de categoria repetido; excluir categoria com produtos).
- **422** — regra de negócio (preço promocional ≥ preço; `categoriaId` inexistente).
- **415** — corpo enviado sem `Content-Type: application/json`.

### Produto

Requisição (POST e PUT — o PUT substitui o produto inteiro):

```json
{
  "nome": "Teclado Mecânico ABNT2",
  "descricao": "Switches marrons",
  "preco": 249.90,
  "precoPromocional": 199.90,
  "estoque": 15,
  "categoriaId": 1
}
```

| Campo | Regras |
|---|---|
| `nome` | obrigatório, 2 a 100 caracteres |
| `descricao` | opcional, até 500 caracteres |
| `preco` | obrigatório, maior que zero, até 2 casas decimais |
| `precoPromocional` | opcional (`null`), maior que zero e **menor que `preco`** |
| `estoque` | obrigatório, inteiro ≥ 0 |
| `categoriaId` | obrigatório, precisa existir |

Resposta:

```json
{
  "id": 1,
  "nome": "Teclado Mecânico ABNT2",
  "descricao": "Switches marrons",
  "preco": 249.90,
  "precoPromocional": 199.90,
  "emPromocao": true,
  "estoque": 15,
  "disponivel": true,
  "categoria": { "id": 1, "nome": "Periféricos" }
}
```

### Categoria

Requisição: `{ "nome": "Periféricos", "descricao": "Teclados, mouses e afins" }`
(`nome` obrigatório, 2 a 60 caracteres e único; `descricao` opcional, até 255).

Resposta: `{ "id": 1, "nome": "Periféricos", "descricao": "Teclados, mouses e afins" }`

### Formato de erro

Todo erro tem o mesmo corpo; `fields` só aparece nos erros de validação:

```json
{
  "status": 400,
  "error": "Há campos inválidos.",
  "fields": { "preco": "O preço deve ser maior que zero." },
  "path": "/api/produtos",
  "timestamp": "2026-11-12T16:00:00Z"
}
```

## Organização do código

Pacotes por funcionalidade (*feature-first*), o mesmo desenho usado no front-end:

```
br.edu.univassouras.vasscommerce
├── categoria/   Categoria (entidade), repositório, serviço, controller, dto/
├── produto/     Produto (entidade), repositório, serviço, controller, dto/
├── erro/        ApiException e subclasses (404/409/422), ErroResponse, TratadorDeErros
└── config/      CORS para localhost:5173 e carga dos dados iniciais
```

- **Entidades com comportamento**: sem setters públicos; o estado muda por métodos
  como `produto.atualizar(...)`, que também garante a regra do preço promocional.
- **DTOs em `record`**: o controller só recebe `*Request` e só devolve `*Response`;
  a entidade nunca é serializada.
- **Bean Validation** nos DTOs de entrada, com mensagens em português.
- **Erros por polimorfismo**: cada `ApiException` informa o próprio status HTTP, e um
  único `@RestControllerAdvice` monta a resposta.

Testes de integração do contrato: `./mvnw test`.
