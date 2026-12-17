# Fase 1: o que precisa ser feito (2 a 3 semanas)

Seguindo o plano como está, com `port/in` e `port/out`.

## 0. Setup inicial (1 dia)

- [X] Criar o repositório `order-hub/` com as pastas `services/`, `infra/`, `docs/adr/`
- [X] Gerar o `order-service` (Spring Initializr): Java 21, Spring Boot 3.x, Maven
- [X] Dependências:
    - Web, Validation, Data JPA, Actuator
    - Driver PostgreSQL, Flyway (`flyway-core` e `flyway-database-postgresql`)
    - `springdoc-openapi-starter-webmvc-ui`
    - Testes: `spring-boot-starter-test`, Testcontainers (`junit-jupiter`, `postgresql`), `spring-boot-testcontainers`, ArchUnit
    - Plugin do JaCoCo
- [X] `infra/docker-compose.yml` com Postgres (volume nomeado e healthcheck)
- [X] Criar a estrutura de pacotes completa (a árvore que já temos) vazia
- [ ] README inicial e ADR-001: "Por que Clean Architecture"

## Semana 1: Domínio e casos de uso (sem Spring no domínio)

**Domínio (`domain/`)**
- [X] `Money` (BigDecimal + moeda, imutável, com soma e multiplicação)
- [X] `OrderStatus`: `PENDING`, `CONFIRMED`, `CANCELLED`
- [X] `OrderItem` (produto, quantidade > 0, preço unitário >= 0)
- [ ] `Order`: pelo menos 1 item, total calculado pelo próprio domínio, métodos `confirm()` e `cancel()` com a máquina de estados (`PENDING → CONFIRMED | CANCELLED`)
- [ ] Exceções: `InvalidOrderStateException`, `OrderNotFoundException`

**Aplicação (`application/`)**
- [ ] `port/out/OrderRepository` (interface: `save`, `findById`, busca paginada com filtros)
- [ ] `port/in/`: `CreateOrderUseCase`, `GetOrderUseCase`, `ListOrdersUseCase`, `CancelOrderUseCase`
- [ ] `service/`: as quatro implementações, com `@Transactional` aqui e não no controller

**Testes**
- [ ] Unitários do domínio (criação, total, transições válidas e inválidas)
- [ ] Unitários dos services com Mockito no `OrderRepository`
- [ ] **ArchUnit:** teste que falha se `domain` depender de `application`, `adapter` ou Spring, e se `application` depender de `adapter`

## Semana 2: Persistência e REST

**Banco**
- [ ] Flyway `V1__create_orders.sql`: tabelas `orders` e `order_items`, com a coluna `idempotency_key` (unique) e `version`
- [ ] Índices em `customer_id`, `status`, `created_at` (justifique cada um no ADR)
- [ ] `OrderJpaEntity` e `OrderItemJpaEntity` separadas do domínio, com `@Version` em `orders`
- [ ] `OrderPersistenceMapper` e `OrderPersistenceAdapter` (implementa `OrderRepository`)
- [ ] ADR-002: entidades JPA separadas do domínio (custo extra versus isolamento)

**Exercício do N+1**
- [ ] Ativar `hibernate.generate_statistics` e o log de SQL
- [ ] Reproduzir o N+1 na listagem de pedidos com itens
- [ ] Corrigir com `@EntityGraph`/`join fetch`
- [ ] Tratar o problema de `join fetch` + paginação (`@BatchSize` ou consulta em duas etapas)
- [ ] Registrar no README a contagem de queries antes e depois

**API (`adapter/in/web`)**
- [ ] `POST /api/v1/orders`, com header `Idempotency-Key` (mesma chave devolve o mesmo pedido, 200 em vez de 201)
- [ ] `GET /api/v1/orders/{id}`
- [ ] `GET /api/v1/orders` com `status`, `customerId`, `page`, `size`, `sort`
- [ ] `POST /api/v1/orders/{id}/cancel` (409 se a transição for inválida)
- [ ] DTOs de request e response com Bean Validation, e mapper
- [ ] `GlobalExceptionHandler` com `ProblemDetail` (RFC 7807)
- [ ] springdoc/Swagger UI com exemplos

## Semana 3: Testes de integração e acabamento

- [ ] Testcontainers com Postgres real (não use H2)
- [ ] `@DataJpaTest` para o adapter de persistência
- [ ] `@WebMvcTest` para o controller (status codes e corpo dos erros)
- [ ] `@SpringBootTest` para o fluxo completo: criar, consultar, listar, cancelar
- [ ] Teste de idempotência (duas chamadas com a mesma chave)
- [ ] Teste de concorrência do optimistic locking (dois cancelamentos simultâneos)
- [ ] JaCoCo configurado (meta de ~80% em domínio e aplicação)
- [ ] Actuator (`/actuator/health`) e profiles `dev` e `test`
- [ ] README final: como rodar, endpoints, diagrama de camadas

## Pronto quando

- [ ] `mvn verify` passa do zero, com Docker rodando
- [ ] O Swagger UI exibe e executa todos os endpoints
- [ ] O ArchUnit protege as camadas
- [ ] O N+1 está documentado com o antes e o depois
- [ ] Existem pelo menos 2 ADRs e um README que outra pessoa conseguiria seguir

## Ordem sugerida de trabalho

Domínio → testes do domínio → ArchUnit → casos de uso → migration e persistência → controller → N+1 → testes de integração → README. Assim cada etapa é testável antes de a próxima começar.

Quer que eu gere o código inicial da Semana 1 (`pom.xml`, `Money`, `Order` e os testes)?