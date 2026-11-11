# Arquitetura do backend OULLIN

## Estado do repositório

Na análise inicial, o repositório não contém arquivos versionados, aplicação, configuração Java/Spring Boot ou decisões arquiteturais registradas. Java com Spring Boot é a tecnologia definida para o backend no escopo da atividade, mas versões, banco de dados, ferramenta de build, migrações e estratégia de implantação ainda precisam ser confirmados pela equipe.

Este documento registra uma organização inicial proposta, não uma arquitetura já implementada ou aprovada. Antes de criar o projeto e os pacotes, a equipe deve confirmar as decisões pendentes na Issue 02.

## Organização recomendada

Ao inicializar a aplicação Spring Boot, manter o pacote base `com.oullin` e organizar responsabilidades por camada:

```text
src/main/java/com/oullin/
├── config/       # Configurações transversais da aplicação
├── controller/   # HTTP: recebe requisições e entrega respostas
├── dto/          # Contratos de entrada e saída da API
├── entity/       # Modelo persistido
├── exception/    # Erros de domínio e conversão para respostas HTTP
├── repository/   # Acesso e consultas ao banco de dados
└── service/      # Regras de negócio e coordenação do cadastro
src/main/resources/ # Configuração não secreta e recursos da aplicação
src/test/java/com/oullin/ # Testes unitários e de integração
```

Os pacotes são uma referência compatível com o escopo atual. A estrutura real deve respeitar qualquer decisão aprovada pela equipe. Credenciais e segredos não devem ser versionados.

## Responsabilidades e fluxo

1. O aplicativo React Native envia uma requisição HTTPS ao backend.
2. O controller recebe o contrato de entrada, sem expor a entidade de persistência.
3. DTOs e validações verificam formato e regras aprovadas.
4. O service aplica as regras do cadastro, incluindo a verificação de e-mail duplicado e o hash da senha.
5. O repository persiste o usuário no banco escolhido pela equipe.
6. O controller retorna o status e o corpo definidos no contrato da API. Erros são convertidos em respostas consistentes sem revelar dados sensíveis.

O frontend e o backend comunicam-se por HTTP usando JSON. A URL base, CORS, ambiente de implantação e política de versionamento da API ainda não estão definidos.

## Fora do escopo atual

Login, autenticação por Google ou Facebook, recuperação de senha, cadastro de restaurantes e cadastro de entregadores não fazem parte desta etapa.
