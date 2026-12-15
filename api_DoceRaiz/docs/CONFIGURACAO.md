# Configuração local

O Maven Wrapper usa Apache Maven 3.10.3. Configure `DB_USERNAME` e `DB_PASSWORD` para
o MySQL local que contém o banco `db_doceraiz`.

O JWT exige uma chave Base64 que represente ao menos 256 bits. Gere uma chave para
esta sessão do PowerShell (não a salve no repositório):

```powershell
$jwtBytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($jwtBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
```

Opcionalmente configure `JWT_EXPIRATION_MS`; o padrão é uma hora. Depois execute
`./mvnw.cmd spring-boot:run` no Windows ou `./mvnw spring-boot:run` em sistemas Unix.

O login é `POST /api/v1/auth/login` e retorna `usuarioId`, `nome`, `email`, `perfil`
e `token`. Envie o token nas demais rotas protegidas como `Authorization: Bearer <token>`.
O cadastro permanece sem token e preserva os quatro campos da resposta existente.

O Flyway aplica `src/main/resources/db/migration` e usa baseline versão 0 para bancos
que já tenham tabelas sem histórico Flyway. O Hibernate permanece em `validate`.
