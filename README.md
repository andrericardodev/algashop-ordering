# AlgaShop Ordering

Microsserviço de pedidos do AlgaShop: clientes, carrinho de compras e pedidos.

Por enquanto o projeto tem só o **modelo de domínio** (entidades, value objects,
fábricas e exceções), coberto por testes unitários. Ainda não tem API REST nem
persistência.

## Stack

- Java 21
- Spring Boot 4 (Web MVC)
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

## Comandos

```bash
./gradlew test        # testes + relatório de cobertura em build/reports/jacoco
./gradlew bootRun     # sobe a aplicação
./gradlew sonar       # análise no SonarQube (precisa de um servidor configurado)
```
