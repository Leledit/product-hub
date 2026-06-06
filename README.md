# ProductHub

## Descrição do projeto

O ProductHub é uma aplicação backend responsável por centralizar integrações de produtos vindas de diferentes fontes e convertê-las para um formato interno padronizado.

O principal objetivo do projeto é demonstrar uma arquitetura extensível para integração de múltiplas fontes de dados, permitindo a inclusão de novos provedores sem alteração do fluxo principal da aplicação.

## Principais funcionalidades

- Cadastro, listagem, atualização e remoção lógica de provedores de integração.
- Criação de jobs de integração com processamento assíncrono.
- Consumo de dados de uma API externa para sincronização de produtos.
- Processamento de arquivos enviados via upload e persistência temporária para leitura posterior.
- Persistência de produtos e providers em MongoDB.
- Consulta de produtos já normalizados a partir de um formato interno único.
- Tratamento centralizado de exceções de domínio e de integração.

## Arquitetura utilizada

O projeto segue uma organização orientada a funcionalidades, com separação por contexto de negócio:

- `product`: responsáveis pelo domínio de produtos.
- `integration/provider`: responsáveis pelo cadastro e gestão dos provedores de integração.
- `integration/job`: responsáveis pela orquestração e processamento assíncrono das integrações.
- `common`: componentes compartilhados, como configuração, utilitários, cliente HTTP, DTOs e tratamento de erros.

Além da separação por funcionalidades, a aplicação adota uma estrutura em camadas, com divisão clara entre controller, service, repository, model, DTO e mapper.

## Tecnologias utilizadas

- Java
- Spring Boot
- Spring Web MVC
- Spring WebFlux
- Spring Data MongoDB
- RabbitMQ
- OpenAPI / Swagger
- ModelMapper
- Apache POI / Excel Streaming Reader
- Lombok

## Estrutura de pastas resumida

```text
src/main/java/com/leandro/producthub/
├── Application.java
├── common/
│   ├── config/
│   ├── dto/
│   ├── exception/
│   ├── security/
│   ├── util/
│   └── web/
├── integration/
│   ├── job/
│   └── provider/
└── product/
    ├── controller/
    ├── dto/
    ├── maper/
    ├── model/
    ├── repository/
    └── service/
```

## Fluxo de funcionamento da aplicação

1. O consumidor cadastra um provider de integração informando seu tipo, como API ou planilha.
2. Um job de integração é criado por meio do endpoint de upload.
3. O job é persistido e publicado em uma fila RabbitMQ.
4. O listener consome a mensagem de forma assíncrona e identifica a estratégia adequada de processamento conforme o tipo do provider.
5. Se o provider for do tipo API, a aplicação consome a fonte externa utilizando um token informado na requisição.
6. Se o provider for do tipo planilha, o arquivo enviado é salvo e lido posteriormente para extração dos registros.
7. Os produtos extraídos são normalizados para o modelo interno e salvos em MongoDB.
8. Ao final do processamento, o job é atualizado com período de execução, quantidade de registros processados e status final.
9. Os produtos normalizados ficam disponíveis para consulta pela API.

Client
↓
Integration Job
↓
RabbitMQ
↓
Consumer
↓
Provider Strategy
↓
Normalization
↓
MongoDB

## Exemplo de Fluxo

1. Criar Provider
2. Criar Job
3. Aguardar processamento
4. Consultar produtos importados

## Padrões de projeto utilizados

### Strategy Pattern

O processamento de integração foi implementado com estratégias distintas para cada tipo de provider. Isso permite manter uma regra específica para cada fonte de dados sem acoplar o fluxo principal a detalhes de implementação.

### Factory / Registry para resolução de estratégias

A aplicação seleciona a implementação correta de processamento com base no `ProviderType`, resolvendo dinamicamente qual estratégia deve ser executada no momento do job. Isso reduz acoplamento e facilita a extensão para novos tipos de integração.

### Service Layer

A lógica de negócio fica concentrada na camada de serviço, mantendo os controllers leves e focados apenas em exposição de endpoints.

### Repository Pattern

O acesso ao MongoDB é abstraído por repositórios, o que simplifica consultas e persistência.

### DTO Pattern

Os DTOs são utilizados para controlar a entrada e saída de dados da API, evitando expor diretamente as entidades internas.

### Mapper Pattern

O mapeamento entre DTOs e modelos foi isolado em classes próprias, facilitando manutenção e deixando a transformação de dados reutilizável.

### Processamento assíncrono com fila

A integração é desacoplada da requisição HTTP por meio de RabbitMQ. Isso melhora a resiliência do fluxo e evita que o usuário aguarde o tempo total de processamento.

### Soft delete

Produtos e providers são removidos logicamente por meio de `deletedAt`, preservando histórico e evitando perda física de dados.

## Como executar o projeto localmente

### Pré-requisitos

- Java instalado e configurado no ambiente.
- MongoDB disponível localmente.
- RabbitMQ disponível localmente.

### Execução

1. Ajuste as configurações do ambiente local, se necessário, em `src/main/resources/config/application-local.yml`.
2. Suba as dependências externas utilizadas pela aplicação.
3. Execute a aplicação com o Maven Wrapper:

```bash
./mvnw spring-boot:run
```

4. Acesse a aplicação em `http://localhost:8080`.
5. Acesse a documentação da API em `http://localhost:8080/swagger-ui.html`.

### Testes

```bash
./mvnw test
```

## Endpoints disponíveis

### Products

- `GET /api/v1/product`
  - Lista os produtos normalizados disponíveis para consulta.

### Providers

- `POST /api/v1/provider`
  - Cria um novo provider de integração.
- `GET /api/v1/provider`
  - Lista os providers cadastrados.
- `PATCH /api/v1/provider/{id}`
  - Atualiza um provider existente.
- `DELETE /api/v1/provider/{id}`
  - Realiza a exclusão lógica de um provider.

### Jobs

- `POST /api/v1/job`
  - Cria um job de integração via `multipart/form-data`.
  - Envia o processamento para a fila e inicia a execução assíncrona.

### Documentação da API

- `GET /v3/api-docs`
- `GET /swagger-ui.html`

## Considerações finais

O ProductHub foi desenvolvido para demonstrar uma solução backend modular, focada em integração de dados, processamento assíncrono e normalização de informações.

A separação por funcionalidades, o uso de filas para desacoplamento e a aplicação de padrões de projeto tornam a base preparada para evolução e manutenção com baixo impacto entre os módulos.

## Desafios Técnicos

- Suporte a múltiplas fontes de integração.
- Processamento assíncrono utilizando RabbitMQ.
- Normalização de dados heterogêneos para um modelo único.
- Tratamento de uploads de arquivos para processamento posterior.
- Desacoplamento da lógica de integração através de Strategy Pattern.