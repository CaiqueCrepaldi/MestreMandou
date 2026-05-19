# MestreMandou

Plugin para Paper/Spigot 1.20.4 que permite a um jogador "Mestre" criar e gerenciar eventos competitivos para até 100 jogadores no servidor.

## Funcionalidades

- Criação de eventos com 5 tipos diferentes
- Convite e confirmação de participantes
- Contagem regressiva configurável antes do início
- Teleporte em lote para a arena (sem lag)
- Salvamento e restauração automática de inventário e localização
- Rastreamento de mortes e eliminações em tempo real
- Detecção automática de vencedor
- Cancelamento automático se o Mestre desconectar

## Tipos de Evento

| Tipo | Descrição |
|------|-----------|
| `PVP` | Combate entre jogadores (padrão) |
| `Corrida` | Corrida até um objetivo |
| `Spleef` | Destruição de blocos sob os adversários |
| `Quiz` | Perguntas e respostas |
| `Sobrevivencia` | Último a sobreviver vence |

## Requisitos

- Java 17+
- Paper ou Spigot 1.20.4

## Instalação

1. Faça o build do projeto com Maven:
   ```bash
   mvn clean package
   ```
2. Copie o JAR gerado em `target/` para a pasta `plugins/` do seu servidor.
3. Reinicie o servidor.
4. Edite o `config.yml` gerado para configurar a localização da arena.

## Configuração

```yaml
evento:
  max-jogadores: 100   # Limite máximo de participantes
  contagem: 30         # Segundos de contagem regressiva antes do início

arena:
  world: world         # Nome do mundo da arena
  x: -42.0
  y: 63.0
  z: 98.0
```

## Comandos

Todos os comandos usam o prefixo `/evento`.

| Comando | Descrição | Permissão |
|---------|-----------|-----------|
| `/evento iniciar [tipo]` | Inicia um novo evento (tipo padrão: PVP) | `mestremandou.mestre` |
| `/evento entrar` | Entra no evento em andamento | `mestremandou.jogar` |
| `/evento comecar` | Inicia a contagem regressiva | `mestremandou.mestre` |
| `/evento encerrar` | Encerra o evento e restaura os jogadores | `mestremandou.mestre` |
| `/evento cancelar` | Cancela o evento sem penalidades | `mestremandou.mestre` |

## Permissões

| Permissão | Descrição | Padrão |
|-----------|-----------|--------|
| `mestremandou.mestre` | Criar e controlar eventos | OP |
| `mestremandou.jogar` | Participar de eventos | Todos |

## Fluxo do Evento

```
/evento iniciar [tipo]
        ↓
   Jogadores usam /evento entrar
        ↓
/evento comecar  →  Contagem regressiva (30s)
        ↓
   Jogadores teleportados para a arena
        ↓
   Evento em andamento (mortes são rastreadas)
        ↓
/evento encerrar  →  Inventários e localizações restaurados
```

## Build

```bash
mvn clean package
```

O JAR final estará em `target/MestreMandou-1.0-SNAPSHOT.jar`.
