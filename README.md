# AlgaShop Ordering

Microsserviço de pedidos do AlgaShop: clientes, carrinho de compras e pedidos.

Por enquanto o projeto tem o **modelo de domínio** (entidades, value objects,
fábricas e exceções), coberto por testes unitários, e a configuração inicial de
persistência com Spring Data JPA e H2. Ainda não tem API REST.

## Stack

- Java 21
- Spring Boot 4 (Web MVC, Data JPA)
- H2 Database
- Gradle
- Lombok
- JUnit 5, AssertJ e JaCoCo
- SonarQube

## Domínio

Pacote base: `com.algashop.ordering.domain.model`

| Pacote        | Conteúdo                                                                        |
|---------------|---------------------------------------------------------------------------------|
| `entity`      | `Customer`, `Order`, `OrderItem`, `ShoppingCart`, `ShoppingCartItem`, `OrderStatus`, `PaymentMethod` |
| `valueobject` | `Money`, `Quantity`, `Address`, `Email`, `Document`, `Product` etc. e os ids (`valueobject.id`) |
| `factory`     | `OrderFactory`                                                                  |
| `exception`   | `DomainException` e as exceções de regra de negócio                             |
| `utility`     | Geração de ids e validações de campos                                           |

Ciclo de vida do pedido (`OrderStatus`):

```
DRAFT → PLACED → PAID → READY
  └────────┴───────┴───────┴──→ CANCELED
```

## Banco de dados

Em desenvolvimento a aplicação usa o H2 em modo arquivo, gravado em `~/ordering.mv.db`
(os dados sobrevivem entre execuções). O schema é criado/atualizado pelo Hibernate
(`ddl-auto: update`). A configuração fica em `src/main/resources/application.yml`.

Com a aplicação rodando, o console do H2 fica em http://localhost:8080/h2-console:

| Campo    | Valor                                                                              |
|----------|------------------------------------------------------------------------------------|
| JDBC URL | `jdbc:h2:file:~/ordering;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE` |
| Usuário  | `sa`                                                                               |
| Senha    | `123`                                                                              |

Para começar com o banco vazio, pare a aplicação e apague `~/ordering.mv.db`.

## Comandos

```bash
./gradlew check            # todos os testes (unitários e de integração)
./gradlew test             # só testes unitários + relatório de cobertura em build/reports/jacoco
./gradlew integrationTest  # só testes de integração (classes *IT)
./gradlew bootRun          # sobe a aplicação
./gradlew sonar            # análise no SonarQube (precisa de um servidor configurado)
```
