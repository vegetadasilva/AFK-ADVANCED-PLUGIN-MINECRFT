# IdleGuard

**Criado por ZHendersonZ** - Plugin AFK completo para Paper 1.21.3+ com deteccao por task, zona via varinha, recompensas automaticas, particulas e sons.

## Funcionalidades

- **Deteccao por task** - usa Bukkit task periodica (nao PlayerMoveEvent) para detectar AFK, mais consistente no Paper 1.21+
- **3 modos de deteccao** - MOTION (apenas movimento), ROTATION (apenas rotacao), BOTH (ambos)
- **Zona AFK com varinha** - use `/afkwand` para receber uma blaze rod, clique esquerdo/direito em blocos para selecionar a zona
- **Auto-capture spawn** - captura automaticamente o world spawn como zona padrao
- **Recompensas periodicas** - executa um comando no console em intervalo configurado para jogadores em AFK
- **Protecao** - jogadores AFK nao tomam dano, nao perdem food, nao interagem com botoes/alavancas/etc
- **Particulas e sons** - ao entrar (ASH + CAMPFIRE_SIGNAL_SMOKE e teleport sound) e ao sair do AFK (teleport sound)
- **Title persistente** - mostra "AFK" em vermelho com subtitulo na tela enquanto estiver AFK
- **Teleporte de volta** - retorna a posicao original ao sair do AFK
- **Grace period** - 1 segundo de tolerancia apos entrar em AFK para evitar falso-positivos de sufocamento
- **Protecao contra queda** - movimento X/Y/Z ignorado se o jogador nao estiver no chao; apenas rotacao sai do AFK

## Comandos

| Comando | Descricao | Permissao |
|---------|-----------|-----------|
| `/afk` | Entra/sai do modo AFK manualmente | `idleguard.afk` |
| `/afk toggle [player]` | Força entrada/saida de AFK de um jogador | `idleguard.admin` |
| `/afk list` | Lista jogadores em AFK | `idleguard.admin` |
| `/afk reload` | Recarrega config.yml | `idleguard.admin` |
| `/afkwand` | Recebe a varinha de selecao (blaze rod) | `idleguard.admin` |
| `/afkzone set` | Define a zona AFK com as posicoes selecionadas | `idleguard.admin` |
| `/afkzone info` | Mostra a zona AFK atual | `idleguard.admin` |
| `/afkzone reload` | Recarrega a zona do config.yml | `idleguard.admin` |

## Permissoes

| Permissao | Descricao | Padrao |
|-----------|-----------|--------|
| `idleguard.afk` | Usar /afk | true |
| `idleguard.admin` | Comandos administrativos | op |
| `idleguard.bypass` | Nunca fica AFK automaticamente | false |

## Configuracao (config.yml)

```yaml
# Tempo em segundos antes de entrar em AFK
afk-timeout: 300

# Modo de deteccao: MOTION, ROTATION, BOTH
detection-mode: BOTH

# Teleportar de volta para posicao original ao sair do AFK
teleport-back: true

# Recompensa periodica para players AFK
reward-enabled: true
reward-interval: 60
reward-command: "ecoAdmin dar {player} 10"

# Capturar automaticamente o world spawn como zona padrao
auto-capture-spawn: true
```

## Instalacao

1. Baixe o JAR mais recente da [pagina de releases](https://github.com/zhendersonz/AFK-ADVANCED-PLUGIN-MINECRFT/releases)
2. Coloque na pasta `plugins/` do seu servidor Paper 1.21.3+
3. Reinicie o servidor
4. (Opcional) Configure o `config.yml` e use `/afk reload`

## Compatibilidade

- **Servidor:** Paper 1.21.3+ (Spigot pode funcionar mas sem garantia)
- **Java:** 21 ou superior
- **Dependencias:** Nenhuma externa

## Conflitos conhecidos

Se estiver usando EssentialsX, desabilite o AFK dele:
```yaml
# No config.yml do EssentialsX:
auto-afk: -1
auto-afk-timeout: -1
```

E em `server.properties`:
```properties
player-idle-timeout=0
```
