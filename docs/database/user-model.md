# Modelo de dados proposto — usuário

O banco de dados e os campos completos do formulário ainda não foram identificados no repositório. Este modelo é uma proposta restrita aos dados mencionados no escopo e precisa de validação da equipe antes de ser implementado.

| Campo lógico | Tipo proposto | Restrições e observações |
|---|---|---|
| `id` | Identificador gerado pelo banco (tipo a decidir) | Chave primária, não nula |
| `email` | Texto (tamanho a decidir) | Obrigatório; único; regra de normalização/case a confirmar |
| `passwordHash` | Texto (tamanho conforme algoritmo) | Obrigatório; contém somente hash seguro, nunca a senha original |

## Restrições e segurança

- Definir o tipo e a estratégia de geração do identificador após a escolha do banco.
- Aplicar unicidade de e-mail no banco além da verificação feita pelo serviço.
- Definir limites de tamanho e normalização do e-mail.
- Definir política de senha e algoritmo de hash com a equipe. BCrypt ou alternativa aprovada; parâmetros devem seguir as recomendações da biblioteca escolhida.
- Não armazenar, registrar em log nem devolver senha em texto puro. Não devolver o hash.
- Armazenamento de credenciais de conexão deve ficar fora do controle de versão.

## Relacionamentos

Nenhum relacionamento é necessário para o cadastro inicial descrito. Não inferir associações com restaurantes, entregadores ou outros domínios nesta etapa.

## Pendências para aprovação

- Campos adicionais do formulário React Native, se houver.
- Banco de dados, tipos concretos, limites, collation e estratégia de migração.
- Algoritmo/parâmetros do hash e critérios da senha.
- Se e como representar datas de criação, estado da conta ou outros atributos (não confirmados e, portanto, omitidos da proposta).
