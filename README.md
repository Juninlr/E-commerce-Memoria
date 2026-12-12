# ecommerce

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/academia-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly JAX-RS)
- SmallRye OpenAPI ([guide](https://quarkus.io/guides/openapi-swaggerui)): Generate OpenAPI schemas and serve Swagger UI for REST API documentation
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)


[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)

## E-commerce de Memórias: funcionalidades do trabalho final

### Banco de dados

É preciso um PostgreSQL rodando em `localhost:5432` com:

| Banco | Usuário | Senha |
| --- | --- | --- |
| `memorias1db` | `memorias1` | `123456` |

Para criá-los, execute como administrador do PostgreSQL (`psql -U postgres`):

```sql
CREATE USER memorias1 WITH PASSWORD '123456';
CREATE DATABASE memorias1db OWNER memorias1;
```

Depois, inicie com `./mvnw quarkus:dev` (no PowerShell, `.\mvnw quarkus:dev`). No modo dev, as
tabelas são **apagadas e recriadas** a cada inicialização, e o `import.sql` carrega os dados de exemplo.

### Funcionalidades

Usuários de exemplo (criados pelo `import.sql`): `admin` / `admin123` (ADM) e `cliente` / `cliente123` (CLIENTE).
Envie o token no cabeçalho `Authorization: Bearer <token>`. A Swagger UI fica em `/q/swagger-ui`.

| Funcionalidade | Endpoint | Acesso |
| --- | --- | --- |
| 5 CRUDs | `/categorias`, `/estoques`, `/fabricantes`, `/fornecedores`, `/memorias` | ADM |
| Login de administrador e cliente | `POST /auth/login` | público |
| Busca de produtos (`ProdutoResumoDTO`) | `GET /produtos?termo=&categoriaId=&precoMin=&precoMax=&pagina=0&tamanho=12` | público |
| Produto por ID (`ProdutoDetalheDTO`) | `GET /produtos/{id}` | público |
| Cadastro simples / completo | `POST /cadastro/simples`, `POST /cadastro/completo` | público |
| Dados do usuário / edição | `GET /conta`, `PUT /conta` | JWT |
| Alteração de senha | `PATCH /conta/senha` | JWT |
| Endereços do cliente | `GET/POST /conta/enderecos`, `GET/PUT/DELETE /conta/enderecos/{id}` | JWT |
| Lista de desejos | `GET /conta/lista-desejos`, `PUT/DELETE /conta/lista-desejos/{produtoId}` | JWT |
| Compra | `POST /pedidos` | JWT |
| Histórico de compras | `GET /pedidos`, `GET /pedidos/{id}` | JWT |
| Esqueci minha senha | `POST /auth/esqueci-senha`, `POST /auth/redefinir-senha` | público |

Nos endpoints JWT o usuário é identificado pelo token (claim `sub`), nunca por um id enviado
na requisição. Endereço ou pedido de outro usuário responde 404.

Exemplo de compra:

```json
{ "enderecoId": 1, "formaPagamento": "PIX", "itens": [ { "produtoId": 1, "quantidade": 2 } ] }
```

Preço, total, status e comprador são definidos pelo servidor. O pedido guarda uma cópia do
endereço e do preço do momento da compra, e a compra dá baixa no estoque.

**Recuperação de senha:** o e-mail recebe um token de uso único válido por 30 minutos. No banco
fica só o hash SHA-256 do token. A resposta é a mesma exista ou não o e-mail. Em dev/test o
Quarkus Mailer é simulado e o e-mail aparece no console; em produção, configure `quarkus.mailer.*`.

**JWT:** a chave pública está em `src/main/resources/jwt-public.pem`. A privada (`jwt-private.pem`)
fica na raiz do projeto, fora do pacote. Ela vai para o Git apenas porque este é um projeto
acadêmico; em um sistema real, não deve ser versionada. Em produção, informe `JWT_PRIVATE_KEY_LOCATION`.

**Logs:** cada Resource registra consultas em DEBUG, alterações em INFO e recusas (login inválido,
compra sem estoque, token inválido, dado repetido, exclusão de item vinculado) em WARN. Os logs guardam apenas ids, nunca senha, token,
e-mail ou JWT. O log de parâmetros do SQL foi desligado pelo mesmo motivo.
