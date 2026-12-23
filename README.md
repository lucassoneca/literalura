# 📚 LiterAlura

Estante de livros de domínio público. Procura o livro em um catálogo aberto, guarda na estante e mostra quais autores estavam vivos em cada ano.

**[Abrir a estante](https://lucas-literalura.onrender.com)** · [Documentação da API](https://lucas-literalura.onrender.com/api/docs)

A hospedagem é gratuita: a primeira abertura pode levar cerca de 1 minuto. Os dados voltam ao exemplo inicial quando o projeto reinicia.

Nasceu como desafio do curso da Alura, com um menu no terminal. As mesmas consultas agora estão em uma API com telas.

![Estante de livros](docs/estante.png)

![Autores vivos no ano escolhido](docs/autores.png)

## O que ele faz

- Busca de livros no [Gutendex](https://gutendex.com). Se ele não responder em 8 segundos, usa o [Open Library](https://openlibrary.org).
- Estante com filtro por idioma.
- Linha do tempo dos autores: escolha um ano e veja quem estava vivo.
- O mesmo livro não entra duas vezes.

## Tecnologias

- **Backend:** Java 21, Spring Boot 3, Spring Data JPA, Flyway
- **Banco:** PostgreSQL (ou H2 em memória, sem instalar nada)
- **Frontend:** React, TypeScript e Vite
- **Testes:** JUnit e MockMvc

## Como rodar

### Com Docker

Sobe o projeto e o PostgreSQL juntos:

```bash
docker compose up --build
```

Abra http://localhost:8082. A documentação da API fica em http://localhost:8082/api/docs.

### Para desenvolver

Precisa de Java 21 e Node.js 22. O banco é opcional: sem configurar nada, os dados ficam na memória. Use dois terminais.

```bash
# 1. Backend, na porta 8082 (no Windows: mvnw.cmd spring-boot:run)
./mvnw spring-boot:run
```

```bash
# 2. Telas, na porta 5182
cd frontend
npm install
npm run dev
```

Abra http://localhost:5182. As telas se atualizam sozinhas quando você salva um arquivo.

### Testes

```bash
./mvnw verify
```

## Rotas principais

| Rota | O que faz |
| :--- | :--- |
| `GET /api/livros` | Livros da estante, com filtro por idioma |
| `POST /api/livros` | Guarda um livro encontrado no catálogo |
| `DELETE /api/livros/{id}` | Tira da estante |
| `GET /api/autores?vivosEm=1880` | Autores vivos no ano |
| `GET /api/catalogo?titulo=dom casmurro` | Procura nos catálogos externos |

## Organização

```text
src/main/java/br/com/alura/challenge_LiterAlura
├── controller/    Rotas da API. Recebem o pedido e chamam o service
├── service/       Regras do sistema
├── repository/    Consultas ao banco
├── client/        Conversa com APIs externas
├── model/         Tabelas do banco
├── dto/           O que a API recebe e devolve
├── exception/     Erros e a mensagem de cada um
└── config/        Configurações

src/main/resources/db/migration   Criação e mudanças das tabelas

frontend/src
├── pages/         Uma tela por arquivo
├── components/    Partes usadas nas telas
├── services/      Chamadas para a API
├── types/         Formato dos dados
└── styles/        tema.css (cores, igual em todos os meus projetos) e app.css (só deste)
```

## Onde mexer

| Para mudar | Abra |
| :--- | :--- |
| A ordem dos catálogos, ou incluir outro | `client/`: crie uma classe que implemente `FonteDeLivros` |
| O tempo de espera dos catálogos | `fontes.tempo-limite` em `application.properties` |
| As regras da estante | `service/LivroService.java` |
| Os livros que já vêm na estante | `db/migration/V2__livros_de_exemplo.sql`, antes de criar o banco |
| As telas | `frontend/src/pages` |

Para mudar uma tabela, crie um arquivo novo em `db/migration` (por exemplo, `V3__novo_campo.sql`). Não edite os que já rodaram: o Flyway recusa.

## Variáveis de ambiente

Nenhuma é obrigatória para testar.

| Nome | Para que serve |
| :--- | :--- |
| `DB_URL` | Endereço do PostgreSQL. Vazio: banco em memória, que recomeça a cada execução |
| `DB_USERNAME`, `DB_PASSWORD` | Acesso ao banco |
| `PORT` | Porta do servidor (padrão 8082) |

## Publicar

O `Dockerfile` gera uma imagem com a API e as telas juntas. Em serviços como o Render, crie um **Web Service** com Docker a partir deste repositório, um banco PostgreSQL e preencha as variáveis acima.
