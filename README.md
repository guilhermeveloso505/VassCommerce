# VassCommerce

Aplicação desenvolvida em React e Vite para permitir o cadastro e consulta de produtos, realizando o consumo de uma API REST pronta feita com Spring Boot, contendo o catálogo VassCommerce: categorias e produtos.

## Objetivo

O principal objetivo é contruir o camada front-end que irá consumir a API, permitindo ao usuário consultar os produtos disponíveis, cadastrar um novo produto, editá-lo ou excluí-lo.

## Principais Recursos

* Consulta de produtos; 
* Filtragem de produtos por categoria;
* Busca de produtos por nome;
* Cadastro de produtos;
* Edição de produtos existentes;
* Exclusão de produtos.

## Tecnologias Utilizadas

* React 19;
* Vite 8;
* JavaScript (ES Module);
* ESLint.

## Pré-requisitos

Antes de executar o projeto, é necessário instalar:
- Node.js: utilize uma versão compatível com o Vite 8 (Node.js 20.19+ ou 22.12+);
- npm, que é instalado junto com o Node.js;
- A API REST do VassCommerce, caso queira utilizar as funcionalidades que dependem do catálogo de produtos.

Para conferir se Node.js e npm estão instalados, basta executar no terminal:

```bash
node -v
npm - v
```

## Executando o projeto

### 1. Clonar o repositório
- No GutHub:
```bash
git clone URL_DO_REPOSITORIO
```
- Abra a pasta do projeto:
```bash
cd vasscommerce-web
```

### 2. Instale as dependências
- Na raiz do projeto, execute:
```bash
npm install
```
Com esse comando as dependências declaradas no package.json são instaladas e utiliza o package-lock.json para manter as versões registradas.

### 3. Iniciando o servidor de desenvolvimento
- No terminal, execute:
```bash
npm run dev
```
O Vite exibirá no terminal o endereço local para acessar a aplicação. Normalmente, será: http://localhost:5173/

Após isso, abra o endereço informado pelo terminal no navegador. Para encerrar o servidor, pressione Ctrl + C no terminal.

## Gerando versão de produção

```npm run build```

## Versão de produção local
Após gerar a build, execute:
```npm run preview```

Com isso, o terminal informará o endereço local para visualizar a aplicação.

## Verificar o código com ESLint
```npm run lint```

## Integração com a API

Para que as operações que dependem desses dados funcionem, a API precisa estar disponível e o front-end deve estar configurado para utilizar o endereço correto do servidor.

Configuração da API: os arquivos enviados até o momento não mostram a URL base, os endpoints nem a forma como o front-end configura a comunicação com o back-end. Essas informações serão documentadas após a análise dos arquivos de serviços e da documentação da API.

## Autor

Guilherme Veloso Luciano - Engenharia de Software — Universidade de Vassouras