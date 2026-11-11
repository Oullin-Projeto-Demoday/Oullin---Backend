# Contrato proposto — cadastro de usuário

Este é um contrato inicial para discussão. Nenhum endpoint foi implementado. Confirmar os campos do formulário do React Native e o formato definitivo das respostas antes do desenvolvimento.

## Requisição

- **Método:** `POST`
- **Endpoint proposto:** `/auth/register`
- **Content-Type:** `application/json`

```json
{
  "email": "usuario@example.com",
  "password": "valor informado pelo usuário"
}
```

E-mail e senha são os únicos campos identificados no escopo atual. Campos adicionais dependem de confirmação da equipe.

## Respostas propostas

### `201 Created`

Cadastro concluído. A resposta não contém senha nem hash.

```json
{
  "id": "identificador-gerado",
  "email": "usuario@example.com"
}
```

O formato e o tipo de `id` dependem da decisão sobre o modelo e o banco de dados.

### `400 Bad Request`

Dados ausentes ou inválidos. O corpo de erro deve identificar os campos com problema sem reproduzir a senha.

```json
{
  "message": "Dados inválidos",
  "errors": {
    "email": "Formato inválido"
  }
}
```

### `409 Conflict`

O e-mail já está cadastrado.

```json
{
  "message": "Não foi possível concluir o cadastro com os dados informados"
}
```

### `500 Internal Server Error`

Falha inesperada. Retornar mensagem genérica e não expor detalhes internos, senha ou hash.

```json
{
  "message": "Não foi possível concluir o cadastro"
}
```

## Exemplo com cURL

```bash
curl -X POST "https://<host-da-api>/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@example.com","password":"<senha-fornecida-pelo-usuario>"}'
```

O host é um placeholder, não uma URL configurada. O tamanho mínimo e máximo, normalização de e-mail e contrato final de erro estão pendentes de decisão.
