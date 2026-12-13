# Ideias = Poderes

Mod de **Minecraft 1.20.1 (Forge 47.x)** com um agente de IA integrado: você digita uma ideia com no máximo **100 caracteres** e a IA a transforma em um **poder** no jogo, construído com efeitos, partículas e sons do próprio jogo.

## Como usar

1. No jogo, pressione **P** (padrão) para abrir a aba de ideias.
2. Digite a ideia (ex.: `tornado de fogo azul`, `escudo sagrado`, `raio do trovão`) e clique em **Criar poder** (ou Enter).
3. A IA gera a definição do poder e você recebe a confirmação no chat.
4. Pressione **R** (padrão) para **ativar** o poder. Cada poder tem seu próprio cooldown.

### Tipos de ativação

| Tipo | O que faz |
|---|---|
| `self` | Buffs e efeitos no próprio jogador, com explosão de partículas |
| `blast` | Explosão em área no ponto mirado (dano + empurrão + partículas) |
| `beam` | Raio de energia na direção do olhar (dano no primeiro alvo atingido) |

## Configuração da IA

O arquivo de config fica em `config/ideiaspoderes-common.toml` (criado no primeiro boot do servidor/singleplayer):

```toml
[ai]
    apiUrl = "https://api.mistral.ai/v1"
    apiKey = "SUA_CHAVE_AQUI"
    model = "mistral-small-latest"
    timeoutSeconds = 20
```

- Funciona com qualquer API compatível com o formato OpenAI/Mistral (`/chat/completions`).
- A chave de API fica **apenas** nesse arquivo local — ele está no `.gitignore`. **Nunca commite a chave.**

## Segurança

O que a IA devolve **não é executado como comando**. O texto do LLM é parseado como JSON, validado por um esquema fechado (`PowerValidator`) com limites rígidos (dano ≤ 20, cooldown ≤ 300s, ≤ 4 efeitos, ≤ 200 partículas) e só aceita IDs vanilla registrados (efeitos, partículas e sons). Nenhuma string da IA chega ao console de comandos do servidor.

## Requisitos de build

- JDK 17
- `./gradlew build` — gera o jar em `build/libs/`

## Estrutura do código

```
src/main/java/com/laertemeira/ideiaspoderes/
├── IdeiasPoderes.java        # classe principal
├── config/ModConfig.java     # URL, chave de API, modelo, timeout
├── network/                  # pacotes C2S (ideia, ativar) e S2C (resultado)
├── client/                   # GUI de ideias, keybinds, feedback
├── ai/
│   ├── LlmClient.java        # chamada HTTP async para o LLM
│   ├── PowerDefinition.java  # estrutura do poder
│   └── PowerValidator.java   # validação/sanitização do JSON da IA
└── power/
    ├── PowerRequestService.java  # orquestra ideia → LLM → poder
    ├── PlayerPowerManager.java   # poder atual + cooldown por jogador
    └── PowerExecutor.java        # self/blast/beam com partículas e efeitos
```
