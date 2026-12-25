// Módulo: rootaccess.controller.GameController
// Propósito: Liga a interface ao modelo.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess.controller;

import rootaccess.model.Avatar;
import rootaccess.model.Dice;
import rootaccess.model.Game;
import rootaccess.model.GameObserver;
import rootaccess.model.GameResult;
import rootaccess.model.InvalidDiceValueException;
import rootaccess.model.ManualDice;
import rootaccess.model.TurnEvent;

import java.util.List;

public final class GameController implements GameObserver {

    private Game game;
    private GameObserver observer;

    // PM
    public GameController(Dice dice) {
        setGame(new Game(dice));
    }

    // PM
    /** Prepara uma nova partida e substitui o modelo atual apenas após o arranque. */
    public void start(List<String> names, List<Avatar> avatars, Dice dice) {
        Game nextGame = new Game(dice);
        nextGame.start(names, avatars);
        setGame(nextGame);
    }

    // PM
    /** Encaminha a jogada, fornecendo a entrada apenas quando o dado é manual. */
    public void playTurn(String manualInput) throws InvalidDiceValueException {
        if (game.getDice() instanceof ManualDice manualDice) {
            manualDice.setInput(manualInput);
        }
        game.playTurn();
    }

    // PM
    public TurnEvent answerFirewall(int optionIndex) {
        return game.answerFirewall(optionIndex);
    }

    // PM
    public TurnEvent giveUpFirewall() {
        return game.giveUpFirewall();
    }

    // PM
    public Game getGame() {
        return game;
    }

    // PM
    public void setObserver(GameObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("O observador não pode ser nulo");
        }
        this.observer = observer;
    }

    @Override
    // PM
    public void onTurn(TurnEvent event) {
        if (observer != null) {
            observer.onTurn(event);
        }
    }

    @Override
    // PM
    public void onGameOver(GameResult result) {
        if (observer != null) {
            observer.onGameOver(result);
        }
    }

    // PM
    /** Troca o modelo e mantém o controlador inscrito como observador do jogo ativo. */
    private void setGame(Game game) {
        if (this.game != null) {
            this.game.removeObserver(this);
        }
        this.game = game;
        this.game.addObserver(this);
    }
}