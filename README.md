# OULLIN Backend

Repositório destinado ao backend da plataforma OULLIN, um serviço de delivery voltado a pessoas com restrições e necessidades alimentares. O escopo inicial de desenvolvimento é o cadastro de usuários com e-mail e senha; login e outras categorias de usuário estão fora desta etapa.

## Situação atual

O repositório não contém código-fonte, configuração de build, dependências ou aplicação Spring Boot. Portanto, ainda não há comando para executar o backend. A criação do projeto Spring Boot e a organização dos pacotes devem respeitar as decisões que a equipe confirmar nas Issues de preparação.

Tecnologias previstas conforme o escopo informado: Java e Spring Boot. Versões, banco de dados, ferramenta de build e demais dependências estão pendentes de decisão; não foram adicionados arquivos de aplicação ou dependências nesta etapa.

## Documentação

- [Arquitetura](docs/architecture/architecture.md)
- [Cadastro de usuários](docs/users/registration.md)
- [Contrato proposto do endpoint](docs/api/registration-endpoint.md)
- [Modelo de usuário proposto](docs/database/user-model.md)

## Estrutura recomendada

```text
docs/
├── architecture/architecture.md
├── api/registration-endpoint.md
├── database/user-model.md
└── users/registration.md
src/
├── main/java/com/oullin/...
├── main/resources/
└── test/java/com/oullin/...
```

O diretório `src/` é uma estrutura recomendada para quando o projeto Spring Boot for criado; não foi gerado nesta preparação para evitar introduzir uma aplicação ou pacotes sem configuração aprovada.

