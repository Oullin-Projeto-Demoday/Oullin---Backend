# Issues — cadastro de usuários

As 15 Issues abaixo foram publicadas em [Oullin---Backend no GitHub](https://github.com/Oullin-Projeto-Demoday/Oullin---Backend/issues), numeradas de #1 a #15. Todas estão abertas, com os labels indicados, sem responsáveis e destinadas ao status **Backlog**. Os números nas dependências correspondem às Issues publicadas.

## Issue 01 — Analisar a estrutura atual do backend

**Objetivo:** registrar o estado real do backend e as decisões que ainda faltam para iniciar o cadastro.

**Descrição:** o backend está em um repositório separado do frontend. Confirmar arquivos, tecnologias e configurações antes de definir a inicialização do projeto.

**Atividades:**
- Verificar os arquivos versionados, histórico e configurações existentes.
- Identificar linguagem, framework, build, banco e testes já configurados, se houver.
- Registrar ausências, restrições e decisões pendentes em documentação do repositório.

**Critérios de aceitação:**
- O inventário corresponde aos arquivos e configurações existentes.
- A documentação diferencia fatos verificados de decisões pendentes.
- Nenhum código do frontend ou funcionalidade de cadastro é alterado.

**Dependências:** nenhuma.

**Labels:** `backend`, `documentation`.

## Issue 02 — Documentar a arquitetura do backend

**Objetivo:** documentar a arquitetura aprovada para o backend e a comunicação com o aplicativo.

**Descrição:** definir ou registrar as responsabilidades das camadas e a organização inicial do projeto, sem antecipar decisões não aprovadas.

**Atividades:**
- Confirmar com a equipe as decisões arquiteturais, versões e componentes.
- Documentar responsabilidades de controller, DTO, service, repository, entity e configuração, conforme aprovado.
- Documentar a comunicação HTTP/JSON entre React Native e backend e registrar pendências.

**Critérios de aceitação:**
- `docs/architecture/architecture.md` descreve arquitetura, responsabilidades e comunicação.
- Decisões ainda abertas estão explicitamente identificadas como pendentes.
- Nenhuma decisão arquitetural é apresentada como aprovada sem confirmação da equipe.

**Dependências:** Issue 01.

**Labels:** `backend`, `java`, `spring-boot`, `documentation`.

## Issue 03 — Preparar a estrutura de pacotes

**Objetivo:** preparar a estrutura Java aprovada para o backend, sem implementar funcionalidades.

**Descrição:** organizar os pacotes iniciais conforme a arquitetura confirmada e a estrutura que já existir no momento da execução.

**Atividades:**
- Confirmar pacote raiz e estrutura do projeto Spring Boot.
- Separar responsabilidades para controller, service, repository, entity, DTO, exception e config, se aprovadas.
- Manter recursos e testes nos locais convencionais do projeto.

**Critérios de aceitação:**
- A estrutura segue as decisões arquiteturais aprovadas e não duplica pacotes ou configuração.
- O projeto continua compilável, caso já esteja configurado.
- Nenhuma lógica de cadastro é implementada nesta Issue.

**Dependências:** Issues 01 e 02.

**Labels:** `backend`, `java`, `spring-boot`.

## Issue 04 — Definir modelo de dados do usuário

**Objetivo:** validar os campos e restrições necessários para representar um usuário cadastrado.

**Descrição:** somente e-mail e senha estão identificados no escopo. Campos adicionais do formulário devem ser confirmados com a equipe/frontend; não inferir atributos.

**Atividades:**
- Confirmar o contrato do formulário com a equipe responsável pelo frontend.
- Definir tipos, identificador, unicidade, tamanhos e normalização após a escolha do banco.
- Definir a representação persistida da senha e documentar relacionamentos necessários, se houver.
- Atualizar `docs/database/user-model.md` com decisões aprovadas e pendências.

**Critérios de aceitação:**
- Cada campo tem tipo e restrições definidos ou pendência explícita.
- A senha é representada somente por hash seguro.
- Campos não confirmados não são inventados nem implementados.
- A documentação do modelo foi atualizada e revisada pela equipe.

**Dependências:** Issue 01; confirmação dos campos do formulário pela equipe.

**Labels:** `backend`, `database`, `registration`, `documentation`.

## Issue 05 — Criar entidade de usuário

**Objetivo:** implementar a entidade de persistência User conforme o modelo aprovado.

**Descrição:** criar a entidade com identificador único e apenas os campos validados pela equipe.

**Atividades:**
- Implementar o mapeamento da entidade para a tecnologia de persistência aprovada.
- Configurar identificador e restrições de persistência aprovadas.
- Garantir que o campo de credencial armazene somente hash, nunca senha em texto puro.

**Critérios de aceitação:**
- A entidade contém apenas campos aprovados no modelo.
- Identificador e restrições correspondem ao documento e à configuração de persistência.
- Testes ou verificação de compilação cobrem o mapeamento, conforme padrão do projeto.
- Nenhuma outra funcionalidade de usuário é adicionada.

**Dependências:** Issues 03 e 04; campos do formulário confirmados.

**Labels:** `backend`, `java`, `spring-boot`, `database`, `registration`.

## Issue 06 — Criar repositório de usuários

**Objetivo:** fornecer acesso à persistência de usuários e consulta por e-mail.

**Descrição:** criar o repositório de acordo com o mecanismo de persistência aprovado, incluindo suporte à verificação de e-mail duplicado.

**Atividades:**
- Criar `UserRepository` usando o padrão adotado no projeto.
- Implementar consulta de usuário pelo e-mail com a normalização decidida.
- Cobrir o comportamento da consulta com testes apropriados.

**Critérios de aceitação:**
- O repositório persiste/carrega a entidade User conforme configuração.
- É possível localizar usuário pelo e-mail de forma consistente com a regra aprovada.
- Testes cobrem consulta com e sem correspondência.

**Dependências:** Issue 05.

**Labels:** `backend`, `java`, `spring-boot`, `database`, `registration`, `testing`.

## Issue 07 — Criar DTO de cadastro

**Objetivo:** definir contratos de entrada e saída do cadastro sem expor a entidade.

**Descrição:** criar DTOs para o endpoint usando apenas campos confirmados no formulário e no modelo.

**Atividades:**
- Definir DTO de requisição com os campos aprovados.
- Definir DTO de resposta que não contenha senha nem hash.
- Documentar os contratos e preparar os pontos para validação de entrada.

**Critérios de aceitação:**
- Controller/cliente não precisam receber ou devolver diretamente a entidade persistida.
- O DTO contém somente campos confirmados.
- A resposta não expõe credenciais nem detalhes internos.
- Testes de serialização, se aplicáveis ao padrão do projeto, verificam o contrato.

**Dependências:** Issues 03 e 04; campos do formulário confirmados.

**Labels:** `backend`, `java`, `spring-boot`, `registration`.

## Issue 08 — Implementar validação dos dados

**Objetivo:** validar os dados de cadastro segundo regras aprovadas e produzir erros compreensíveis.

**Descrição:** aplicar validações no limite da API e/ou serviço conforme padrão do projeto, sem inventar regras de senha.

**Atividades:**
- Validar obrigatoriedade dos campos confirmados.
- Validar formato do e-mail.
- Aplicar critérios de senha definidos pela equipe.
- Mapear violações para erros de validação consistentes, sem incluir a senha na resposta ou logs.

**Critérios de aceitação:**
- Entradas ausentes ou inválidas são rejeitadas conforme o contrato aprovado.
- E-mail inválido e violações da política de senha têm cobertura de teste.
- Mensagens não expõem senha, hash ou detalhes internos.
- A política de senha está documentada e aprovada antes de ser codificada.

**Dependências:** Issue 07; política de senha e campos confirmados pela equipe.

**Labels:** `backend`, `java`, `spring-boot`, `registration`, `validation`, `testing`.

## Issue 09 — Implementar proteção de senha

**Objetivo:** disponibilizar mecanismo seguro para gerar e verificar hashes de senha.

**Descrição:** configurar BCrypt ou alternativa aprovada, usando biblioteca mantida e configuração segura do projeto.

**Atividades:**
- Confirmar algoritmo e parâmetros com a equipe.
- Configurar o mecanismo de hash por dependência/injeção apropriada.
- Garantir que nenhum fluxo persista ou retorne senha em texto puro.
- Testar geração e verificação de hashes sem afirmar igualdade entre hashes independentes.

**Critérios de aceitação:**
- Senha é convertida em hash antes de qualquer persistência.
- Hash pode ser verificado pela API da biblioteca escolhida.
- Testes demonstram que o valor armazenado não é a senha original.
- Senha e hash não são incluídos em logs nem em respostas.

**Dependências:** Issue 03; escolha do algoritmo e parâmetros pela equipe.

**Labels:** `backend`, `java`, `spring-boot`, `registration`, `security`, `testing`.

## Issue 10 — Implementar serviço de cadastro

**Objetivo:** implementar a regra de negócio que registra um novo usuário.

**Descrição:** coordenar validação, detecção de e-mail duplicado, hash de senha e persistência.

**Atividades:**
- Criar `UserService` conforme arquitetura.
- Verificar existência do e-mail usando a regra de normalização aprovada.
- Gerar hash da senha antes de salvar.
- Persistir o usuário e retornar o resultado apropriado ao controller.

**Critérios de aceitação:**
- Cadastro válido persiste usuário com hash e sem senha em texto puro.
- E-mail duplicado é tratado sem persistir um segundo usuário.
- Falhas e validações são propagadas para tratamento padronizado.
- Testes unitários verificam sucesso, duplicidade e interações relevantes.

**Dependências:** Issues 05, 06, 08 e 09.

**Labels:** `backend`, `java`, `spring-boot`, `database`, `registration`, `security`, `testing`.

## Issue 11 — Criar endpoint de cadastro

**Objetivo:** expor o cadastro pelo endpoint HTTP aprovado.

**Descrição:** implementar `POST /auth/register` usando DTOs e serviço, conforme contrato acordado.

**Atividades:**
- Criar `UserController` ou componente equivalente no padrão do projeto.
- Receber o DTO de cadastro e delegar a regra ao service.
- Retornar status e corpo de sucesso definidos no contrato.
- Atualizar `docs/api/registration-endpoint.md` se o contrato aprovado diferir da proposta.

**Critérios de aceitação:**
- Endpoint aceita apenas o contrato aprovado e delega a regra ao serviço.
- Resposta de sucesso não inclui senha, hash ou entidade exposta diretamente.
- Teste de controller/endpoint verifica método, rota e resposta de sucesso.
- A API documentada corresponde à implementação.

**Dependências:** Issues 07 e 10.

**Labels:** `backend`, `java`, `spring-boot`, `registration`, `testing`, `documentation`.

## Issue 12 — Implementar tratamento de erros do cadastro

**Objetivo:** padronizar respostas de erro para falhas esperadas e inesperadas do cadastro.

**Descrição:** mapear validação inválida, e-mail duplicado e erro inesperado sem revelar detalhes internos.

**Atividades:**
- Implementar tratamento centralizado seguindo o padrão do projeto.
- Mapear entrada inválida e e-mail duplicado para os status aprovados.
- Produzir corpo de erro consistente, sem senha/hash.
- Evitar que falhas inesperadas retornem stack trace ou detalhes sensíveis ao cliente.

**Critérios de aceitação:**
- Dados inválidos retornam o status e o formato padronizados.
- E-mail duplicado retorna conflito sem duplicar persistência.
- Erros inesperados retornam mensagem genérica e são registrados com segurança.
- Testes verificam status e corpos de erro; nenhum segredo aparece.

**Dependências:** Issues 08, 10 e 11.

**Labels:** `backend`, `java`, `spring-boot`, `registration`, `validation`, `security`, `testing`.

## Issue 13 — Criar testes unitários do cadastro

**Objetivo:** verificar isoladamente as regras de cadastro e os principais casos de erro.

**Descrição:** cobrir os componentes unitários do serviço, validações e proteção de senha conforme a arquitetura adotada.

**Atividades:**
- Testar cadastro válido e persistência com hash.
- Testar e-mail duplicado e dados inválidos.
- Testar que senha em texto puro não é persistida nem devolvida.
- Testar tratamento das dependências por mocks/fakes conforme padrão do projeto.

**Critérios de aceitação:**
- Casos válidos e negativos relevantes têm testes determinísticos.
- Testes verificam que o valor persistido não é a senha original.
- A suíte unitária passa sem depender de serviços externos.

**Dependências:** Issues 10 e 12.

**Labels:** `backend`, `java`, `registration`, `security`, `testing`.

## Issue 14 — Criar testes de integração do cadastro

**Objetivo:** validar o endpoint, as respostas HTTP e a persistência integrada.

**Descrição:** testar o fluxo por HTTP usando a configuração de teste de persistência aprovada, sem depender de dados de produção.

**Atividades:**
- Testar sucesso do endpoint de cadastro.
- Testar dados inválidos e e-mail duplicado.
- Verificar persistência do usuário e armazenamento somente do hash.
- Verificar status e corpos HTTP definidos no contrato.

**Critérios de aceitação:**
- Os testes cobrem o fluxo HTTP até persistência usando ambiente isolado de teste.
- Respostas para sucesso, validação e conflito correspondem ao contrato.
- Nenhuma credencial real é necessária ou versionada para executar os testes.
- A suíte de integração passa no ambiente de desenvolvimento documentado.

**Dependências:** Issues 06, 11 e 12.

**Labels:** `backend`, `java`, `spring-boot`, `database`, `registration`, `security`, `testing`.

## Issue 15 — Documentar e validar o fluxo completo

**Objetivo:** deixar o fluxo de cadastro documentado e validado de ponta a ponta.

**Descrição:** alinhar documentação e exemplos com a implementação aprovada e registrar os critérios finais de conclusão.

**Atividades:**
- Revisar documentação de arquitetura, cadastro, endpoint e modelo de dados.
- Atualizar exemplos para refletir o contrato real sem credenciais.
- Executar validações e testes do fluxo completo.
- Registrar decisões finais e pendências residuais.

**Critérios de aceitação:**
- Documentos correspondem à implementação e não prometem comportamento inexistente.
- Exemplos usam dados fictícios e não contêm senha real, token ou segredo.
- Testes unitários e de integração do cadastro passam.
- Pendências e limitações conhecidas estão registradas.

**Dependências:** Issues 13 e 14.

**Labels:** `backend`, `registration`, `testing`, `documentation`.
