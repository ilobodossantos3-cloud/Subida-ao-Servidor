# ROOT ACCESS: Subida ao Servidor

Jogo de tabuleiro em Java (Swing) para 2 a 4 jogadores, com **50 casas e 15 efeitos**.
Projeto de Programação Orientada a Objetos, UAL, 2026–2027.

---

## 1. Tema

Numa noite qualquer, a rede da *NexaCorp* tem um servidor central, o **Root**, onde está guardado tudo o que a empresa tem. Dois a quatro *pentesters* competem num desafio de segurança ofensiva autorizado: o primeiro a escalar da internet pública até ao Root ganha o título de **Root Master**.

Cada jogador é um cursor a piscar num terminal. Tudo é simulado e o dado decide o que a rede deixa passar.

A mecânica de base inspira-se no jogo clássico *Cobras e Escadas*: tabuleiro numerado, dado de 1 a 6, casas que fazem avançar e casas que fazem recuar. O tema, as zonas, o fim do jogo e a representação em três níveis são do nosso projeto.

## 2. Regras

| Tema | Regra |
|---|---|
| Jogadores | 2 a 4, escolhidos no início, com nome para cada um |
| Avatares | Cada jogador escolhe um avatar temático diferente dos restantes antes de começar |
| Tabuleiro | 50 casas numeradas de 1 (Internet) a 50 (Root), em serpentina, com **15 casas de efeito** |
| Início | Todos os peões começam na posição 0, fora do tabuleiro |
| Ordem dos turnos | Fixa: jogador 1, 2, 3, 4 e volta ao 1 |
| Turno | O jogador atual lança o dado no modo escolhido no início e o peão avança esse número de casas (ver o protocolo na secção 3) |
| Modo do dado | Escolhido no ecrã de configuração e válido para toda a partida. **Aleatório:** o jogador carrega no botão «Lançar dado» (ou clica no cubo, Espaço/Enter) e o `RandomDice` do modelo sorteia 1–6. **Manual:** o jogador escreve um valor no campo «Valor (1-6)» e carrega em «Lançar» (ou Enter); o `ManualDice` valida-o. Nos dois modos o cubo mostra o valor usado pelo modelo e só depois o avatar arranca. A lógica do turno é exatamente a mesma |
| Dado inválido | No modo manual, qualquer entrada que não seja um inteiro de 1 a 6 (por exemplo `0`, `7`, `abc`, `3.5` ou vazio) é recusada com uma mensagem no painel e no registo. **O estado do jogo não muda** e o mesmo jogador volta a tentar |
| Casas partilhadas | Vários peões podem estar na mesma casa |
| Casas de avanço | Ao terminar o movimento numa casa de avanço (8 casas), o peão passa para a casa de destino |
| Casas de recuo | Os **honeypots** (3 casas) recuam para o destino indicado. As firewalls já não recuam automaticamente: passam a ser pontos de verificação |
| Firewall | Ao terminar numa firewall (casas 11, 25, 35 e 44), abre-se uma **pergunta de múltipla escolha**. Acertar avança exatamente 1 casa; errar (ou desistir com o botão «Desistir») mantém o peão na firewall. Em ambos os casos a vez passa ao jogador seguinte. A GUI só envia a opção escolhida; é o modelo (`Game.answerFirewall(int)`) que decide se está certa |
| Encadeamento | Cada efeito aplica-se **uma só vez** por movimento: nenhum destino de uma brecha ou de um honeypot é casa de efeito. O avanço de 1 casa concedido pela firewall **nunca** aplica o efeito da casa de chegada. Isto importa num caso: acertar na firewall 35 leva o peão à casa 36 (Kerberoasting, avanço para 46), mas o peão fica na 36 |
| Chegada ao Root | É preciso chegar **exatamente** à casa 50 |
| Ultrapassagem | Se o lançamento passar da casa 50, o peão ressalta: posição final = 50 − excedente (da casa 48 com um 5 passa-se 3, e fica na casa 47) |
| Animação | O avatar avança casa a casa a um ritmo pausado e, ao chegar, executa uma animação de chegada com ondas, faíscas e salto |
| Vitória | Ganha o primeiro jogador a chegar à casa 50 |
| Fim sem jogo infinito | Limite de **40 rondas** (uma ronda = todos os jogadores jogam uma vez). Se ninguém chegou ao Root, ganha quem estiver mais à frente. Se houver jogadores empatados na frente, o resultado é empate entre eles |
| Sair e reiniciar | Botões disponíveis a qualquer momento. Reiniciar volta ao ecrã de configuração |

**Nota sobre o ressalto:** o excedente é no máximo 5 (da casa 49 com um 6), por isso uma ultrapassagem nunca deixa o peão abaixo da casa 45. A casa 44 é a última casa de efeito antes do Root, logo o ressalto nunca cai numa casa de efeito.

## 3. Protocolo de movimento

Um turno processa-se sempre pela mesma sequência de passos, em `Game.playTurn()`. O modelo não depende da GUI: a interface só chama este método e desenha o resultado.

| # | Passo | O que acontece |
|---|---|---|
| 1 | Verificar o estado | Se o jogo já terminou (`result != null`), o turno é recusado. Caso contrário, o jogador atual é `players[current]`. |
| 2 | Obter o dado | `dice.roll()` no `Dice` escolhido no início: `RandomDice` (sorteia 1–6) ou `ManualDice` (valida o texto escrito pelo jogador). Um valor inválido lança `InvalidDiceValueException` antes de qualquer alteração: o estado **não muda**. Só depois de o modelo decidir o valor é que a GUI anima o cubo até essa face |
| 3 | Somar | `raw = posição + dado`. A posição inicial é 0, por isso o primeiro lançamento leva o peão à casa 1 a 6. |
| 4 | Ressalto | Se `raw > 50`: `posição = 100 − raw` (equivale a 50 − excedente). O ressalto nunca deixa o peão abaixo da casa 45, logo nunca cai numa casa de efeito. Caso contrário, `posição = raw`. |
| 5 | Aplicar o efeito | Se a casa de chegada for de avanço ou de recuo, o peão passa **uma só vez** para o destino. Nenhum destino de avanço ou de recuo é casa de efeito, por isso não há encadeamento. Se for uma firewall, o turno fica pendente até à resposta (fase 2). |
| 6 | Guardar e verificar vitória | O peão fica na posição final. Se for a casa 50, o jogador é o Root Master e o jogo termina. |
| 7 | Passar a vez | `current = (current + 1) % n`. Quando a vez volta ao jogador 1, termina uma ronda; ao fim de 40 rondas sem vencedor, ganha quem estiver mais à frente (empate se houver vários na frente). |
| 8 | Notificar | O `Game` emite um `TurnEvent`; o `GameController` encaminha-o para a GUI, que desenha e escreve no registo. |

Em pseudocódigo (Java):

```java
TurnEvent playTurn() throws InvalidDiceValueException {
    if (result != null) throw new IllegalStateException("jogo terminado");
    if (pendingQuestion != null) throw new IllegalStateException("responde à firewall");
    Player p = players.get(current);

    int d = dice.roll();                                  // 1..6; inválido => exceção, nada muda
    int from = p.getPosition();
    int raw = from + d;
    int landed = (raw <= Board.SIZE) ? raw : bounce(raw); // bounce(raw) = 2 * Board.SIZE - raw

    if (board.isFirewall(landed)) {                       // fase 1: fica à espera da resposta
        p.moveTo(landed);
        pendingQuestion = questions.nextFor(landed);
        TurnEvent ev = new TurnEvent(p, d, from, raw, landed, landed, pedido);
        notifyObservers(ev);
        return ev;
    }

    int pos = board.applyEffect(landed);                  // avanço/recuo, uma só vez
    p.moveTo(pos);
    terminarTurno(p, d, raw, landed, pos);                // vencedor ou advanceTurn()
    TurnEvent ev = new TurnEvent(p, d, from, raw, landed, pos, mensagem);
    notifyObservers(ev);
    return ev;
}

TurnEvent answerFirewall(int option) {                   // fase 2: a GUI envia a opção (0 = A)
    if (option < 0 || option >= pendingQuestion.getOptions().size())
        throw new IllegalArgumentException("opção inexistente"); // entrada inválida: nada muda
    boolean correct = option == pendingQuestion.getCorrectIndex(); // o modelo decide
    Player p = players.get(current);
    int landed = pendingLanded;
    int pos = correct ? Math.min(Board.SIZE, landed + 1) : landed; // +1 sem aplicar efeitos
    p.moveTo(pos);
    TurnEvent ev = new TurnEvent(p, pendingRoll, pendingFrom, pendingRaw,
            landed, pos, mensagem, null, correct);
    clearPendingFirewall();
    terminarTurno(...);                                   // a vez passa em ambos os casos
    notifyObservers(ev);
    return ev;
}
// giveUpFirewall(): o jogador desistiu; resolve como resposta errada.
```

Exemplos (todos verificados por simulação):

| Caso | Casa de partida | Dado | Cálculo | Casa final |
|---|---|---|---|---|
| Movimento normal | 0 | 3 | 0 + 3 = 3 (casa normal) | 3 |
| Brecha (avanço) | 1 | 3 | 1 + 3 = 4 → casa 4 é brecha → 13 | 13 |
| Firewall (pergunta) | 9 | 2 | 9 + 2 = 11 → casa 11 é firewall → abre pergunta. Certa: 12. Errada ou desistência: 11 | 12 ou 11 |
| Firewall 35 sem encadeamento | 34 | 1 | 34 + 1 = 35 → pergunta. Certa: 36; o Kerberoasting (36 → 46) **não** se aplica | 36 ou 35 |
| Honeypot (recuo) | 14 | 4 | 14 + 4 = 18 → casa 18 é honeypot → 6 | 6 |
| Ressalto | 48 | 5 | 48 + 5 = 53 > 50 → excedente 3 → 50 − 3 = 47 | 47 |
| Ressalto máximo | 49 | 6 | 49 + 6 = 55 → excedente 5 → 45 | 45 |
| Chegada exata | 47 | 3 | 47 + 3 = 50 → Root, vence | 50 |
| Entrada inválida | 0 | `7`, `0`, `abc`, vazio (manual) | rejeitado, estado inalterado, o mesmo jogador repete | (mantém-se) |

## 4. Mapa do tabuleiro

Serpentina de 5 linhas × 10 colunas. A casa 1 está em baixo à esquerda e a 50 em cima à direita. Cada linha é uma zona da rede.

```
 Núcleo       | [41 ^48]    42       43        [44 ?]    45       46       47       48       49    [50 ROOT]
 Datacenter   | [40 v29]    39       38       37    [36 ^46]    [35 ?]    34       33    [32 ^43]    31   
 Rede Interna |    21    [22 ^34]    23       24        [25 ?]    26       27    [28 ^39]    29    [30 v19]
 DMZ          |    20       19    [18 v6]     17    [16 ^27]    15       14       13       12        [11 ?] 
 Internet     |   [1]       2        3     [4 ^13]     5        6        7     [8 ^21]     9        10   
```

Legenda: `^` avanço, `v` recuo, `?` firewall com pergunta. O número depois do símbolo é a casa de destino.

### Casas com efeito (15)

| Casa | Nome | Tipo | Destino | Zona |
|---|---|---|---|---|
| 4 | Exploit encontrado | Brecha / exploit (avanço) | 13 | Internet |
| 8 | Credenciais fracas | Brecha / exploit (avanço) | 21 | Internet |
| 11 | Firewall perimetral | Firewall (pergunta) | resposta certa: 12 | DMZ |
| 16 | Vulnerabilidade zero-day | Brecha / exploit (avanço) | 27 | DMZ |
| 18 | Honeypot da DMZ | Honeypot (recuo) | 6 | DMZ |
| 22 | Privilege escalation | Brecha / exploit (avanço) | 34 | Rede Interna |
| 25 | Firewall interna | Firewall (pergunta) | resposta certa: 26 | Rede Interna |
| 28 | Pass-the-hash | Brecha / exploit (avanço) | 39 | Rede Interna |
| 30 | Honeypot interno | Honeypot (recuo) | 19 | Rede Interna |
| 32 | SQL injection | Brecha / exploit (avanço) | 43 | Datacenter |
| 35 | Firewall de aplicação | Firewall (pergunta) | resposta certa: 36 | Datacenter |
| 36 | Kerberoasting | Brecha / exploit (avanço) | 46 | Datacenter |
| 40 | Honeypot do datacenter | Honeypot (recuo) | 29 | Datacenter |
| 41 | Golden ticket | Brecha / exploit (avanço) | 48 | Núcleo |
| 44 | Firewall do núcleo | Firewall (pergunta) | resposta certa: 45 | Núcleo |

Total: 8 brechas que avançam, 4 firewalls que pedem uma pergunta e 3 honeypots que recuam. Todas as outras casas são normais. A casa 1 (Internet) é a primeira casa e a casa 50 (Root) é a casa final.

### As cinco zonas

| Casas | Zona | Cor |
|---|---|---|
| 1–10 | Internet | azul-frio |
| 11–20 | DMZ | verde |
| 21–30 | Rede Interna | âmbar |
| 31–40 | Datacenter | laranja |
| 41–50 | Núcleo | vermelho |

### Nomes das casas (cenário, sem efeito nas regras)

| Zona | Casas e nomes |
|---|---|
| Internet | 1 Internet, 2 Router doméstico, 3 Wi-Fi do café, 4 **Exploit encontrado**, 5 Fórum anónimo, 6 Servidor proxy, 7 DNS público, 8 **Credenciais fracas**, 9 Rede Tor, 10 Gateway da NexaCorp |
| DMZ | 11 **Firewall perimetral**, 12 Servidor web, 13 Formulário de login, 14 API exposta, 15 Servidor de email, 16 **Vulnerabilidade zero-day**, 17 Balanceador de carga, 18 **Honeypot da DMZ**, 19 Servidor FTP, 20 VPN de acesso remoto |
| Rede Interna | 21 Portátil do estagiário, 22 **Privilege escalation**, 23 Impressora de rede, 24 Partilha de ficheiros, 25 **Firewall interna**, 26 Intranet, 27 Servidor de impressão, 28 **Pass-the-hash**, 29 Switch interno, 30 **Honeypot interno** |
| Datacenter | 31 Base de dados, 32 **SQL injection**, 33 Cluster de backups, 34 Servidor de logs, 35 **Firewall de aplicação**, 36 **Kerberoasting**, 37 Hipervisor, 38 Servidor de aplicações, 39 Rack de armazenamento, 40 **Honeypot do datacenter** |
| Núcleo | 41 **Golden ticket**, 42 Cofre de chaves, 43 Controlador de domínio, 44 **Firewall do núcleo**, 45 Consola de administração, 46 Servidor de certificados, 47 Servidor de auditoria, 48 Gestor de segredos, 49 Porta do Root, 50 Root |

## 5. Os três níveis de representação

O mesmo jogo é representado em três níveis. A tabela liga-os:

| Conceito de jogo | GUI (Swing) | Modelo (Java) | Mockup |
|---|---|---|---|
| Peão do jogador 1 | Glifo do avatar dentro de um círculo verde na casa 23 | `players.get(0).getPosition() == 23` e `getAvatar() == GHOST` | Avatar temático a piscar |
| Estado do jogo | Painel com avatar e posição de cada jogador | `(23, 26, 9)`: posições dos jogadores 1, 2 e 3 | Ecrã de terminal com a rede |
| Casa de avanço (casa 4) | Casa a verde com chave e seta | `AdvanceCell(4, 13)` | Ícone de chave (brecha) |
| Firewall (casa 11) | Casa a vermelho com chama e `?` | `ReturnCell(11, Kind.FIREWALL)` + `QuestionBank.nextFor(11)` | Ícone de chama com pergunta |
| Casa de recuo (casa 18) | Casa a laranja com pote | `ReturnCell(18, 6)` | Ícone de pote (honeypot) |
| Dado | Cubo com pips + botão «Lançar dado» (aleatório) ou campo «Valor (1-6)» e botão «Lançar» (manual) | `Dice` escolhido no início: `RandomDice` ou `ManualDice` | Dado grande com a face sorteada |
| Turno atual | Avatar e nome destacados no painel | `game.getCurrentPlayer()` | Painel lateral |
| Fim do jogo | Mensagem do vencedor com avatar | `GameResult` | Ecrã final com o Root Master |

Exemplo do modelo com 4 jogadores: `(23, 26, 9, 0)` significa que os jogadores 1, 2 e 3 estão nas casas 23, 26 e 9, e o jogador 4 ainda não saiu da posição 0. Um peão só fica parado numa casa de efeito em dois casos: numa firewall (enquanto a pergunta está aberta, ou depois de errar ou desistir) e na casa 36, quando lá chega ao acertar a firewall 35. Nas brechas e nos honeypots é logo redirecionado.

**Mockup (conceito artístico v0):** [`docs/artwork/conceito_artistico_v0.png`](docs/artwork/conceito_artistico_v0.png). O tabuleiro é imaginado como uma torre de servidores com cinco pisos (as cinco zonas), com as mesmas 50 casas, as brechas como feixes verdes, os honeypots como feixes laranja tracejados, as firewalls como paredes vermelhas com `?` e os peões nas posições do exemplo `(23, 26, 9)`. A versão polida para a entrega final ainda está por fazer.

![Conceito artístico v0](docs/artwork/conceito_artistico_v0.png)

## 6. Desenho das classes (UML atualizado)

Diagrama de classes (Mermaid, desenhado automaticamente pelo GitHub):

```mermaid
classDiagram
    direction LR
    class Cell {
        <<abstract>>
        -int number
        -String name
        +getZone() Zone
        +redirect()* int
        +hasEffect() boolean
        +describe()* String
    }
    class Effect {
        <<interface>>
        +getDestination() int
        +describeEffect() String
    }
    class AdvanceCell {
        -int destination
    }
    class ReturnCell {
        -Kind kind
        -int destination
    }
    class Board {
        +SIZE$ int
        -List~Cell~ cells
        +applyEffect(int) int
        +isFirewall(int) boolean
    }
    class Dice {
        <<interface>>
        +roll() int
        +getModeName() String
    }
    class RandomDice {
        +RandomDice()
        +RandomDice(Random)
    }
    class ManualDice {
        +setInput(String)
    }
    class Game {
        -List~Player~ players
        -List~GameObserver~ observers
        +start(int)
        +start(List~String~)
        +start(List~String~, List~Avatar~)
        +playTurn() TurnEvent
        +answerFirewall(int) TurnEvent
        +giveUpFirewall() TurnEvent
        +restart()
    }
    class GameObserver {
        <<interface>>
        +onTurn(TurnEvent)
        +onGameOver(GameResult)
    }
    class GameController {
        -Game game
        -GameObserver observer
        +start(List~String~, List~Avatar~, Dice)
        +playTurn(String)
        +answerFirewall(int)
        +giveUpFirewall()
    }
    Cell <|-- NormalCell
    Cell <|-- AdvanceCell
    Cell <|-- ReturnCell
    Effect <|.. AdvanceCell
    Effect <|.. ReturnCell
    Cell ..> Zone
    Board "1" *-- "50" Cell
    Dice <|.. RandomDice
    Dice <|.. ManualDice
    ManualDice ..> InvalidDiceValueException
    Game *-- Board
    Game o-- "2..4" Player
    Game --> Dice
    Game *-- QuestionBank
    QuestionBank o-- FirewallQuestion
    Game ..> TurnEvent
    Game ..> GameResult
    Game --> GameObserver
    Player --> Avatar
    GameObserver <|.. GameController
    GameObserver <|.. MainWindow
    GameController --> Game
    GameController --> GameObserver
    MainWindow ..> GameController
    MainWindow *-- BoardPanel
    MainWindow *-- ControlPanel
    MainWindow *-- LogPanel
    ControlPanel *-- DicePanel
```

**Modelo (sem qualquer dependência da GUI):**

| Classe | Função |
|---|---|
| `Cell` (abstrata) | Casa do tabuleiro, com número, nome e zona |
| `NormalCell` | Casa sem efeito |
| `Effect` (interface) | Contrato dos efeitos, com o destino da casa |
| `AdvanceCell` / `ReturnCell` | Casas que implementam `Effect` e redirecionam o peão (`ReturnCell` serve firewalls e honeypots) |
| `Zone` (enum) | As cinco zonas da rede |
| `Board` | `List<Cell>` com as 50 casas e `applyEffect(int)` |
| `Player` | Nome, cor, posição e avatar escolhido |
| `Avatar` (enum) | Catálogo fechado de oito avatares temáticos (glifo e nome) |
| `Dice` (interface) | Contrato de um dado: `roll()` e `getModeName()` |
| `RandomDice` / `ManualDice` | Os dois modos de dado, escolhidos no início: aleatório e manual (valor escrito e validado) |
| `InvalidDiceValueException` | Valor de dado inválido (modo manual) |
| `Game` | `List<Player>`, turno atual, rondas, ressalto, firewall em duas fases (a resposta é avaliada aqui), deteção do vencedor, reinício |
| `GameController` | Recebe comandos da interface, encaminha-os para o modelo e retransmite os eventos para a vista |
| `FirewallQuestion` | Pergunta imutável: enunciado, opções, índice correto e explicação |
| `QuestionBank` | Perguntas associadas a cada firewall e rotação entre elas |
| `TurnEvent` | Resumo de um turno, incluindo pergunta pendente e resultado da resposta |
| `GameResult` | Resultado final (vencedor, empate ou limite de rondas) |
| `GameObserver` (interface) | Liga o modelo à GUI (padrão Observer) |

Conceitos de POO que vamos usar: encapsulamento, classes colaborantes, herança com *overriding* (`Cell`), interfaces e polimorfismo (`Dice`, `Effect`), coleções genéricas (`List<Player>`, `List<Cell>`) e *overloads* justificados: `RandomDice()` / `RandomDice(Random)` (o segundo recebe um gerador com semente para os testes serem repetíveis, sem mudar a lógica do dado) e `Game.start(int)`, `Game.start(List<String>)` e `Game.start(List<String>, List<Avatar>)`.

**Vista:** `MainWindow`, `BoardPanel`, `ControlPanel`, `DicePanel`, `LogPanel` e `SoundEffects`. O `ControlPanel` apresenta os controlos do modo escolhido e envia os pedidos ao `GameController`, sem chamar a lógica do modelo. O controlador encaminha os lançamentos e respostas de firewall para `Game`, recebendo os eventos e retransmitindo-os à janela. A janela coordena os diálogos e as animações: mostra a face do dado e depois o `BoardPanel` percorre as casas com passos de 340 ms e anima a chegada. Sons sintetizados indicam cliques, passos, efeitos, chegada e respostas certas ou erradas; podem ser desligados no painel de controlos.

### Estrutura de ficheiros (projeto IntelliJ)

```
Subida-ao-Servidor-main/
├── pom.xml
├── README.md
├── MILESTONE_2.md
├── AI_USE.md
├── docs/
│   ├── artwork/conceito_artistico_v0.png   (e gerador/ConceptArt.java)
│   └── screenshots/                        (capturas da GUI)
└── src/
    ├── main/java/rootaccess/
    │   ├── model/
    │   │   ├── Cell.java            (abstrata)
    │   │   ├── NormalCell.java
    │   │   ├── Effect.java          (interface)
    │   │   ├── AdvanceCell.java
    │   │   ├── ReturnCell.java
    │   │   ├── Zone.java            (enum)
    │   │   ├── Board.java
    │   │   ├── Player.java
    │   │   ├── Avatar.java          (enum)
    │   │   ├── Dice.java            (interface)
    │   │   ├── RandomDice.java
    │   │   ├── ManualDice.java
    │   │   ├── InvalidDiceValueException.java
    │   │   ├── FirewallQuestion.java
    │   │   ├── QuestionBank.java
    │   │   ├── Game.java
    │   │   ├── TurnEvent.java
    │   │   ├── GameResult.java
    │   │   └── GameObserver.java    (interface)
    │   ├── controller/
    │   │   └── GameController.java
    │   └── view/
    │       ├── MainWindow.java      (main)
    │       ├── BoardPanel.java
    │       ├── ControlPanel.java
    │       ├── DicePanel.java
    │       ├── LogPanel.java
    │       └── SoundEffects.java
    └── test/java/rootaccess/
        ├── BoardTest.java
        ├── GameTest.java
        ├── DiceModeTest.java
        └── GameControllerTest.java
```


## 6.1 Esboço da GUI

```
+-----------------------------------------------------------------------------+
|  ROOT ACCESS: Subida ao Servidor                                            |
+---------------------------------------------------+-------------------------+
|  41 42 43 [44] 45 46 47 48 49 [50]                |  Turno: 👻 Ana (verde)  |
|  [40] 39 38 37 [36] [35] 34 33 [32] 31            |  Ronda 3/40             |
|  21 [22] 23 24 [25] 26 27 [28] 29 [30]            |  +-------------------+  |
|  20 19 [18] 17 [16] 15 14 13 12 [11]              |  | DADO · manual     |  |
|  [1] 2 3 [4] 5 6 7 [8] 9 10                       |  |   ⚄  SAIU 4       |  |
|                                                   |  | Valor (1-6): [_]  |  |
|                                                   |  |    [ Lançar ]     |  |
|                                                   |  +-------------------+  |
|                                                   |  [ Reiniciar ] [ Sair ] |
|                                                   |  Registo de eventos:    |
|                                                   |  > 👻 Ana lançou 3      |
|                                                   |  > Firewall 11: ...     |
+---------------------------------------------------+-------------------------+
```

O ecrã de configuração inicial pede o número de jogadores, o nome, um avatar diferente para cada um e o **modo do dado** (aleatório ou manual). No modo aleatório o cartão do dado mostra o botão «Lançar dado (aleatório)»; no manual mostra o campo «Valor (1-6)» e o botão «Lançar». As firewalls abrem um diálogo modal com quatro opções (A–D), os botões «Responder» e «Desistir (conta como errada)» e a regra visível: acertar avança 1 casa, errar ou desistir mantém o peão.

Capturas da GUI (tiradas da aplicação a correr): [configuração e modo do dado](docs/screenshots/01_configuracao_modo_dado.png), [modo aleatório com o dado a rodar](docs/screenshots/02_modo_aleatorio_dado_a_girar.png), [modo manual com entrada inválida recusada](docs/screenshots/03_modo_manual_entrada_invalida.png), [pergunta da firewall](docs/screenshots/04_firewall_pergunta.png) e [honeypot e firewall](docs/screenshots/05_honeypot_e_firewall.png).

## 7. Testes previstos

Cada verificação define estado inicial, entrada e resultado esperado, com lançamentos predeterminados e relatório de sucesso ou falha.

Já feito (`mvn test`):

- Dois modos de dado: `RandomDice` só dá 1–6 e as seis faces aparecem; a mesma semente dá a mesma sequência; um turno no modo aleatório mostra o valor e o modo no registo (`DiceModeTest`)
- Os dois modos usam a mesma lógica: um jogo completo de 3 jogadores em modo aleatório (semente fixa) e o mesmo jogo em modo manual, com os mesmos valores escritos, têm as mesmas posições em todos os turnos e o mesmo vencedor (`DiceModeTest`)
- Entrada manual inválida (`null`, vazio, `0`, `7`, `-1`, `abc`, espaços, `3.5`, `2 3`, número enorme) sem alterar posições, vez, ronda nem resultado; depois de um erro o mesmo jogador repete; o valor manual não é reutilizado no turno seguinte
- Movimento normal e os 15 efeitos: as 11 casas que redirecionam (4, 8, 16, 18, 22, 28, 30, 32, 36, 40 e 41) e as 4 firewalls que mantêm o peão até à resposta (11, 25, 35 e 44)
- Firewall: pergunta aberta, bloqueio de um novo lançamento, resposta certa (avança 1 casa), errada (fica), desistência (fica), opção inexistente recusada sem mudar o estado, e passagem de vez
- Encadeamento: um efeito aplica-se uma só vez; acertar na firewall 35 deixa o peão na 36 sem aplicar o Kerberoasting
- Banco de perguntas: as quatro firewalls têm pergunta válida e índice correto dentro das opções
- Limites: ressalto (49 + 6 → 45) e chegada exata ao 50 com vitória
- Casas partilhadas (no tabuleiro)
- Fim por limite de rondas, com e sem empate
- Avatares: associação ao jogador e rejeição de duplicados
- Reinício
- Controlador: encaminhamento dos lançamentos e respostas de firewall, propagação de eventos e preservação do jogo atual quando uma nova configuração é inválida (`GameControllerTest`)

Cada teste novo descreve no `@DisplayName` o estado inicial, a entrada e o resultado esperado. Falta fazer o mesmo nos testes antigos.

Ainda por fazer: jogos completos com 2 e 4 jogadores e ordem de turnos com 3 e 4 jogadores; ressalto 48 + 5 → 47 e casas partilhadas através do `Game`; testes de fim de ronda sem reflexão.

Estado atual: **85 testes JUnit, todos a passar** (`mvn test`: 36 em `BoardTest`, 26 em `GameTest`, 18 em `DiceModeTest` e 5 em `GameControllerTest`).

### Perguntas das firewalls

| Firewall | Pergunta | Opções (correta em **negrito**) |
|---|---|---|
| 11 — Firewall perimetral | Qual é a função principal de uma DMZ numa rede empresarial? | A) Guardar as cópias de segurança da empresa. **B) Isolar os serviços expostos à Internet do resto da rede interna.** C) Aumentar a velocidade das ligações internas. D) Substituir por completo o firewall perimetral. |
| 25 — Firewall interna | Que técnica permite autenticar num servidor com o hash NTLM de outra conta, sem descobrir a palavra-passe? | **A) Pass-the-hash.** B) SQL injection. C) ARP spoofing. D) DNS tunneling. |
| 35 — Firewall de aplicação | Um firewall de aplicação bloqueia pedidos com o texto `' OR '1'='1`. Que ataque está a mitigar? | A) Phishing por email. B) Cross-site scripting (XSS). **C) SQL injection.** D) Negação de serviço distribuída (DDoS). |
| 44 — Firewall do núcleo | No Kerberos, o que é um Golden Ticket? | A) Um ticket de serviço legítimo emitido pelo KDC. **B) Um TGT forjado com o hash da conta krbtgt, que dá acesso persistente ao domínio.** C) Um certificado digital emitido para o controlador de domínio. D) Um registo de auditoria assinado pelo servidor Root. |

As explicações completas, mostradas no registo depois de cada resposta, estão em `QuestionBank.java`. Cada pergunta está ligada à firewall correspondente e o banco roda automaticamente se uma firewall receber mais do que uma pergunta no futuro.

## 8. Divisão de tarefas

Cada aluno implementa e testa cerca de um terço do código substantivo.

| Aluno | Área principal | Também contribui com |
|---|---|---|
| A: Igor Santos (30016495) | Estrutura e entidades: `Cell`, `NormalCell`, `AdvanceCell`, `ReturnCell`, `Effect`, `Zone`, `Board`, `Player` | Testes de movimento básico, casas partilhadas e dos 15 efeitos |
| B: Pedro Moroni (30016458) | Motor de jogo e controlo: `Game`, `GameResult`, `TurnEvent`, ressalto, `Dice`, `RandomDice`, `ManualDice`, validação, `GameObserver` | Testes de integração (jogos completos, ressalto do 50, fim às 40 rondas) |
| C: Cleiton Muangala (30016337) | GUI Swing: `MainWindow`, `BoardPanel`, `ControlPanel`, `LogPanel`; mockup artístico e screenshots | Testes da GUI e do modelo |

Os ficheiros Java têm no topo o comentário exigido (módulo e propósito, aluno, revisor e uso de IA). A contagem de linhas e o registo de revisões ficam em ficheiros próprios.

## 9. Marcos

| Marco | Prazo | Estado |
|---|---|---|
| Outubro: regras, mapa, esboço da GUI, UML inicial, tarefas e protótipo de movimento | 29 de outubro | Entregue |
| Novembro: GUI a correr com o tabuleiro e turno processado, dois modos de dado (aleatório e manual) com validação, efeitos de avanço e recuo, firewalls com pergunta, testes iniciais e conceito artístico | 26 de novembro | Em entrega (versão atual, tag `milestone-2`) |
| Entrega final: documentação completa, mockup polido, relatório, revisão de código e melhorias listadas em `MILESTONE_2.md` (secção 3) | 4 de janeiro de 2027 | Por fazer |

## 10. Como compilar, correr e testar

Requisitos: JDK 17 ou superior e Maven 3.9 ou superior (o `pom.xml` está na raiz).

Na raiz do projeto:

```bash
mvn test                 # compila e corre os 85 testes JUnit 5
mvn compile exec:java    # abre a interface Swing
mvn package              # gera target/root-access-0.2.0.jar
java -jar target/root-access-0.2.0.jar
```

Sem Maven, é possível compilar e iniciar a aplicação só com o JDK (não corre os testes). A opção `-encoding UTF-8` é obrigatória: o código tem acentos e emoji e, no Windows, o JDK 17 lê os ficheiros noutra codificação.

```bash
mkdir -p out
javac -encoding UTF-8 --release 17 -d out $(find src/main/java -name "*.java")
java -cp out rootaccess.view.MainWindow
```

No Windows (PowerShell):

```powershell
if (-not (Test-Path out)) { New-Item -ItemType Directory out | Out-Null }
javac -encoding UTF-8 --release 17 -d out -sourcepath src\main\java src\main\java\rootaccess\view\MainWindow.java
java -cp out rootaccess.view.MainWindow
```

## 11. Uso de IA

O grupo desenvolveu a base do projeto, a lógica de jogo e a divisão de tarefas. A IA foi usada como ferramenta de apoio para refinar nomes, comentários, testes, documentação e pequenas otimizações — não para substituir a autoria do trabalho. O registo detalhado está em [`AI_USE.md`](AI_USE.md).
