// Módulo: rootaccess.GameTest
// Propósito: Testes do motor do jogo.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import rootaccess.model.*;

class GameTest {

    @Test
    // PM
    void startComQuatroJogadoresCriaAvataresDistintos() {
        Game game = new Game(() -> 1);

        game.start(Game.MAX_PLAYERS);

        assertEquals(Game.MAX_PLAYERS, game.getPlayers().size());
        assertEquals("Jogador 1", game.getPlayers().get(0).getName());
        assertEquals("Jogador 4", game.getPlayers().get(3).getName());
        assertEquals(Game.MAX_PLAYERS,
                game.getPlayers().stream().map(Player::getAvatar).distinct().count());
        assertEquals(1, game.getRound());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 5})
    // PM
    void startComNumeroDeJogadoresInvalidoPreservaOJogo(int playerCount) {
        Game game = new Game(() -> 1);
        game.start(List.of("Ana", "Rui"));
        Player firstPlayer = game.getPlayers().get(0);
        firstPlayer.moveTo(7);

        assertThrows(IllegalArgumentException.class, () -> game.start(playerCount));

        assertEquals(2, game.getPlayers().size());
        assertSame(firstPlayer, game.getPlayers().get(0));
        assertEquals(7, firstPlayer.getPosition());
        assertSame(firstPlayer, game.getCurrentPlayer());
        assertEquals(1, game.getRound());
        assertNull(game.getResult());
    }

    @Test
    // PM
    void observadorPodeRemoverSeDuranteNotificacao() throws InvalidDiceValueException {
        Game game = new Game(() -> 1);
        game.start(List.of("Ana", "Rui"));
        int[] selfNotifications = {0};
        int[] persistentNotifications = {0};
        GameObserver selfRemovingObserver = new GameObserver() {
            @Override
            // PM
            public void onTurn(TurnEvent event) {
                selfNotifications[0]++;
                game.removeObserver(this);
            }

            @Override
            // PM
            public void onGameOver(GameResult result) {
            }
        };
        game.addObserver(selfRemovingObserver);
        game.addObserver(new GameObserver() {
            @Override
            // PM
            public void onTurn(TurnEvent event) {
                persistentNotifications[0]++;
            }

            @Override
            // PM
            public void onGameOver(GameResult result) {
            }
        });

        game.playTurn();
        game.playTurn();

        assertEquals(1, selfNotifications[0]);
        assertEquals(2, persistentNotifications[0]);
    }

    @Test
    // PM
    void firewallQuestionMantemAsOpcoesImutaveis() {
        List<String> options = new ArrayList<>(List.of("A", "B"));
        FirewallQuestion question = new FirewallQuestion(11, "Pergunta?", options, 0, "Explicação");
        options.set(0, "Alterada");

        assertEquals("A", question.getOptions().get(0));
        assertEquals("B) B", question.getOptionLabel(1));
        assertThrows(UnsupportedOperationException.class,
                () -> question.getOptions().add("C"));
    }

    @Test
    // PM
    void entradaManualInvalidaNaoAlteraEstadoNemTurno() {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player firstPlayer = game.getCurrentPlayer();

        dice.setInput("7");
        assertThrows(InvalidDiceValueException.class, game::playTurn);

        assertEquals(0, firstPlayer.getPosition());
        assertSame(firstPlayer, game.getCurrentPlayer());
        assertEquals(1, game.getRound());
    }

    @Test
    // PM
    void turnoAplicaEfeitoDeAvancoUmaVez() throws InvalidDiceValueException {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        game.getCurrentPlayer().moveTo(1);
        dice.setInput("3");

        TurnEvent event = game.playTurn();

        assertEquals(4, event.getLanded());
        assertEquals(13, event.getFinalPos());
        assertEquals(13, event.getPlayer().getPosition());
    }

    @Test
    // PM
    void ultrapassagemRessalta() throws InvalidDiceValueException {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        game.getCurrentPlayer().moveTo(49);
        dice.setInput("6");

        TurnEvent event = game.playTurn();

        assertEquals(55, event.getRaw());
        assertEquals(45, event.getLanded());
        assertEquals(45, event.getFinalPos());
    }

    @Test
    // PM
    void ressaltoMaximoNuncaCaiNumaCasaDeFirewall() throws InvalidDiceValueException {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        game.getCurrentPlayer().moveTo(49);
        dice.setInput("6");

        TurnEvent event = game.playTurn();

        assertFalse(game.getBoard().isFirewall(event.getLanded()));
        assertTrue(event.getLanded() >= 45 && event.getLanded() <= 50);
    }

    @Test
    // PM
    void chegadaExataTerminaOJogoENotificaObservadores() throws InvalidDiceValueException {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player player = game.getCurrentPlayer();
        player.moveTo(47);
        dice.setInput("3");
        GameResult[] observedResult = new GameResult[1];
        game.addObserver(new GameObserver() {
            @Override
            // PM
            public void onTurn(TurnEvent event) { }

            @Override
            // PM
            public void onGameOver(GameResult result) {
                observedResult[0] = result;
            }
        });

        game.playTurn();

        assertEquals(50, player.getPosition());
        assertSame(player, game.getResult().getWinners().get(0));
        assertFalse(game.getResult().isDraw());
        assertSame(game.getResult(), observedResult[0]);
    }

    @Test
    // PM
    void avataresEscolhidosFicamAssociadosAosJogadores() {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"), List.of(Avatar.GHOST, Avatar.BOT));

        assertEquals(Avatar.GHOST, game.getPlayers().get(0).getAvatar());
        assertEquals(Avatar.BOT, game.getPlayers().get(1).getAvatar());
    }

    @Test
    // PM
    void avataresRepetidosSaoRejeitados() {
        Game game = new Game(() -> 1);
        assertThrows(IllegalArgumentException.class,
                () -> game.start(List.of("Ana", "Rui"),
                        List.of(Avatar.GHOST, Avatar.GHOST)));
        assertTrue(game.getPlayers().isEmpty());
    }

    @Test
    // PM
    void firewallPedePerguntaEAcertarAvancaUmaCasa() throws Exception {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player ana = game.getCurrentPlayer();
        ana.moveTo(10);
        dice.setInput("1");

        TurnEvent waiting = game.playTurn();
        assertTrue(waiting.isAwaitingFirewall());
        assertNotNull(waiting.getQuestion());
        assertEquals(11, waiting.getQuestion().getFirewallCell());
        assertTrue(game.isAwaitingFirewall());
        assertEquals(11, ana.getPosition());
        assertSame(ana, game.getCurrentPlayer());

        assertThrows(IllegalStateException.class, game::playTurn);

        TurnEvent resolved = game.answerFirewall(correctOption(game));
        assertEquals(12, ana.getPosition());
        assertFalse(resolved.isAwaitingFirewall());
        assertEquals(Boolean.TRUE, resolved.getFirewallCorrect());
        assertNotSame(ana, game.getCurrentPlayer());
    }

    @Test
    // PM
    void firewallComRespostaErradaMantemOPeaoNoSitio() throws Exception {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player ana = game.getCurrentPlayer();
        ana.moveTo(10);
        dice.setInput("1");

        game.playTurn();
        TurnEvent resolved = game.answerFirewall(wrongOption(game));

        assertEquals(11, ana.getPosition());
        assertEquals(Boolean.FALSE, resolved.getFirewallCorrect());
        assertFalse(game.isAwaitingFirewall());
        assertNotSame(ana, game.getCurrentPlayer());
    }

    @Test
    // PM
    void todasAsFirewallsTemPerguntasValidas() {
        QuestionBank bank = new QuestionBank();
        assertEquals(4, bank.size());
        for (int cell : List.of(11, 25, 35, 44)) {
            assertTrue(bank.hasQuestion(cell), "Falta pergunta para a firewall " + cell);
            FirewallQuestion question = bank.nextFor(cell);
            assertEquals(cell, question.getFirewallCell());
            assertTrue(question.getCorrectIndex() >= 0);
            assertTrue(question.getCorrectIndex() < question.getOptions().size());
            assertFalse(question.getExplanation().isBlank());
        }
    }

    @Test
    // PM
    void reiniciarMantemJogadoresMasLimpaEstadoDaPartida() throws InvalidDiceValueException {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        dice.setInput("3");
        game.playTurn();

        game.restart();

        assertEquals(0, game.getPlayers().get(0).getPosition());
        assertEquals(0, game.getPlayers().get(1).getPosition());
        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        assertEquals(1, game.getRound());
        assertNull(game.getResult());
    }

    @Test
    // PM
    void terminaEmEmpateQuandoChegaAoLimiteDeRondas() throws Exception {
        Game game = new Game(() -> 1);
        game.start(List.of("Ana", "Rui"));
        game.playTurn();
        setRound(game, Game.MAX_ROUNDS);

        game.getPlayers().get(0).moveTo(11);
        Player second = game.getCurrentPlayer();
        second.moveTo(10);
        TurnEvent waiting = game.playTurn();
        assertTrue(waiting.isAwaitingFirewall());
        game.answerFirewall(wrongOption(game));

        assertEquals(Game.MAX_ROUNDS, game.getRound());
        assertTrue(game.getResult().isRoundLimit());
        assertTrue(game.getResult().isDraw());
        assertEquals(2, game.getResult().getWinners().size());
    }

    @Test
    // PM
    void limiteDeRondasComUmSoLiderNaoEEmpate() throws Exception {
        Game game = new Game(() -> 1);
        game.start(List.of("Ana", "Rui"));
        game.playTurn();
        setRound(game, Game.MAX_ROUNDS);
        game.getPlayers().get(0).moveTo(8);
        Player second = game.getCurrentPlayer();
        second.moveTo(10);

        game.playTurn();
        game.answerFirewall(wrongOption(game));

        assertTrue(game.getResult().isRoundLimit());
        assertFalse(game.getResult().isDraw());
        assertSame(second, game.getResult().getWinners().get(0));
    }

    @Test
    @DisplayName("Estado: Ana na casa 10, pergunta da firewall 11 aberta | Entrada: opções -1 e 4 "
            + "| Esperado: IllegalArgumentException, pergunta continua aberta, Ana na 11 e com a vez")

    // PM
    void opcaoInexistenteNaFirewallNaoAlteraOEstado() throws Exception {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player ana = game.getCurrentPlayer();
        ana.moveTo(10);
        dice.setInput("1");
        game.playTurn();

        assertThrows(IllegalArgumentException.class, () -> game.answerFirewall(-1));
        assertThrows(IllegalArgumentException.class, () -> game.answerFirewall(4));

        assertTrue(game.isAwaitingFirewall());
        assertEquals(11, ana.getPosition());
        assertSame(ana, game.getCurrentPlayer());
        assertEquals(1, game.getRound());
    }

    @Test
    @DisplayName("Estado: pergunta da firewall 11 aberta | Entrada: desistir "
            + "| Esperado: conta como errada, Ana fica na 11 e a vez passa ao Rui")

    // PM
    void desistirDaFirewallContaComoRespostaErrada() throws Exception {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player ana = game.getCurrentPlayer();
        ana.moveTo(10);
        dice.setInput("1");
        game.playTurn();

        TurnEvent resolved = game.giveUpFirewall();

        assertEquals(11, ana.getPosition());
        assertEquals(Boolean.FALSE, resolved.getFirewallCorrect());
        assertFalse(game.isAwaitingFirewall());
        assertEquals("Rui", game.getCurrentPlayer().getName());
    }

    @Test
    @DisplayName("Estado: sem pergunta pendente | Entrada: responder ou desistir "
            + "| Esperado: IllegalStateException")

    // PM
    void responderSemPerguntaPendenteERecusado() {
        Game game = new Game(new ManualDice());
        game.start(List.of("Ana", "Rui"));
        assertThrows(IllegalStateException.class, () -> game.answerFirewall(0));
        assertThrows(IllegalStateException.class, game::giveUpFirewall);
    }

    @Test
    // PM
    void nomesVaziosSaoRejeitadosSemCorromperPartidaAnterior() {
        Game game = new Game(new ManualDice());
        game.start(List.of("Ana", "Rui"));

        assertThrows(IllegalArgumentException.class,
                () -> game.start(List.of("Ana", " "), List.of(Avatar.GHOST, Avatar.BOT)));
        assertEquals("Ana", game.getPlayers().get(0).getName());
        assertEquals("Rui", game.getPlayers().get(1).getName());
    }

    @Test
    // PM
    void reiniciarLimpaUmaFirewallPendente() throws Exception {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        game.getCurrentPlayer().moveTo(10);
        dice.setInput("1");
        game.playTurn();

        assertTrue(game.isAwaitingFirewall());
        game.restart();

        assertFalse(game.isAwaitingFirewall());
        assertNull(game.getPendingQuestion());
        assertEquals(0, game.getPlayers().get(0).getPosition());
        assertEquals(0, game.getPlayers().get(1).getPosition());
        assertThrows(IllegalStateException.class, () -> game.answerFirewall(0));
    }

    @Test
    // PM
    void ronda40ComFirewallPendenteTerminaAposRespostaErrada() throws Exception {
        Game game = new Game(() -> 1);
        game.start(List.of("Ana", "Rui"));
        setRound(game, Game.MAX_ROUNDS);
        game.getPlayers().get(0).moveTo(10);
        game.getPlayers().get(1).moveTo(11);

        game.playTurn();
        assertTrue(game.isAwaitingFirewall());
        assertEquals(40, game.getRound());
        assertNull(game.getResult());

        game.answerFirewall(wrongOption(game));

        assertFalse(game.isAwaitingFirewall());
        assertNull(game.getResult());
        assertEquals("Rui", game.getCurrentPlayer().getName());

        game.playTurn();
        assertTrue(game.getResult().isRoundLimit());
    }

    @Test
    @DisplayName("Estado: Ana na casa 34 | Entrada: dado 1 e resposta certa na firewall 35 "
            + "| Esperado: Ana fica na 36 (Kerberoasting não se aplica: sem encadeamento)")

    // PM
    void respostaCertaNaFirewall35NaoEncadeiaKerberoasting() throws Exception {
        ManualDice dice = new ManualDice();
        Game game = new Game(dice);
        game.start(List.of("Ana", "Rui"));
        Player ana = game.getCurrentPlayer();
        ana.moveTo(34);
        dice.setInput("1");
        game.playTurn();

        TurnEvent resolved = game.answerFirewall(correctOption(game));

        assertTrue(game.getBoard().getCell(36).hasEffect());
        assertEquals(36, resolved.getFinalPos());
        assertEquals(36, ana.getPosition());
    }

    // Obtém a resposta correta da pergunta que está atualmente pendente.
    // PM
    private static int correctOption(Game game) {
        return game.getPendingQuestion().getCorrectIndex();
    }

    // Escolhe uma opção diferente da correta, respeitando o tamanho do banco.
    // PM
    private static int wrongOption(Game game) {
        FirewallQuestion question = game.getPendingQuestion();
        return (question.getCorrectIndex() + 1) % question.getOptions().size();
    }

    // Ajusta a ronda para exercitar o limite sem simular todas as jogadas.
    // PM
    private static void setRound(Game game, int round) throws ReflectiveOperationException {
        Field field = Game.class.getDeclaredField("round");
        field.setAccessible(true);
        field.setInt(game, round);
    }
}