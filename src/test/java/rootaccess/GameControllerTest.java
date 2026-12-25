// Módulo: rootaccess.GameControllerTest
// Propósito: Testes do controlador do jogo.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess;

import org.junit.jupiter.api.Test;
import rootaccess.controller.GameController;
import rootaccess.model.Avatar;
import rootaccess.model.Game;
import rootaccess.model.GameObserver;
import rootaccess.model.GameResult;
import rootaccess.model.InvalidDiceValueException;
import rootaccess.model.ManualDice;
import rootaccess.model.TurnEvent;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameControllerTest {

    @Test
    // PM
    void lancamentoManualAtualizaModeloEEncaminhaEvento() throws InvalidDiceValueException {
        GameController controller = new GameController(() -> 1);
        TurnEvent[] observed = new TurnEvent[1];
        controller.setObserver(new GameObserver() {
            @Override
            // PM
            public void onTurn(TurnEvent event) {
                observed[0] = event;
            }

            @Override
            // PM
            public void onGameOver(GameResult result) {
            }
        });
        controller.start(List.of("Ana", "Rui"), List.of(Avatar.GHOST, Avatar.BOT),
                new ManualDice());

        controller.playTurn("3");

        assertEquals(3, controller.getGame().getPlayers().get(0).getPosition());
        assertSame(controller.getGame().getPlayers().get(0), observed[0].getPlayer());
        assertEquals(3, observed[0].getDice());
    }

    @Test
    // PM
    void entradaManualInvalidaNaoAlteraEstadoDoJogo() {
        GameController controller = new GameController(new ManualDice());
        controller.start(List.of("Ana", "Rui"), List.of(Avatar.GHOST, Avatar.BOT),
                new ManualDice());
        Game game = controller.getGame();

        assertThrows(InvalidDiceValueException.class, () -> controller.playTurn("7"));

        assertEquals(0, game.getPlayers().get(0).getPosition());
        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        assertEquals(1, game.getRound());
        assertFalse(game.isAwaitingFirewall());
    }

    @Test
    // PM
    void respostaDeFirewallEEncaminhadaAoModelo() throws InvalidDiceValueException {
        GameController controller = new GameController(new ManualDice());
        controller.start(List.of("Ana", "Rui"), List.of(Avatar.GHOST, Avatar.BOT),
                new ManualDice());
        Game game = controller.getGame();
        game.getCurrentPlayer().moveTo(10);

        controller.playTurn("1");
        TurnEvent resolved = controller.answerFirewall(
                game.getPendingQuestion().getCorrectIndex());

        assertEquals(12, resolved.getFinalPos());
        assertEquals(Boolean.TRUE, resolved.getFirewallCorrect());
        assertFalse(game.isAwaitingFirewall());
    }

    @Test
    // PM
    void arranqueInvalidoMantemOModeloAnterior() {
        GameController controller = new GameController(() -> 1);
        Game previousGame = controller.getGame();

        assertThrows(IllegalArgumentException.class,
                () -> controller.start(List.of("Ana", "Rui"),
                        List.of(Avatar.GHOST, Avatar.GHOST), () -> 1));

        assertSame(previousGame, controller.getGame());
    }

    @Test
    // PM
    void fimDeJogoEEncaminhadoParaOVista() throws InvalidDiceValueException {
        GameController controller = new GameController(new ManualDice());
        controller.start(List.of("Ana", "Rui"), List.of(Avatar.GHOST, Avatar.BOT),
                new ManualDice());
        GameResult[] observed = new GameResult[1];
        controller.setObserver(new GameObserver() {
            @Override
            // PM
            public void onTurn(TurnEvent event) {
            }

            @Override
            // PM
            public void onGameOver(GameResult result) {
                observed[0] = result;
            }
        });
        controller.getGame().getCurrentPlayer().moveTo(47);

        controller.playTurn("3");

        assertSame(controller.getGame().getResult(), observed[0]);
        assertSame(controller.getGame().getPlayers().get(0), observed[0].getWinners().get(0));
    }
}