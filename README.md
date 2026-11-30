# 🍳 Chef IA — Livro de receitas com Inteligência Artificial

Sistema web feito com **Spring Boot 4.2 + Spring AI 2.1**, que usa o **Google Gemini** (plano gratuito) para ajudar na cozinha.

## Funcionalidades

| Funcionalidade | Usa GenAI? | Descrição |
|---|---|---|
| CRUD de receitas | — | Cadastrar, editar, excluir, buscar por nome/ingrediente, filtrar por categoria e favoritar |
| **Gerar receita com IA** | ✅ | Você informa os ingredientes que tem, restrições, tempo e porções; a IA cria a receita (*structured output* → objeto Java) e você revisa antes de salvar |
| **Dicas e variações** | ✅ | A IA analisa a receita e sugere dicas, substituições, variações e harmonização (salvo no banco) |
| **Informação nutricional** | ✅ | A IA estima kcal, proteínas, carboidratos e gorduras por porção (*structured output*, salvo no banco) |
| **Chat "Pergunte ao Chef"** | ✅ | Chat com histórico salvo no banco. Usa *tool calling*: a IA chama métodos Java que consultam o banco de receitas para responder perguntas sobre as suas receitas |

## Tecnologias

- Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Validation, Thymeleaf)
- Spring AI 2.1 (`spring-ai-starter-model-google-genai`, modelo `gemini-3.1-flash-lite`) com `ChatClient`, saída estruturada (`.entity(...)`) e ferramentas (`@Tool`)
- Banco de dados H2 em arquivo (`./data/chefia`), criado automaticamente. Ele já vem com 3 receitas de exemplo.

## Como executar

### 1. Configure a chave da API (não vai para o GitHub)

Crie uma chave **gratuita** em <https://aistudio.google.com/apikey> (basta uma conta Google, sem cartão) e escolha **uma** das opções:

**Opção A: arquivo `local.properties`** (já está no `.gitignore`)

```bash
cp local.properties.example local.properties
# edite o arquivo e coloque sua chave
```

**Opção B: variável de ambiente**

```bash
# Windows (PowerShell)
$env:GEMINI_API_KEY="sua-chave"
# Linux/macOS/Git Bash
export GEMINI_API_KEY="sua-chave"
```

### 2. Rode a aplicação (precisa de JDK 21+)

```bash
./mvnw spring-boot:run        # Linux/macOS/Git Bash
mvnw.cmd spring-boot:run      # Windows (cmd/PowerShell)
```

Acesse <http://localhost:8080>.

O console do banco fica em <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/chefia`, usuário `sa`, sem senha).

## Estrutura

```
src/main/java/br/com/chefia
├── ai/          ChefIaService (chamadas ao Spring AI), ReceitaTools (@Tool), records de saída estruturada
├── model/       Entidades JPA: Receita, MensagemChat
├── repository/  Repositórios Spring Data
├── web/         Controllers MVC e tratamento de erro da IA
└── config/      Dados iniciais
src/main/resources
├── templates/   Páginas Thymeleaf
└── static/css/  Estilos
```

## Segurança da chave

- `application.properties` lê a chave só de `${GEMINI_API_KEY}` ou do `local.properties`. Nenhuma chave fica no código.
- `local.properties`, `.env` e a pasta `data/` estão no `.gitignore`.
