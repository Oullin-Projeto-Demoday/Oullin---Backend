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

## Plano de trabalho

As 15 tarefas foram publicadas no GitHub e estão abertas, sem responsáveis atribuídos. Todas devem iniciar no Backlog; suas dependências estão registradas nas próprias Issues.

| Tarefa | Resumo | Dependências |
|---|---|---|
| [#1](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/1) | Analisar a estrutura atual do backend | — |
| [#2](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/2) | Documentar a arquitetura do backend | #1 |
| [#3](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/3) | Preparar a estrutura de pacotes | #1, #2 |
| [#4](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/4) | Definir modelo de dados do usuário | #1 |
| [#5](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/5) | Criar entidade de usuário | #3, #4 |
| [#6](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/6) | Criar repositório de usuários | #5 |
| [#7](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/7) | Criar DTO de cadastro | #3, #4 |
| [#8](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/8) | Implementar validação dos dados | #7 |
| [#9](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/9) | Implementar proteção de senha | #3 |
| [#10](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/10) | Implementar serviço de cadastro | #5, #6, #8, #9 |
| [#11](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/11) | Criar endpoint de cadastro | #7, #10 |
| [#12](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/12) | Implementar tratamento de erros do cadastro | #8, #10, #11 |
| [#13](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/13) | Criar testes unitários do cadastro | #10, #12 |
| [#14](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/14) | Criar testes de integração do cadastro | #6, #11, #12 |
| [#15](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues/15) | Documentar e validar o fluxo completo | #13, #14 |

As dependências são técnicas; decisões pendentes sobre campos do formulário, política de senha, banco de dados e versões precisam ser resolvidas antes das tarefas afetadas. As Issues estão no Backlog e não foram atribuídas.

## Fluxo de trabalho recomendado

Usar um quadro com as colunas **Backlog**, **Em andamento**, **Em revisão** e **Concluído**. Cada desenvolvedor deve trabalhar em uma Issue por vez, em branch própria, e abrir Pull Request para revisão. Não atribuir responsáveis até autorização da equipe.
