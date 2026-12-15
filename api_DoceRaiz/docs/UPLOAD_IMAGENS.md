# Imagens dos produtos

O cadastro e a atualização JSON de produtos continuam iguais. Primeiro crie a categoria
e o produto usando os endpoints atuais. Exemplo do produto:

```http
POST /api/v1/produtos
Authorization: Bearer <JWT de ADMIN>
Content-Type: application/json

{
  "nome": "Bolo de cenoura",
  "descricao": "Bolo artesanal com cobertura de chocolate",
  "preco": 45.00,
  "imagem": null,
  "disponivel": true,
  "categoriaId": 1
}
```

Depois envie a imagem para o ID retornado:

```http
POST /api/v1/produtos/{id}/imagem
Authorization: Bearer <JWT de ADMIN>
Content-Type: multipart/form-data
campo: arquivo
```

Exemplo com `curl` (obtenha o JWT por `POST /api/v1/auth/login`):

```bash
curl -X POST "http://localhost:8080/api/v1/produtos/1/imagem" \
  -H "Authorization: Bearer $TOKEN" \
  -F "arquivo=@bolo.png"
```

A resposta mantém o formato `ProdutoResponseDTO`; o campo `imagem` contém uma URL
como `http://localhost:8080/uploads/produtos/UUID.png`. Essa URL pode ser aberta sem
JWT. Use seu valor diretamente como `src` da imagem no catálogo.

São aceitos PNG, JPEG e GIF válidos, até 5 MB e 25 milhões de pixels. O tipo é
identificado pelo conteúdo, não pelo nome ou `Content-Type` enviado. O nome salvo é
gerado pela API. A imagem substituída só é removida após a transação do produto ser
confirmada; URLs externas e caminhos que não sejam arquivos gerenciados não são apagados.

Configuração por ambiente:

| Variável | Padrão | Uso |
| --- | --- | --- |
| `UPLOAD_DIR` | `${user.home}/doceraiz/uploads` | Diretório fora do código-fonte |
| `PUBLIC_BASE_URL` | `http://localhost:8080` | Origem usada para montar a URL pública |
| `UPLOAD_MAX_SIZE_BYTES` | `5242880` | Limite validado pela aplicação |
| `UPLOAD_MAX_FILE_SIZE` | `5MB` | Limite de arquivo do multipart do Spring |
| `UPLOAD_MAX_REQUEST_SIZE` | `6MB` | Limite total do multipart |

Configure os dois limites de arquivo para representar o mesmo tamanho. O CORS das
rotas de API e de leitura das imagens permite `http://localhost:4200`; upload segue
restrito ao perfil `ADMIN`.

Para verificar, faça login como ADMIN, envie uma imagem usando o comando acima e abra
a URL retornada em `imagem` em uma janela anônima. Uma tentativa de upload sem token
ou com perfil `CLIENTE` deve receber 401 ou 403.
