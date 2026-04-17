# API with Quarkus

API REST desenvolvida com Quarkus para gerenciar o recurso **Jogos**. O projeto foi estruturado para atender aos principais requisitos de uma API acadêmica/avaliativa:

- CRUD completo com `GET`, `POST`, `PUT` e `DELETE`
- Validação de entrada com Bean Validation
- Tratamento centralizado de erros com handlers dedicados
- Listagem paginada
- Persistência em banco H2
- Cache de leitura com invalidação nas operações de escrita
- Endpoint de importação a partir de arquivo JSON local

## Visão geral

O domínio escolhido foi **Jogo**, com os campos:

- `id`
- `titulo`
- `genero`
- `preco`

O recurso principal está exposto em `/jogos` e segue uma estrutura simples, com separação entre:

- **Resource**: camada HTTP / endpoints
- **Service**: regras de negócio
- **Repository**: acesso ao banco via Panache
- **DTOs**: contratos de entrada e saída
- **Exception Handlers**: padronização de respostas de erro

## Stack técnica

- Java 21
- Quarkus 3.33.1
- REST com Quarkus REST
- Jackson para serialização JSON
- Hibernate ORM with Panache
- Bean Validation
- Cache do Quarkus
- Banco H2 em arquivo local

## Estrutura do projeto

```text
src/main/java
├── tech/ada/resource        # Endpoints REST
├── tech/ada/service         # Regras de negócio
├── tech/ada/repository      # Acesso ao banco
├── tech/ada/model           # Entidade JPA
├── tech/ada/dto             # DTOs de request/response
└── tech/ada/exception       # Tratamento de exceções

src/main/resources
├── application.properties   # Configuração da aplicação
├── import.sql               # Script de carga inicial
└── jogos.json               # Dados usados na importação

src/test/java
└── tech/ada                 # Testes de integração da API
```

## Como executar

### Pré-requisitos
1. Rode `.\mvnw.cmd quarkus:dev`
- Maven wrapper disponível no projeto

### Modo desenvolvimento

No Windows:

```powershell
.\mvnw.cmd quarkus:dev
```

No Linux/macOS:

```bash
./mvnw quarkus:dev
```

A aplicação sobe em:

- `http://localhost:8080`

O Dev UI do Quarkus fica disponível em:

- `http://localhost:8080/q/dev/`

### Build da aplicação

```powershell
.\mvnw.cmd package
```

Isso gera o artefato executável em `target/quarkus-app/`.

Para executar o JAR empacotado:

```powershell
java -jar target/quarkus-app/quarkus-run.jar
```

### Testes

```powershell
.\mvnw.cmd test
```

## Banco de dados

O projeto usa **H2 em modo arquivo**:

- URL: `jdbc:h2:file:./data/jogos`
- Usuário: `sa`
- Senha: `sa`

Configuração principal em [src/main/resources/application.properties](src/main/resources/application.properties).

### Observação importante sobre persistência

Embora o H2 esteja configurado em arquivo, o Hibernate está com `drop-and-create`:

```properties
quarkus.hibernate-orm.database.generation=drop-and-create
```

Isso significa que a estrutura do banco é recriada quando a aplicação inicia. Na prática:

- o arquivo físico do banco existe em disco
- a estrutura é recriada a cada startup
- os dados podem ser repovoados pelo endpoint de importação

## Modelo de domínio

### Entidade `Jogo`

Campos persistidos:

- `id` - chave primária gerada automaticamente
- `titulo` - obrigatório
- `genero` - obrigatório
- `preco` - obrigatório

### DTO de entrada

O request body para criação e atualização usa `JogoDTO`:

- `titulo` com `@NotBlank`
- `genero` com `@NotBlank`
- `preco` com `@NotNull` e `@Positive`

### DTO de saída

As respostas individuais usam `JogoResponseDTO`.

A listagem paginada usa `JogoPageResponseDTO`, com o formato:

```json
{
	"totalPaginas": 20,
	"totalElementos": 194,
	"quantidadeItensPorPagina": 10,
	"pagina": 0,
	"produtos": [
		{
			"id": 1,
			"titulo": "Stardew Valley",
			"genero": "RPG",
			"preco": 59.9
		}
	]
}
```

## Endpoints da API

Base URL:

- `http://localhost:8080/jogos`

### Listar jogos com paginação

`GET /jogos?page=0&size=10`

Parâmetros:

- `page`: índice da página, começando em `0`
- `size`: quantidade de itens por página, maior que `0`

Exemplo:

```http
GET /jogos?page=0&size=10
```

Resposta:

```json
{
	"totalPaginas": 2,
	"totalElementos": 15,
	"quantidadeItensPorPagina": 10,
	"pagina": 0,
	"produtos": [
		{
			"id": 1,
			"titulo": "Stardew Valley",
			"genero": "RPG",
			"preco": 59.9
		}
	]
}
```

### Buscar jogo por id

`GET /jogos/{id}`

Exemplo:

```http
GET /jogos/1
```

Resposta:

```json
{
	"id": 1,
	"titulo": "Stardew Valley",
	"genero": "RPG",
	"preco": 59.9
}
```

### Buscar por título

`GET /jogos/titulo?titulo=stardew&page=0&size=10`

Esse endpoint faz busca textual parcial e não diferencia maiúsculas/minúsculas.

Exemplo:

```http
GET /jogos/titulo?titulo=stardew&page=0&size=10
```

### Criar jogo

`POST /jogos`

Body:

```json
{
	"titulo": "Stardew Valley",
	"genero": "RPG",
	"preco": 59.9
}
```

Resposta de sucesso:

- Status: `201 Created`
- Corpo com o objeto criado

### Atualizar jogo

`PUT /jogos/{id}`

Body:

```json
{
	"titulo": "Stardew Valley Deluxe",
	"genero": "RPG",
	"preco": 79.9
}
```

Resposta de sucesso:

- Status: `200 OK`
- Corpo com o objeto atualizado

### Remover jogo

`DELETE /jogos/{id}`

Resposta de sucesso:

- Status: `204 No Content`

### Importar jogos do JSON local

`POST /jogos/importar`

Esse endpoint lê o arquivo `src/main/resources/jogos.json` e persiste os registros no banco.

Exemplo de uso:

```http
POST /jogos/importar
```

Resposta:

```text
Importação concluída com sucesso. Jogos importados: 10
```

## Validação de requests

O projeto usa Bean Validation para validar os dados recebidos pela API.

### Regras aplicadas em `JogoDTO`

- `titulo` não pode ser vazio
- `genero` não pode ser vazio
- `preco` é obrigatório e deve ser maior que zero

### Validação de query params

Os parâmetros de paginação também são validados:

- `page` deve ser maior ou igual a `0`
- `size` deve ser maior que `0`

### Exemplo de erro de validação

```json
{
	"erros": [
		"must not be blank",
		"must be greater than 0"
	]
}
```

## Tratamento de erros

O projeto possui handlers específicos para padronizar as respostas.

### `404 Not Found`

Quando um jogo não existe, a API responde com:

```json
{
	"erro": "Jogo não encontrado"
}
```

### `400 Bad Request`

Quando uma validação falha, a API responde com:

```json
{
	"erros": [
		"must not be blank",
		"must be greater than 0"
	]
}
```

### `500 Internal Server Error`

Erros inesperados caem no handler genérico:

```json
{
	"erro": "Erro interno inesperado"
}
```

## Cache

O endpoint de listagem `GET /jogos` usa cache com `@CacheResult`.

As operações que alteram o estado da aplicação invalidam o cache com `@CacheInvalidateAll`:

- criação
- atualização
- exclusão
- importação

### Motivação técnica

Isso evita recomputar a mesma listagem em requisições repetidas, mas garante que qualquer alteração reflita no próximo acesso.

## Persistência

O acesso ao banco é feito com **Panache Repository**.

### Repository

`JogoRepository` encapsula:

- leitura geral com paginação
- busca por título usando `LIKE` com `LOWER`

### Serviço

`JogoService` concentra a lógica de negócio:

- mapeia DTOs para entidade
- trata recurso inexistente
- aplica cache nas leituras
- invalida cache nas escritas
- executa importação local

## Testes

O projeto possui testes de integração para a API de jogos.

Coberturas principais:

- criação de jogo
- listagem paginada
- busca por id
- atualização
- remoção
- validação de payload
- validação de query param

### Observação sobre o teste de integração antigo

O teste `GreetingResourceIT` foi desativado porque depende do artefato empacotado do Quarkus e não faz parte da validação principal deste projeto.

## Exemplos práticos de uso

### 1. Importar dados iniciais

```http
POST /jogos/importar
```

### 2. Listar os jogos importados

```http
GET /jogos?page=0&size=10
```

### 3. Criar manualmente um jogo

```http
POST /jogos
Content-Type: application/json

{
	"titulo": "Hades",
	"genero": "Roguelike",
	"preco": 89.9
}
```

### 4. Atualizar o jogo criado

```http
PUT /jogos/1
Content-Type: application/json

{
	"titulo": "Hades II",
	"genero": "Roguelike",
	"preco": 99.9
}
```

### 5. Remover o jogo

```http
DELETE /jogos/1
```

## Decisões técnicas do projeto

### Por que Jogos?

O domínio de jogos já estava parcialmente estruturado, o que permitiu focar no que o enunciado pede sem reinventar a aplicação.

### Por que H2 em arquivo?

Facilita a avaliação local e simplifica a inicialização do ambiente sem depender de infraestrutura externa.

### Por que cache apenas na listagem?

A listagem tende a ser o ponto mais acessado e o mais caro em comparação às operações de escrita.

### Por que handlers separados?

Separar `404`, `400` e erro genérico deixa a API mais previsível e facilita a correção pelo consumidor da API.

## Possíveis extensões futuras

- Integração com API pública para importação de jogos/produtos
- Paginação com filtros adicionais
- Ordenação por campo
- Migração para banco externo como PostgreSQL
- Documentação OpenAPI/Swagger

## Resumo rápido

Se você quiser testar a aplicação rapidamente:

1. Rode `.\mvnw.cmd quarkus:dev`
2. Chame `POST /jogos/importar`
3. Liste com `GET /jogos?page=0&size=10`
4. Teste criação, atualização e exclusão de registros

