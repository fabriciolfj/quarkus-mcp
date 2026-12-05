# MCP com Quarkus: servidor + cliente (Gradle)

Dois projetos independentes:

| Projeto | Porta | Papel | Stack |
|---|---|---|---|
| `pix-mcp-server` | 8081 | Expõe tools, resources e prompts de PIX via MCP | Quarkus 4.0.1 + `quarkus-mcp-server-http` (versão vem do `quarkus-mcp-server-bom` da plataforma) |
| `pix-mcp-client` | 8080 | Agente que usa o servidor MCP | Quarkus 4.0.1 + Quarkus LangChain4j 2.x (`-mcp` + `-ollama`, via `quarkus-langchain4j-bom`) |

```
 curl ──► pix-mcp-client (8080)                       pix-mcp-server (8081)
          AssistentePix (@McpToolBox("pix"))           PixTools     (@Tool)
             │  LLM (Ollama) decide a tool             PixResources (@Resource)
             └──── MCP Streamable HTTP /mcp ─────────► PixPrompts   (@Prompt)
          McpDiretoResource (McpClient, sem LLM) ───►
```

## 1. O problema
Um serviço de PIX precisa ser usado por vários agentes de IA (app LangChain4j, Claude Desktop, IDE).

## 2. Tentativa ingênua
Cada app escreve seu próprio `@Tool` com um REST client para a API de PIX.

## 3. Onde quebra
- Descrição, schema e client são duplicados em cada consumidor.
- Uma exceção vira HTTP 500 ou stacktrace, e o LLM não sabe se recuperar.
- Não existe um jeito padrão de entregar contexto (a política de estorno) nem prompts prontos.

## 4. A solução: MCP
- **Servidor:** escrito uma vez. `@Tool`, `@Resource` e `@Prompt` são descobertos em build time, e o JSON Schema é gerado a partir de `@ToolArg`. Erros de negócio usam `ToolCallException`, que volta como `isError: true`.
- **Cliente:** só configura a URL. O `@McpToolBox("pix")` injeta no LLM as tools descobertas via `tools/list`, e o `McpClient` permite chamar o protocolo diretamente.

## Pré-requisitos
- Java 21+ (Java 25 recomendado pelo Quarkus 4)
- Gradle instalado, só para gerar o wrapper (use uma versão recente, 8.14+ ou 9.x)
- [Ollama](https://ollama.com) rodando, com um modelo que suporte tool calling: `ollama pull qwen3:8b`

## Rodando

Gere o wrapper uma vez em cada projeto:
```bash
cd pix-mcp-server && gradle wrapper && cd ..
cd pix-mcp-client && gradle wrapper && cd ..
```

Terminal 1, o servidor:
```bash
cd pix-mcp-server
./gradlew quarkusDev      # Dev UI: http://localhost:8081/q/dev-ui (aba MCP Server)
./gradlew test            # testes com McpAssured
```

Terminal 2, o cliente:
```bash
cd pix-mcp-client
./gradlew quarkusDev
```

## Testando

**Sem LLM (protocolo puro):**
```bash
curl localhost:8080/mcp-direto/tools
curl localhost:8080/mcp-direto/pix/E00000000202612041000AAAAAAAAAAA
curl localhost:8080/mcp-direto/pix/X123     # veja o isError=true
```

**Com LLM:**
```bash
curl -X POST localhost:8080/assistente -H 'Content-Type: text/plain' \
  -d 'Qual o status do PIX E00000000202612041000AAAAAAAAAAA?'

# O modelo deve ler a política e descobrir que este PIX está fora do prazo
curl -X POST localhost:8080/assistente -H 'Content-Type: text/plain' \
  -d 'Quero estornar por fraude o PIX E00000000202609011000CCCCCCCCCCC'

# PIX pendente: deve ser negado
curl -X POST localhost:8080/assistente -H 'Content-Type: text/plain' \
  -d 'Estorne por fraude o PIX E00000000202612041000BBBBBBBBBBB'
```

Acompanhe os dois logs: o servidor mostra o JSON-RPC (`traffic-logging`), e o cliente mostra os requests ao LLM e ao MCP.

**Inspector oficial (opcional):**
```bash
npx @modelcontextprotocol/inspector   # Transport: Streamable HTTP, URL: http://localhost:8081/mcp
```

## PIX de exemplo (em memória)
| endToEndId | Status | Valor | Idade |
|---|---|---|---|
| `E00000000202612041000AAAAAAAAAAA` | LIQUIDADO | R$ 150,00 | 2 dias |
| `E00000000202612041000BBBBBBBBBBB` | PENDENTE | R$ 49,90 | 1 hora |
| `E00000000202609011000CCCCCCCCCCC` | LIQUIDADO | R$ 1.200,00 | 95 dias |

## Exercícios
1. Comente `quarkus.langchain4j.mcp.expose-resources-as-tools=true` no cliente e peça um estorno. O modelo ainda respeita a política?
2. No servidor, troque um `ToolCallException` por `IllegalStateException` e compare a resposta em `/mcp-direto/pix/...`.
3. Fixe `quarkus.langchain4j.mcp.pix.protocol-version=2025-11-25` e compare o tráfego (com `initialize` e sessão) com o modo stateless 2026-07-28.
4. Crie a tool `cancelar_pix_pendente` e veja o cliente passar a usá-la sem nenhuma alteração de código.

## Notas de versão
- Quarkus 4.0.1 (25/11/2026) exige Java 21+ e traz Vert.x 5, Jackson 3 e Jakarta REST 4.
- Na plataforma 4.0.1, o MCP Server e o LangChain4j são membros com BOM próprio (`quarkus-mcp-server-bom` e `quarkus-langchain4j-bom`). Por isso nenhuma versão é fixada à mão no `build.gradle.kts`.
- Fora da plataforma, a linha da extensão para Quarkus 4 é a 3.0.x (hoje 3.0.0.Alpha1). A 2.1.x é para o Quarkus 3.40 LTS.
- O artefato `-sse` foi removido na 2.0. Use `-http`, que expõe Streamable HTTP em `/mcp`.
- O schema validator valida a entrada e a saída das tools (`structuredContent`) contra os schemas.
