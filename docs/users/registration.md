# Cadastro de usuários

## Escopo

Especificar o futuro cadastro de usuários por e-mail e senha. Este documento prepara o desenvolvimento; não há endpoint ou implementação no repositório nesta etapa.

Login, login social, recuperação de senha e cadastro de outros tipos de usuário estão fora do escopo.

## Dados

Os únicos dados identificados pelo escopo disponível são e-mail e senha. Os campos exatos do formulário do React Native não estão disponíveis neste repositório; confirmar com a equipe se há outros campos antes de definir o DTO ou o modelo. Não assumir nome, telefone, endereço ou outros atributos.

## Regras a confirmar e aplicar

- E-mail é obrigatório e deve ter formato válido.
- E-mail deve ser único segundo a regra de normalização/case definida pela equipe.
- Senha é obrigatória; tamanho mínimo/máximo e demais critérios precisam ser definidos pela equipe.
- Nunca persistir senha em texto puro. Armazenar somente um hash produzido por algoritmo apropriado, como BCrypt ou alternativa aprovada.
- Não incluir senha ou hash na resposta da API nem em logs.
- Usar validação na entrada e restrições correspondentes no banco para proteger a unicidade.

## Fluxo proposto

1. Receber o pedido de cadastro pelo endpoint documentado.
2. Validar campos e formato.
3. Verificar conflito de e-mail.
4. Gerar hash da senha.
5. Persistir o usuário e retornar a resposta de sucesso sem credenciais.
6. Mapear dados inválidos, conflito e falhas inesperadas para respostas HTTP padronizadas.

## Tratamento de erros

- Entrada inválida: resposta `400 Bad Request` com mensagens por campo, sem ecoar a senha.
- E-mail já cadastrado: resposta `409 Conflict`.
- Falha inesperada: resposta `500 Internal Server Error` genérica, com detalhes apenas em logs seguros e sem segredos.

O formato final do corpo de erro e a política de mensagens devem ser aprovados em conjunto com o contrato da API.
